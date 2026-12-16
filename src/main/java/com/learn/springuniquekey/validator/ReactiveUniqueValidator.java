package com.learn.springuniquekey.validator;

import com.learn.springuniquekey.UniqueConstraintViolationException;
import com.learn.springuniquekey.annotation.UniqueReactive;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.annotation.Id;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.util.ReflectionUtils;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.*;

public class ReactiveUniqueValidator implements ReactiveConstraintValidator<UniqueReactive> {

    private static final Logger log = LoggerFactory.getLogger(ReactiveUniqueValidator.class);
    private static final String FIELDS_PLACEHOLDER = "{fields}";


    private final DatabaseClient client;

    public ReactiveUniqueValidator(DatabaseClient client) {
        this.client = client;
    }


    @Override
    public Class<UniqueReactive> annotationType() {
        return UniqueReactive.class;
    }

    @Override
    public Mono<Void> validate(UniqueReactive annotation, Object target) {
        return Mono.defer(() -> {
            Map<String, Object> values = readRuleValues(annotation, target);
            if (values.isEmpty()) {
                return Mono.empty();
            }
            return duplicateExists(tableName(annotation), values, readId(target))
                    .flatMap(exists -> exists
                            ? Mono.error(violation(annotation))
                            : Mono.empty());
        });
    }


    private Map<String, Object> readRuleValues(UniqueReactive annotation, Object target) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (String fieldName : annotation.fields()) {
            Object value = readField(target, requireField(target.getClass(), fieldName));
            if (value == null) {
                return Map.of();
            }
            if (value instanceof String text) {
                value = text.trim();
            }
            values.put(camelToSnake(fieldName), value);
        }
        return values;
    }

    private Mono<Boolean> duplicateExists(String table, Map<String, Object> values, @Nullable IdValue id) {
        StringJoiner where = new StringJoiner(" AND ");
        List<Object> binds = new ArrayList<>();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String param = "v" + binds.size();
            String column = entry.getKey();
            where.add(entry.getValue() instanceof String
                    ? "TRIM(" + column + ") = :" + param
                    : column + " = :" + param);
            binds.add(entry.getValue());
        }
        StringBuilder sql = new StringBuilder("SELECT 1 FROM ").append(table).append(" WHERE ")
                .append(where);
        if (id != null) {
            sql.append(" AND ").append(id.column()).append(" <> :currentId");
        }
        sql.append(" LIMIT 1");
        log.debug("Unique check: {}", sql);

        DatabaseClient.GenericExecuteSpec spec = client.sql(sql.toString());
        for (int i = 0; i < binds.size(); i++) {
            spec = spec.bind("v" + i, binds.get(i));
        }
        if (id != null) {
            spec = spec.bind("currentId", id.value());
        }
        return spec.fetch().first().hasElement();
    }

    private @Nullable IdValue readId(Object target) {
        Field idField = findIdField(target.getClass());
        if (idField == null) {
            return null;
        }
        Object value = readField(target, idField);
        return value == null ? null : new IdValue(camelToSnake(idField.getName()), value);
    }

    private @Nullable Field findIdField(Class<?> type) {
        List<Field> annotated = new ArrayList<>();
        ReflectionUtils.doWithFields(type, annotated::add, field -> field.isAnnotationPresent(Id.class));
        return annotated.isEmpty() ? ReflectionUtils.findField(type, "id") : annotated.getFirst();
    }

    private Field requireField(Class<?> type, String fieldName) {
        Field field = ReflectionUtils.findField(type, fieldName);
        if (field == null) {
            throw new IllegalStateException("@UniqueReactive on %s names field '%s', which does not exist"
                    .formatted(type.getName(), fieldName));
        }
        return field;
    }

    private static @Nullable Object readField(Object target, Field field) {
        ReflectionUtils.makeAccessible(field);
        return ReflectionUtils.getField(field, target);
    }

    private String tableName(UniqueReactive annotation) {
        return camelToSnake(annotation.entity().getSimpleName());
    }

    private UniqueConstraintViolationException violation(UniqueReactive annotation) {
        List<String> fields = List.of(annotation.fields());
        String message = annotation.message().replace(FIELDS_PLACEHOLDER, String.join(", ", fields));
        return new UniqueConstraintViolationException(message, fields);
    }

    private static String camelToSnake(String name) {
        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
                .toLowerCase();
    }

    private record IdValue(String column, Object value) {
    }

}

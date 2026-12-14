package com.learn.springuniquekey.validator;

import com.learn.springuniquekey.UniqueConstraintViolationException;
import com.learn.springuniquekey.annotation.UniqueReactive;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.util.ReflectionUtils;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.*;

public class ReactiveUniqueValidator implements ReactiveConstraintValidator<UniqueReactive, Object> {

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
    public Mono<Void> validate(UniqueReactive annotation, Object object) {
        String tableName = camelToSnake(annotation.entity().getSimpleName());
        Map<String, Object> fields = new LinkedHashMap<>();
        Object idValue = null;

        try {
            try {
                Field idField = object.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idValue = idField.get(object);
            } catch (NoSuchFieldException _) {
                log.debug("No id field found in object {}, assuming new entity", object.getClass().getSimpleName());
            }

            for (String fieldName : annotation.fields()) {
                Field field = object.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(object);
                if (value != null) {
                    if (value instanceof String stringValue) {
                        value = stringValue.trim();
                    }
                    fields.put(camelToSnake(fieldName), value);
                    log.debug("Field {} has value {}", fieldName, value);
                }
            }

        } catch (Exception ex) {
            return Mono.error(new IllegalStateException("Validation failed, ", ex));
        }

        if (fields.isEmpty()) {
            log.debug("No fields to validate");
            return Mono.empty();
        }

        StringJoiner whereClause = new StringJoiner(" AND ");
        fields.forEach((field, fieldValue) -> {
            if (fieldValue == null) {
                return;
            }
            if (fieldValue instanceof String) whereClause.add("TRIM(" + field + ") = TRIM(:" + field + ")");
            else whereClause.add(field + " = :" + field);
        });

        String sql = "SELECT 1 FROM " + tableName
                     + " WHERE (" + whereClause + ")" +
                     (idValue != null ? " AND id != :id" : "") +
                     " LIMIT 1";

        log.debug("SQL: {}", sql);
        log.debug("With parameters: {}", fields);

        DatabaseClient.GenericExecuteSpec spec = client.sql(sql);
        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            spec = spec.bind(entry.getKey(), entry.getValue());
        }

        if (idValue != null) {
            spec = spec.bind("id", idValue);
        }


        return spec.fetch()
                .first()
                .doOnNext(result -> log.debug("Found duplicate record: {}", result))
                .flatMap(_ -> Mono.error(new UniqueConstraintViolationException(annotation.message())))
                .then();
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
        StringBuilder sql = new StringBuilder("SELECT 1 FROM ").append(table).append(" WHERE ");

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

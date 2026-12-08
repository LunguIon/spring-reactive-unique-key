package com.learn.springuniquekey.validator;

import com.learn.springuniquekey.annotation.UniqueReactive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

@Component
public class ReactiveUniqueValidator implements ReactiveConstraintValidator<UniqueReactive, Object> {

    private static final Logger log = LoggerFactory.getLogger(ReactiveUniqueValidator.class);

    private final DatabaseClient client;

    public ReactiveUniqueValidator(DatabaseClient client) {
        this.client = client;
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
            log.error("Validation failed, ", ex);
            return Mono.error(new RuntimeException("Validation failed, ", ex));
        }

        if (fields.isEmpty()) {
            log.debug("No fields to validate");
            return Mono.empty();
        }

        StringJoiner whereClause = new StringJoiner(" OR ");
        fields.forEach((field, fieldValue) -> {
            if (fieldValue instanceof String) {
                whereClause.add("TRIM(" + field + ") = TRIM(:" + field + ")");
            }
            whereClause.add(field + " = :" + field);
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
                .flatMap(_ -> Mono.error(new RuntimeException(annotation.message())))
                .switchIfEmpty(Mono.empty())
                .then();
    }

    private String camelToSnake(String name) {
        return name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

}

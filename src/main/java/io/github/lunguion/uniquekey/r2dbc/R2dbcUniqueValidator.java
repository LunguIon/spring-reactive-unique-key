package io.github.lunguion.uniquekey.r2dbc;

import io.github.lunguion.uniquekey.UniqueConstraintViolationException;
import io.github.lunguion.uniquekey.Unique;
import io.github.lunguion.uniquekey.spi.ReactiveConstraintValidator;
import org.jspecify.annotations.Nullable;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;
import org.springframework.data.relational.core.mapping.RelationalPersistentProperty;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.function.SingletonSupplier;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Supplier;

public class R2dbcUniqueValidator implements ReactiveConstraintValidator<Unique> {


    private static final String FIELDS_PLACEHOLDER = "{fields}";

    private final Supplier<R2dbcEntityOperations> operations;


    public R2dbcUniqueValidator(R2dbcEntityOperations operations) {
        this(() -> operations);
    }

    public R2dbcUniqueValidator(Supplier<R2dbcEntityOperations> operations) {
        this.operations = SingletonSupplier.of(operations);
    }


    @Override
    public Class<Unique> annotationType() {
        return Unique.class;
    }

    @Override
    public Mono<Void> validate(Unique annotation, Object target) {
        return Mono.defer(() -> {
            Class<?> entityType = annotation.entity();
            Criteria criteria = Criteria.empty();

            for (String property : annotation.fields()) {
                Object value = readField(target, requireField(target.getClass(), property));
                if (value == null)
                    return Mono.empty();
                criteria = criteria.and(property).is(value);
            }

            String idProperty = idPropertyName(entityType);
            Object currentId = idProperty == null ? null : readOptionalField(target, idProperty);
            if (currentId != null) {
                criteria = criteria.and(idProperty).not(currentId);
            }
            return operations.get().exists(Query.query(criteria), entityType)
                    .flatMap(exists -> exists
                            ? Mono.error(violation(annotation))
                            : Mono.empty());
        });
    }


    private @Nullable String idPropertyName(Class<?> entityType) {
        RelationalPersistentProperty idProperty = operations.get().getConverter().getMappingContext()
                .getRequiredPersistentEntity(entityType)
                .getIdProperty();
        return idProperty == null ? null : idProperty.getName();
    }

    private Field requireField(Class<?> type, String name) {
        Field field = ReflectionUtils.findField(type, name);
        if (field == null) {
            throw new IllegalStateException("@UniqueReactive on %s names field '%s', which does not exist"
                    .formatted(type.getName(), name));
        }
        return field;
    }

    /**
     * DTOs usually have no id field; that simply means "new object".
     */
    private static @Nullable Object readOptionalField(Object target, String name) {
        Field field = ReflectionUtils.findField(target.getClass(), name);
        return field == null ? null : readField(target, field);
    }

    private static @Nullable Object readField(Object target, Field field) {
        ReflectionUtils.makeAccessible(field);
        return ReflectionUtils.getField(field, target);
    }

    private UniqueConstraintViolationException violation(Unique annotation) {
        List<String> fields = List.of(annotation.fields());
        String message = annotation.message().replace(FIELDS_PLACEHOLDER, String.join(", ", fields));
        return new UniqueConstraintViolationException(message, fields);
    }

}

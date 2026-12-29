package io.github.lunguion.uniquekey.r2dbc;

import io.github.lunguion.uniquekey.ReactiveValidator;
import org.reactivestreams.Publisher;
import org.springframework.core.Ordered;
import org.springframework.data.r2dbc.mapping.event.BeforeConvertCallback;
import org.springframework.data.relational.core.sql.SqlIdentifier;

public class UniqueKeyEntityCallback implements BeforeConvertCallback<Object>, Ordered {

    private final ReactiveValidator validator;

    public UniqueKeyEntityCallback(ReactiveValidator validator) {
        this.validator = validator;
    }

    @Override
    public int getOrder() {
        return 100;
    }

    @Override
    public Publisher<Object> onBeforeConvert(Object entity, SqlIdentifier table) {
         return validator.validate(entity);
    }
}

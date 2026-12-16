package com.learn.springuniquekey.autoconfigure;

import com.learn.springuniquekey.callback.UniqueKeyEntityCallback;
import com.learn.springuniquekey.facade.ReactiveValidator;
import com.learn.springuniquekey.validator.ReactiveConstraintValidator;
import com.learn.springuniquekey.validator.ReactiveUniqueValidator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;

@AutoConfiguration(afterName = "org.springframework.boot.data.r2dbc.autoconfigure.DataR2dbcAutoConfiguration")
@ConditionalOnClass(R2dbcEntityOperations.class)
public class UniqueKeyAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnSingleCandidate(R2dbcEntityOperations.class)
    ReactiveUniqueValidator reactiveUniqueValidator(ObjectProvider<R2dbcEntityOperations> operations) {
        return new ReactiveUniqueValidator(operations::getObject);
    }

    @Bean
    @ConditionalOnMissingBean
    ReactiveValidator reactiveValidator(ObjectProvider<ReactiveConstraintValidator<?>> validators) {
        return new ReactiveValidator(validators.orderedStream().toList());
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.data.r2dbc.mapping.event.BeforeConvertCallback")
    @ConditionalOnProperty(prefix = "unique-key", name = "entity-callback.enabled",
            havingValue = "true", matchIfMissing = true)
    static class EntityCallbackConfiguration {

        @Bean
        @ConditionalOnMissingBean
        UniqueKeyEntityCallback uniqueKeyEntityCallback(ReactiveValidator validator) {
            return new UniqueKeyEntityCallback(validator);
        }
    }

}

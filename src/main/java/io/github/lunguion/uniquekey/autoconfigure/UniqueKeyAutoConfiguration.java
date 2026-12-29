package io.github.lunguion.uniquekey.autoconfigure;

import io.github.lunguion.uniquekey.r2dbc.UniqueKeyEntityCallback;
import io.github.lunguion.uniquekey.ReactiveValidator;
import io.github.lunguion.uniquekey.spi.ReactiveConstraintValidator;
import io.github.lunguion.uniquekey.r2dbc.R2dbcUniqueValidator;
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
    R2dbcUniqueValidator reactiveUniqueValidator(ObjectProvider<R2dbcEntityOperations> operations) {
        return new R2dbcUniqueValidator(operations::getObject);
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

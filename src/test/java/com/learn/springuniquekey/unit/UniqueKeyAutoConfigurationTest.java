package com.learn.springuniquekey.unit;

import com.learn.springuniquekey.autoconfigure.UniqueKeyAutoConfiguration;
import com.learn.springuniquekey.callback.UniqueKeyEntityCallback;
import com.learn.springuniquekey.facade.ReactiveValidator;
import com.learn.springuniquekey.validator.ReactiveUniqueValidator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.mock;

class UniqueKeyAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(UniqueKeyAutoConfiguration.class))
            .withBean(R2dbcEntityOperations.class, () -> mock(R2dbcEntityOperations.class));

    @Test
    void registersValidatorAndCallback() {
        runner.run(ctx -> {
            assertThat(ctx).hasSingleBean(ReactiveValidator.class);
            assertThat(ctx).hasSingleBean(UniqueKeyEntityCallback.class);
        });
    }

    @Test
    void callbackCanBeDisabled() {
        runner.withPropertyValues("unique-key.entity-callback.enabled=false")
                .run(ctx -> assertThat(ctx).doesNotHaveBean(UniqueKeyEntityCallback.class));
    }

    @Test
    void backsOffWhenUserDefinesOwnValidator() {
        runner.withBean("custom", ReactiveUniqueValidator.class, () -> mock(ReactiveUniqueValidator.class))
                .run(ctx -> assertThat(ctx).getBean(ReactiveUniqueValidator.class).isSameAs(ctx.getBean("custom")));
    }
}
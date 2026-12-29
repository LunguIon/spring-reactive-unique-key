package io.github.lunguion.uniquekey.unit;

import io.github.lunguion.uniquekey.autoconfigure.UniqueKeyAutoConfiguration;
import io.github.lunguion.uniquekey.r2dbc.UniqueKeyEntityCallback;
import io.github.lunguion.uniquekey.ReactiveValidator;
import io.github.lunguion.uniquekey.r2dbc.R2dbcUniqueValidator;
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
        runner.withBean("custom", R2dbcUniqueValidator.class, () -> mock(R2dbcUniqueValidator.class))
                .run(ctx -> assertThat(ctx).getBean(R2dbcUniqueValidator.class).isSameAs(ctx.getBean("custom")));
    }
}
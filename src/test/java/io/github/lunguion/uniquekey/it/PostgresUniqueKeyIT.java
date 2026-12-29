package io.github.lunguion.uniquekey.it;

import io.github.lunguion.uniquekey.TestcontainersConfiguration;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
public class PostgresUniqueKeyIT extends AbstractUniqueKeyContractTest{
    @Override
    protected boolean caseInsensitiveByDefault() {
        return false;
    }

    @Override
    protected String expectedDatabase() {
        return "PostgreSQL";
    }
}

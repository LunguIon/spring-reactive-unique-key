package io.github.lunguion.uniquekey.it;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.oracle.OracleContainer;

@Tag("all-databases")
@DirtiesContext
@Import(OracleUniqueKeyIT.Database.class)
@TestPropertySource(properties = "spring.sql.init.platform=oracle")
public class OracleUniqueKeyIT extends AbstractUniqueKeyContractTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Database {
        @Bean
        @ServiceConnection
        OracleContainer mariadb() {
            return new OracleContainer("gvenzl/oracle-free:23-slim-faststart");
        }
    }

    @Override
    protected boolean caseInsensitiveByDefault() {
        return false;
    }

    @Override
    protected String expectedDatabase() {
        return "oracle";
    }
}

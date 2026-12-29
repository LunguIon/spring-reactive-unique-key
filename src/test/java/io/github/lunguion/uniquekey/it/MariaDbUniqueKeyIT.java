package io.github.lunguion.uniquekey.it;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.mariadb.MariaDBContainer;

@Tag("all-databases")
@DirtiesContext
@Import(MariaDbUniqueKeyIT.Database.class)
@TestPropertySource(properties = "spring.sql.init.platform=mysql")
public class MariaDbUniqueKeyIT extends AbstractUniqueKeyContractTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Database {
        @Bean
        @ServiceConnection
        MariaDBContainer mariadb() {
            return new MariaDBContainer("mariadb:11.8");
        }
    }

    @Override
    protected boolean caseInsensitiveByDefault() {
        return true;
    }

    @Override
    protected String expectedDatabase() {
        return "mariadb";
    }
}

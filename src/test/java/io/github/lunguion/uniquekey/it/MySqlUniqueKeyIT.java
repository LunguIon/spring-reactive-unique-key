package io.github.lunguion.uniquekey.it;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@Tag("all-databases")
@DirtiesContext
@Import(MySqlUniqueKeyIT.Database.class)
@TestPropertySource(properties = "spring.sql.init.platform=mysql")
public class MySqlUniqueKeyIT extends AbstractUniqueKeyContractTest{
    @TestConfiguration(proxyBeanMethods = false)
    static class Database {
        @Bean
        @ServiceConnection
        MySQLContainer mysql() {
            return new MySQLContainer(DockerImageName.parse("mysql:8.4"));
        }
    }

    @Override
    protected boolean caseInsensitiveByDefault() {
        return true;
    }

    @Override
    protected String expectedDatabase() {
        return "MySQL";
    }
}

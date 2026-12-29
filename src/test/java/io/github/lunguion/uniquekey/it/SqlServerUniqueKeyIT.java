package io.github.lunguion.uniquekey.it;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

@Tag("all-databases")
@DirtiesContext
@Import(SqlServerUniqueKeyIT.Database.class)
@TestPropertySource(properties = "spring.sql.init.platform=sqlserver")
public class SqlServerUniqueKeyIT extends AbstractUniqueKeyContractTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Database {
        @Bean
        @ServiceConnection
        MSSQLServerContainer mariadb() {
            return new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-latest")
                    .acceptLicense();
        }
    }

    @Override
    protected boolean caseInsensitiveByDefault() {
        return true;
    }

    @Override
    protected String expectedDatabase() {
        return "Microsoft SQL Server";
    }
}

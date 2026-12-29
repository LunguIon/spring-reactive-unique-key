package io.github.lunguion.uniquekey.it;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "spring.r2dbc.url=r2dbc:h2:mem:///unique_key_test?options=DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.r2dbc.username=sa",
        "spring.r2dbc.password=",
        "spring.sql.init.platform=h2"
})
public class H2UniqueKeyIT extends AbstractUniqueKeyContractTest{
    @Override
    protected boolean caseInsensitiveByDefault() {
        return false;
    }

    @Override
    protected String expectedDatabase() {
        return "H2";
    }
}

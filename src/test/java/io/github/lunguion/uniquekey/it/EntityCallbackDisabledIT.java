package io.github.lunguion.uniquekey.it;

import io.github.lunguion.uniquekey.TestcontainersConfiguration;
import io.github.lunguion.uniquekey.model.UserAccount;
import io.github.lunguion.uniquekey.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;
import reactor.test.StepVerifier;

@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = "unique-key.entity-callback.enabled=false")
class EntityCallbackDisabledIT extends AbstractIntegrationTest{
    @Autowired
    UserAccountRepository users;

    @Test
    void databaseConstraintStillProtectsTheData() {
        insertUser("ion@example.com", "ion");

        StepVerifier.create(users.save(new UserAccount(null, "ion@example.com", "other", null)))
                .expectError(DataIntegrityViolationException.class)
                .verify();
    }
}

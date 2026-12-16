package com.learn.springuniquekey.it;

import com.learn.springuniquekey.model.UserAccount;
import com.learn.springuniquekey.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;
import reactor.test.StepVerifier;

@TestPropertySource(properties = "unique-key.entity-callback.enabled=false")
public class EntityCallbackDisabledIT extends AbstractIntegrationTest{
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

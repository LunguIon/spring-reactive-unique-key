package com.learn.springuniquekey.it;

import com.learn.springuniquekey.UniqueConstraintViolationException;
import com.learn.springuniquekey.annotation.UniqueReactive;
import com.learn.springuniquekey.facade.ReactiveValidator;
import com.learn.springuniquekey.model.EventRegistration;
import com.learn.springuniquekey.model.UserAccount;
import com.learn.springuniquekey.validator.ReactiveUniqueValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

abstract class AbstractUniqueKeyContractTest extends AbstractIntegrationTest {


    @Autowired
    ReactiveValidator validator;

    @Autowired
    ReactiveUniqueValidator uniqueValidator;

    protected abstract boolean caseInsensitiveByDefault();

    protected abstract String expectedDatabase();

    @Test
    void caseDifferenceFollowsTheDatabaseCollation() {
        insertUser("ion@example.com", "ion");
        var user = new UserAccount(null, "ION@example.com", "other", null);

        if (caseInsensitiveByDefault()) {
            expectViolation(user, "email");
        } else {
            expectValid(user);
        }
    }

    @Test
    void runAgainstTheExpectedDatabase() {
        String product = client.getConnectionFactory().getMetadata().getName();
        assertThat(product).containsIgnoringCase(expectedDatabase());
    }

    @UniqueReactive(entity = UserAccount.class, fields = "email")
    record SignUpRequest(String email) {
    }

    @UniqueReactive(entity = UserAccount.class, fields = "doesNotExist")
    record MisconfiguredRequest(String email) {
    }

    // --- single-field rules ---------------------------------------------------

    @Test
    void newUserWithUniqueValuesPasses() {
        var user = new UserAccount(null, "ion@example.com", "ion", null);
        expectValid(user);
    }

    @Test
    void duplicateEmailIsRejectedWith409AndFieldName() {
        insertUser("ion@example.com", "ion");
        var user = new UserAccount(null, "ion@example.com", "someone-else", null);

        StepVerifier.create(validator.validate(user))
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOfSatisfying(UniqueConstraintViolationException.class, ex -> {
                            assertThat(ex.getFields()).containsExactly("email");
                            assertThat(ex.getStatusCode().value()).isEqualTo(409);
                            assertThat(ex.getBody().getDetail()).isEqualTo("email must be unique");
                        }))
                .verify();
    }

    @Test
    void duplicateUsernameReportsUsernameNotEmail() {
        insertUser("ion@example.com", "ion");
        expectViolation(new UserAccount(null, "other@example.com", "ion", null), "username");
    }

    @Test
    void whitespaceIsNotNormalisedBecauseTheDatabaseDoesNotEither() {
        insertUser("ion@example.com", "ion");
        var user = new UserAccount(null, "  ion@example.com ", "other", null);
        expectValid(user);
    }

    // --- updates --------------------------------------------------------------

    @Test
    void updatingOwnRowDoesNotConflictWithItself() {
        Long id = insertUser("ion@example.com", "ion");
        expectValid(new UserAccount(id, "ion@example.com", "ion", null));
    }

    @Test
    void updatingToAnotherUsersEmailIsRejected() {
        insertUser("ion@example.com", "ion");
        Long otherId = insertUser("maria@example.com", "maria");
        expectViolation(new UserAccount(otherId, "ion@example.com", "maria", null), "email");
    }

    // --- composite rules ------------------------------------------------------

    @Test
    void sameEmailOnDifferentEventIsAllowed() {
        insertRegistration(1, "ion@example.com");
        expectValid(new EventRegistration(null, 2L, "ion@example.com"));
    }

    @Test
    void sameEmailOnSameEventIsRejected() {
        insertRegistration(1, "ion@example.com");
        expectViolation(new EventRegistration(null, 1L, "ion@example.com"), "eventId", "attendeeEmail");
    }

    @Test
    void ruleWithANullPartIsSkippedLikeSqlUnique() {
        insertRegistration(1, "ion@example.com");
        expectValid(new EventRegistration(null, null, "ion@example.com"));
    }

    // --- DTOs, misconfiguration, plain objects --------------------------------

    @Test
    void dtoIsCheckedAgainstTheEntityTable() {
        insertUser("ion@example.com", "ion");
        expectViolation(new SignUpRequest("ion@example.com"), "email");
    }

    @Test
    void unknownFieldIsReportedAsProgrammingError() {
        StepVerifier.create(validator.validate(new MisconfiguredRequest("ion@example.com")))
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessageContaining("doesNotExist"))
                .verify();
    }

    @Test
    void objectWithoutRulesPassesThroughUnchanged() {
        expectValid("just a string");
    }

    // --- helpers --------------------------------------------------------------

    private <T> void expectValid(T target) {
        StepVerifier.create(validator.validate(target))
                .expectNext(target)
                .verifyComplete();
    }

    private void expectViolation(Object target, String... fields) {
        StepVerifier.create(validator.validate(target))
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOfSatisfying(UniqueConstraintViolationException.class,
                                ex -> assertThat(ex.getFields()).containsExactly(fields)))
                .verify();
    }
}

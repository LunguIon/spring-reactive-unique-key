package io.github.lunguion.uniquekey.it;

import io.github.lunguion.uniquekey.TestcontainersConfiguration;
import io.github.lunguion.uniquekey.UniqueConstraintViolationException;
import io.github.lunguion.uniquekey.r2dbc.UniqueKeyEntityCallback;
import io.github.lunguion.uniquekey.model.UserAccount;
import io.github.lunguion.uniquekey.repository.UserAccountRepository;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
class EntityCallbackIT extends AbstractIntegrationTest {

    @Autowired
    UserAccountRepository userAccountRepository;

    @Autowired
    UniqueKeyEntityCallback callback;

    @Test
    void duplicateIsRejectedBeforeReachingTheDatabase() {
        insertUser("ion@example.com", "ion");

        StepVerifier.create(userAccountRepository.save(new UserAccount(null, "ion@example.com", "other", null)))
                .expectError(UniqueConstraintViolationException.class)
                .verify();
        StepVerifier.create(userAccountRepository.count()).expectNext(1L).verifyComplete();
    }

    @Test
    void updatingOwnRowSucceeds() {
        Long id = insertUser("ion@example.com", "ion");

        StepVerifier.create(userAccountRepository.save(new UserAccount(id, "ion@example.com", "ion-renamed", null)))
                .expectNextCount(1)
                .verifyComplete();
    }

    @RepeatedTest(5)
    void concurrentSavesLetExactlyOneThrough() {
        var first = new UserAccount(null, "race@example.com", "racer-1", null);
        var second = new UserAccount(null, "race@example.com", "racer-2", null);

        StepVerifier.create(Flux.merge(attempt(first), attempt(second)).collectList())
                .assertNext(outcomes -> assertThat(outcomes).hasSize(2).containsOnlyOnce("saved"))
                .verifyComplete();
    }

    private Mono<String> attempt(UserAccount user) {
        return userAccountRepository.save(user).thenReturn("saved")
                .onErrorResume(UniqueConstraintViolationException.class, _ -> Mono.just("rejected by validator"))
                .onErrorResume(DataIntegrityViolationException.class, _ -> Mono.just("rejected by database"));
    }
}

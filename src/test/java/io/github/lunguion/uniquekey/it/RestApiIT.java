package io.github.lunguion.uniquekey.it;

import io.github.lunguion.uniquekey.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Map;

@Import(TestcontainersConfiguration.class)
class RestApiIT extends AbstractIntegrationTest {
    @Autowired
    WebTestClient http;

    @Test
    void validSignUpReturns201() {
        http.post().uri("/users")
                .bodyValue(Map.of("email", "ion@example.com", "username", "ion"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isNotEmpty();
    }

    @Test
    void duplicateSignUpReturns409ProblemDetail() {
        insertUser("ion@example.com", "ion");

        http.post().uri("/users")
                .bodyValue(Map.of("email", "ion@example.com", "username", "other"))
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.detail").isEqualTo("email must be unique")
                .jsonPath("$.fields[0]").isEqualTo("email");
    }

}

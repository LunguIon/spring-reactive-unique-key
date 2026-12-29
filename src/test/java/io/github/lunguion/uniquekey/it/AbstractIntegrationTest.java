package io.github.lunguion.uniquekey.it;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.r2dbc.core.DatabaseClient;

@SpringBootTest
@AutoConfigureWebTestClient
abstract class AbstractIntegrationTest {

    @Autowired
    protected DatabaseClient client;

    @BeforeEach
    void cleanDatabase() {
        client.sql("DELETE FROM event_registration").then()
                .then(client.sql("DELETE FROM user_account").then())
                .block();
    }

    protected Long insertUser(String email, String username) {
        client.sql("INSERT INTO user_account(email, username) VALUES(:email, :username)")
                .bind("email", email)
                .bind("username", username)
                .then()
                .block();

        return client.sql("SELECT id FROM user_account WHERE email = :email").bind("email", email)
                .map(row -> row.get("id", Long.class))
                .one()
                .block();
    }

    protected void insertRegistration(long eventId, String email) {
        client.sql("INSERT INTO event_registration (event_id, attendee_email) VALUES (:eventId, :email)")
                .bind("eventId", eventId)
                .bind("email", email)
                .then()
                .block();
    }
}

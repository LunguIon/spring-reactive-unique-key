package com.learn.springuniquekey.it;

import com.learn.springuniquekey.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Import;
import org.springframework.r2dbc.core.DatabaseClient;

@SpringBootTest
@AutoConfigureWebTestClient
@Import(TestcontainersConfiguration.class)
abstract class AbstractIntegrationTest {

    @Autowired
    protected DatabaseClient client;

    @BeforeEach
    void cleanDatabase() {
        client.sql("TRUNCATE user_account, event_registration RESTART IDENTITY ").then().block();
    }

    protected Long insertUser(String email, String username) {
        return client.sql("INSERT INTO user_account(email, username) VALUES(:email, :username) RETURNING id")
                .bind("email", email)
                .bind("username", username)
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

CREATE TABLE user_account (
                              id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                              email        VARCHAR(255) NOT NULL UNIQUE,
                              username     VARCHAR(50)  NOT NULL UNIQUE,
                              phone_number VARCHAR(30)  UNIQUE
);
CREATE TABLE event_registration (
                                    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                    event_id       BIGINT       NOT NULL,
                                    attendee_email VARCHAR(255) NOT NULL,
                                    UNIQUE (event_id, attendee_email)
);
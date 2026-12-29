CREATE TABLE user_account (
                              id           BIGINT IDENTITY(1,1) PRIMARY KEY,
                              email        VARCHAR(255) NOT NULL UNIQUE,
                              username     VARCHAR(50)  NOT NULL UNIQUE,
                              phone_number VARCHAR(30)  NULL
);
-- SQL Server's UNIQUE allows only one NULL; a filtered index restores standard SQL behaviour.
CREATE UNIQUE INDEX ux_user_account_phone ON user_account (phone_number) WHERE phone_number IS NOT NULL;

CREATE TABLE event_registration (
                                    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
                                    event_id       BIGINT       NOT NULL,
                                    attendee_email VARCHAR(255) NOT NULL,
                                    CONSTRAINT ux_event_attendee UNIQUE (event_id, attendee_email)
);
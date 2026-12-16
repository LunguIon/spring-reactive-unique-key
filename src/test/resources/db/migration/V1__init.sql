create table user_account (
                              id           bigserial primary key,
                              email        varchar(255) not null unique,
                              username     varchar(50)  not null unique,
                              phone_number varchar(30)  unique
);
create table event_registration (
                                    id             bigserial primary key,
                                    event_id       bigint       not null,
                                    attendee_email varchar(255) not null,
                                    unique (event_id, attendee_email)
);
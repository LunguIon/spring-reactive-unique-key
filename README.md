# Reactive Unique Key

Reactive unique-constraint validation for **Spring Data R2DBC**. Declare which fields must be unique, and get a clean
**HTTP 409** with the offending field names *before* the row reaches the database, instead of a `500` caused by
`DuplicateKeyException`.

```java
@Unique(entity = UserAccount.class, fields = "email")
@Unique(entity = UserAccount.class, fields = "username")
public record UserAccount(@Id Long id, String email, String username) {}
```

```http
HTTP/1.1 409 Conflict
Content-Type: application/problem+json

{ "title": "Conflict", "status": 409, "detail": "email must be unique", "fields": ["email"] }
```

[![CI](https://github.com/LunguIon/spring-reactive-unique-key/actions/workflows/ci.yml/badge.svg)](https://github.com/LunguIon/spring-reactive-unique-key/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Java 17+](https://img.shields.io/badge/Java-17%2B-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.x-6db33f)

---

## Why

Bean Validation (`@Valid`) is synchronous, so it cannot ask a reactive database whether a value is already taken.
Without a check of your own, a duplicate only surfaces when the database rejects the `INSERT`. By then you have a
`DataIntegrityViolationException`, a `500` response, and no clean way to tell the client which field was the problem.

This library runs that check reactively, through the same Spring Data R2DBC connection your application already uses,
and turns a duplicate into a structured `409 Conflict`.

## Features

- **Single-field and composite rules.** Repeat `@Unique` for independent rules, or list several fields in one
  annotation for a composite key.
- **Updates don't conflict with themselves.** The row's own `@Id` is excluded from the check.
- **Automatic or explicit.** Validate on every `repository.save()` through an entity callback, or call
  `ReactiveValidator` yourself, for example on a request DTO.
- **Database-agnostic.** Queries are built by Spring Data, so table names, column names (`@Table`, `@Column`) and SQL
  dialect always match your database.
- **Tested on six databases:** PostgreSQL, H2, MySQL, MariaDB, SQL Server and Oracle.
- **Zero configuration.** It's a Spring Boot starter: add the dependency and it's active.

## Requirements

| | Version |
|---|---|
| Java | 17 or later |
| Spring Boot | 4.x |
| Data access | Spring Data R2DBC, plus the R2DBC driver for your database |

## Installation

> **Not yet published to Maven Central.** Until the first release, build it locally with `./mvnw install` (see
> [Building from source](#building-from-source)) and use the snapshot version below.

**Maven**

```xml
<dependency>
    <groupId>io.github.lunguion</groupId>
    <artifactId>reactive-unique-key-spring-boot-starter</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

**Gradle**

```kotlin
implementation("io.github.lunguion:reactive-unique-key-spring-boot-starter:0.1.0-SNAPSHOT")
```

The starter brings in `spring-boot-starter-data-r2dbc`. You still choose and add your own R2DBC driver, for example
`org.postgresql:r2dbc-postgresql`.

## Quick start

### 1. Declare the rules

```java
@Unique(entity = UserAccount.class, fields = "email")
@Unique(entity = UserAccount.class, fields = "username")
public record UserAccount(@Id Long id, String email, String username) {}
```

### 2a. Let saves be checked automatically

With the starter on the classpath, every `save()` through a Spring Data repository or `R2dbcEntityTemplate` is
validated first:

```java
userAccountRepository.save(new UserAccount(null, "ion@example.com", "ion"))
        // emits UniqueConstraintViolationException if the email or username is taken
```

### 2b. Or validate explicitly, for example a request DTO

```java
@Unique(entity = UserAccount.class, fields = "email")
@Unique(entity = UserAccount.class, fields = "username")
public record SignUpRequest(String email, String username) {}
```

```java
@PostMapping("/users")
@ResponseStatus(HttpStatus.CREATED)
Mono<UserAccount> signUp(@RequestBody Mono<SignUpRequest> request) {
    return request
            .flatMap(reactiveValidator::validate)   // 409 if the email or username is taken
            .map(SignUpRequest::toEntity)
            .flatMap(userAccountRepository::save);
}
```

`ReactiveValidator.validate(target)` emits the target unchanged when it's valid, so it fits anywhere in a reactive
chain.

### 3. Get a proper error response

`UniqueConstraintViolationException` is a Spring `ErrorResponseException` with status `409` and a `fields` property.
To have WebFlux render it as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details, enable:

```properties
spring.webflux.problemdetails.enabled=true
```

## How rules work

| Situation | Behaviour |
|---|---|
| One field per `@Unique` | That field must be unique on its own. Repeat the annotation for more independent rules. |
| Several fields in one `@Unique` | The **combination** must be unique, like a composite `UNIQUE (a, b)` constraint. |
| The object has an id | Rows with the same id are ignored, so updating a row never conflicts with itself. |
| A rule's field is `null` | The rule is skipped. SQL `UNIQUE` constraints never treat `NULL` as a duplicate either. |
| Annotated class is a DTO | `entity` names the table to check. DTO field names must match the entity's **property** names. |

`fields` are **Java property names** (`phoneNumber`), not column names (`phone_number`). They're mapped to columns
through Spring Data, so `@Table` and `@Column` are respected.

Customise the message with `message`. `{fields}` is replaced with the field names:

```java
@Unique(entity = UserAccount.class, fields = "email", message = "This email is already registered")
```

### The validator mirrors your database constraint

The validator answers one question: *would the database's unique constraint reject this row?* So it compares values
exactly as your database does:

- **No trimming.** `" ion@example.com "` and `"ion@example.com"` are different values, for the database and for the
  validator.
- **Case sensitivity follows your database's collation.** MySQL, MariaDB and SQL Server compare text
  case-insensitively by default; PostgreSQL, Oracle and H2 don't. The validator automatically agrees with whichever
  you use.

If you want inputs normalised, normalise them before validating, for example in a record's compact constructor:

```java
public record SignUpRequest(String email, String username) {
    public SignUpRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
        username = username == null ? null : username.strip();
    }
}
```

## Important: keep your database constraint

This library checks **before** writing, which gives friendly errors but isn't atomic. Two concurrent requests can both
pass the check, and only one insert should win. **Always keep a real `UNIQUE` constraint in your schema.** It remains
the actual guarantee; this library makes the common case pleasant.

## Automatic vs explicit validation

- **The entity callback** covers every save through a repository or `R2dbcEntityTemplate`. It doesn't see raw
  `DatabaseClient` SQL or DTOs.
- **`ReactiveValidator`** works on any object, including DTOs, wherever you call it.

If you validate a DTO explicitly and then save the entity through a repository, both run, which costs one extra query
per rule. Pick one approach per use case, or switch the callback off:

```properties
unique-key.entity-callback.enabled=false
```

| Property | Default | Description |
|---|---|---|
| `unique-key.entity-callback.enabled` | `true` | Validate entities automatically before every repository save. |

## Supported databases

Every database runs the same contract test suite:

| Database | Version tested | Case-insensitive by default |
|---|---|---|
| PostgreSQL | 18 | no |
| H2 | 2.x (in-memory) | no |
| MySQL | 8.4 | yes |
| MariaDB | 11.8 | yes |
| SQL Server | 2022 | yes |
| Oracle | Free 23 | no |

> **SQL Server and `NULL`:** unlike the SQL standard, SQL Server's `UNIQUE` constraint allows only **one** `NULL`
> per column. This library skips `NULL` values, following the standard, so a second `NULL` passes the validator but
> is rejected by the database. For standard behaviour on a nullable column, use a filtered index:
>
> ```sql
> CREATE UNIQUE INDEX ux_user_phone ON user_account (phone_number) WHERE phone_number IS NOT NULL;
> ```

## Extending: custom reactive constraints

`@Unique` is one implementation of a small extension point. To add your own reactive constraint, implement
`io.github.lunguion.uniquekey.spi.ReactiveConstraintValidator` and register it as a bean. `ReactiveValidator` and
the entity callback pick it up automatically:

```java
public interface ReactiveConstraintValidator<A extends Annotation> {
    Class<A> annotationType();
    Mono<Void> validate(A annotation, Object target);
}
```

## Building from source

**Prerequisites:** JDK 25 (the library targets Java 17, but the tests use Java 25 features) and Docker for the
integration tests. The Maven wrapper is included, so you don't need Maven installed.

```bash
./mvnw verify                                  # unit tests + integration tests on PostgreSQL and H2
./mvnw verify -Pall-databases                  # also MySQL, MariaDB, SQL Server and Oracle
./mvnw verify -Pall-databases -Dit.test=OracleUniqueKeyIT   # a single database
./mvnw install                                 # install the snapshot into your local Maven repository
```

The first `-Pall-databases` run downloads the database images; SQL Server and Oracle are over a gigabyte each. The
SQL Server image only runs on x86-64 machines, so on Apple Silicon run the other databases individually.

### Running the demo app

The test sources include a small WebFlux app with Swagger UI, backed by PostgreSQL through Docker Compose:

```bash
./mvnw spring-boot:test-run
```

Then open <http://localhost:8080/swagger-ui.html> and try `POST /users` twice with the same email.

### Project layout

```
src/main/java/io/github/lunguion/uniquekey/
├── Unique, ReactiveValidator, UniqueConstraintViolationException   public API
├── spi/            ReactiveConstraintValidator: the extension point
├── r2dbc/          R2DBC implementation and entity callback
└── autoconfigure/  Spring Boot auto-configuration

src/test/java/io/github/lunguion/uniquekey/
├── it/             integration tests: AbstractUniqueKeyContractTest + one subclass per database
├── unit/           auto-configuration tests (no Docker)
└── model/, repository/, web/   the demo app used by the tests
```

## Contributing

Contributions are welcome: bug reports, new databases, new reactive constraints, documentation. Please read
[CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request, and make sure `./mvnw verify` passes.

## Project status

Version `0.1.0-SNAPSHOT`. The API may still change before `1.0`.

## License

[MIT](LICENSE) © 2026 Ion Lungu

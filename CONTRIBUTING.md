# Contributing to Reactive Unique Key

Thanks for your interest in improving this project! Bug reports, fixes, support for new databases, new reactive
constraints and documentation improvements are all welcome.

## Before you start

- **Small fixes** (typos, docs, an obvious bug): open a pull request directly.
- **Anything bigger** (a new feature, a new public API, a behaviour change): please
  [open an issue](https://github.com/LunguIon/spring-reactive-unique-key/issues) first, so we can agree on the
  approach before you spend time on it.

## Development setup

You need:

- **JDK 25.** The library is compiled for Java 17, but the tests use Java 25 features.
- **Docker**, for the integration tests (Testcontainers).
- **No Maven installation:** use the included wrapper, `./mvnw` (or `mvnw.cmd` on Windows).

```bash
git clone https://github.com/LunguIon/spring-reactive-unique-key.git
cd spring-reactive-unique-key
./mvnw verify
```

If `./mvnw` reports `release version 25 not supported`, your terminal is using an older JDK. Point `JAVA_HOME` at a
JDK 25 and try again.

> **IntelliJ users:** the wrapper is pinned to Maven **3.9.x** on purpose. IntelliJ's Maven import doesn't support
> Maven 3.10 yet and fails with `No implementation for ArtifactHandlerManager was bound`. Please don't upgrade the
> wrapper to 3.10 until IntelliJ supports it.

The repository includes an `.editorconfig`. Most editors pick it up automatically, so files keep consistent line
endings and a final newline.

## Running the tests

| Command | What it runs | Needs Docker |
|---|---|---|
| `./mvnw test` | unit tests only (`*Test`) | no |
| `./mvnw verify` | unit tests + integration tests (`*IT`) on PostgreSQL and H2 | yes |
| `./mvnw verify -Pall-databases` | the above + MySQL, MariaDB, SQL Server, Oracle | yes |
| `./mvnw verify -Pall-databases -Dit.test=OracleUniqueKeyIT` | a single database | yes |

The heavy databases are tagged `all-databases` and only run with the profile. CI runs them on every pull request, so
you don't have to run all of them locally. The SQL Server image only runs on x86-64, so on Apple Silicon leave that one
to CI.

After renaming or deleting test classes, run `./mvnw clean verify`. Otherwise old compiled classes in `target/` can
still run.

## How the tests are organised

- **`AbstractUniqueKeyContractTest`** holds the behaviour every database must show. Each `*UniqueKeyIT` subclass only
  says how to connect to its database; the tests themselves are shared.
- **New behaviour goes into the contract** whenever it touches the database, so it's automatically checked on all six
  databases.
- **Each subclass declares `expectedDatabase()`**, and the contract checks that the test really is connected to that
  database. That guards against a test silently running on the wrong one.
- **Test data is inserted with plain SQL** through `DatabaseClient`, deliberately bypassing the library, so a bug in
  the library can't hide itself in the test data.

### Adding support for a new database

1. Add the R2DBC driver, the JDBC driver and the Testcontainers module to `pom.xml`, all with `<scope>test</scope>`.
2. Add `src/test/resources/schema-<platform>.sql` with the two test tables.
3. Add `<Database>UniqueKeyIT extends AbstractUniqueKeyContractTest`, with a nested `@TestConfiguration` that provides
   the container, `@TestPropertySource(properties = "spring.sql.init.platform=<platform>")`,
   `@Tag("all-databases")` and `@DirtiesContext`. The existing `MySqlUniqueKeyIT` is a good template.
4. Implement `caseInsensitiveByDefault()` and `expectedDatabase()` for that database.
5. Add the database to the CI matrix in `.github/workflows/ci.yml`, and to the table in the README.

## Guidelines for library code (`src/main`)

This code ends up inside other people's applications, so it has a few extra rules:

- **Java 17 only.** Don't use language features or APIs newer than Java 17 in `src/main`; the build enforces this.
  Tests may use anything up to Java 25.
- **No new compile-scope dependencies without discussion.** Every dependency of the library becomes a dependency of
  every application that uses it. Test-only dependencies are fine.
- **Keep the public API small.** Users import only from `io.github.lunguion.uniquekey`. Implementation details belong
  in sub-packages (`r2dbc`, `autoconfigure`); extension points belong in `spi`. Changing anything in the root package
  or `spi` is a breaking change, and needs a note in the pull request.
- **The validator mirrors the database constraint.** It should accept exactly what the database's `UNIQUE` constraint
  would accept: no trimming, no case folding, `NULL` never counts as a duplicate. Please keep that principle.
- **Add Javadoc to new public types and methods.**

## Commits and branches

- Branch from `main`, using a prefix that describes the work: `feature/…`, `fix/…`, `docs/…`, `test/…`, `build/…`.
- Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`, `docs:`,
  `test:`, `build:`, `ci:`, `refactor:`. For example: `fix: skip rules whose composite part is null`.
- Keep pull requests focused. Two unrelated changes are easier to review as two pull requests.

## Pull requests

1. Make sure `./mvnw verify` passes locally.
2. Open the pull request against `main` and fill in the template.
3. CI runs the full suite on all six databases. A pull request can be merged once CI is green and it has been
   reviewed.

## Reporting bugs

Please [open an issue](https://github.com/LunguIon/spring-reactive-unique-key/issues) and include:

- the library, Spring Boot and Java versions;
- your database and its version;
- the entity or DTO with its `@Unique` annotations, and the table definition;
- what you expected, what happened instead, and the stack trace if there is one.

A small project or failing test that reproduces the problem is the fastest way to get it fixed.

## License

By contributing, you agree that your contributions are licensed under the [MIT License](LICENSE), the same licence as
the project.

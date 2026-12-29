## What does this change?

<!-- A short description of the change and why it's needed. Link the issue it closes, e.g. "Closes #12". -->

## Type of change

- [ ] Bug fix
- [ ] New feature
- [ ] Support for a new database
- [ ] Documentation
- [ ] Build / CI

## Checklist

- [ ] `./mvnw verify` passes locally
- [ ] New behaviour is covered by a test (database behaviour goes in `AbstractUniqueKeyContractTest`)
- [ ] `src/main` uses nothing newer than Java 17, and adds no new compile-scope dependency (or this PR explains why)
- [ ] Changes to the public API (`io.github.lunguion.uniquekey` or `spi`) are described above
- [ ] The README is updated if users will notice the change

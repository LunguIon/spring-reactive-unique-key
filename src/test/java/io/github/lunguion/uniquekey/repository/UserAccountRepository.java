package io.github.lunguion.uniquekey.repository;

import io.github.lunguion.uniquekey.model.UserAccount;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UserAccountRepository extends ReactiveCrudRepository<UserAccount, Long> {
}

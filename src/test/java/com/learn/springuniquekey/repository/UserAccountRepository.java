package com.learn.springuniquekey.repository;

import com.learn.springuniquekey.model.UserAccount;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UserAccountRepository extends ReactiveCrudRepository<UserAccount, Long> {
}

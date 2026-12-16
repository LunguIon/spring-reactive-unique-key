package com.learn.springuniquekey.repository;

import com.learn.springuniquekey.model.EventRegistration;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface EventRegistrationRepository extends ReactiveCrudRepository<EventRegistration, Long> {
}

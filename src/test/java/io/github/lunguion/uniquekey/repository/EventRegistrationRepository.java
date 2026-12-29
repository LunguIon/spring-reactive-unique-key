package io.github.lunguion.uniquekey.repository;

import io.github.lunguion.uniquekey.model.EventRegistration;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface EventRegistrationRepository extends ReactiveCrudRepository<EventRegistration, Long> {
}

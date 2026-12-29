package io.github.lunguion.uniquekey.model;

import io.github.lunguion.uniquekey.Unique;
import org.springframework.data.annotation.Id;

@Unique(entity = EventRegistration.class, fields = {"eventId", "attendeeEmail"})
public record EventRegistration(
        @Id Long id,
        Long eventId,
        String attendeeEmail
) {
}

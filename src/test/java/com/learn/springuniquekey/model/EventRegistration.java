package com.learn.springuniquekey.model;

import com.learn.springuniquekey.annotation.UniqueReactive;
import org.springframework.data.annotation.Id;

@UniqueReactive(entity = EventRegistration.class, fields = {"eventId", "attendeeEmail"})
public record EventRegistration(
        @Id Long id,
        Long eventId,
        String attendeeEmail
) {
}

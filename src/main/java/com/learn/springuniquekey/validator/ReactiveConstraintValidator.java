package com.learn.springuniquekey.validator;

import reactor.core.publisher.Mono;

import java.lang.annotation.Annotation;

public interface ReactiveConstraintValidator<A extends Annotation, T> {
    Mono<Void> validate(A annotation, T value);
}

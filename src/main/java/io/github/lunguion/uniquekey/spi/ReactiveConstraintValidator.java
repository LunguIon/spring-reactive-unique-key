package io.github.lunguion.uniquekey.spi;

import reactor.core.publisher.Mono;

import java.lang.annotation.Annotation;

public interface ReactiveConstraintValidator<A extends Annotation> {
    Class<A> annotationType();

    Mono<Void> validate(A annotation, Object target);
}

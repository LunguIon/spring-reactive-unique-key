package com.learn.springuniquekey.facade;

import com.learn.springuniquekey.validator.ReactiveConstraintValidator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.annotation.Annotation;
import java.util.List;

public class ReactiveValidator {

    private final List<ReactiveConstraintValidator<?>> validators;

    public ReactiveValidator(List<ReactiveConstraintValidator<?>> validators) {
        this.validators = validators;
    }

    public <T> Mono<T> validate(T target) {
        return Flux.fromIterable(validators)
                .concatMap(validator -> run(validator, target))
                .then(Mono.just(target));
    }

    private <A extends Annotation> Mono<Void> run(ReactiveConstraintValidator<A> validator, Object target) {
        A[] annotations = target.getClass().getAnnotationsByType(validator.annotationType());
        return Flux.fromArray(annotations)
                .concatMap(annotation -> validator.validate(annotation, target))
                .then();
    }
}

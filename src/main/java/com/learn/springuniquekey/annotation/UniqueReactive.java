package com.learn.springuniquekey.annotation;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(UniqueReactive.List.class)
@Documented
public @interface UniqueReactive {

    String[] fields();

    String message() default "{fields} must be unique";

    Class<?> entity();

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        UniqueReactive[] value();
    }

}

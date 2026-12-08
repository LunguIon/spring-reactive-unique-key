package com.learn.springuniquekey.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
public @interface UniqueReactive {

    String[] fields();

    String message() default "Default value  found";

    Class<?> entity();

}

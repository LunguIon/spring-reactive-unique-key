package io.github.lunguion.uniquekey;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Unique.List.class)
@Documented
public @interface Unique {

    String[] fields();

    String message() default "{fields} must be unique";

    Class<?> entity();

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        Unique[] value();
    }

}

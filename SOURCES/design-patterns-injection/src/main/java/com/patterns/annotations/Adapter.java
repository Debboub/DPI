package com.patterns.annotations;

import java.lang.annotation.*;


@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Repeatable(Adapters.class)
public @interface Adapter {
    Class<?> target();
    Class<?>[] sources();
    String[] mappings() default {};
}

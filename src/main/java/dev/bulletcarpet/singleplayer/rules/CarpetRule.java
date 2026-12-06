package dev.bulletcarpet.singleplayer.rules;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CarpetRule {
    String name() default "";

    String desc();

    String[] extra() default {};

    RuleCategory[] category();

    String[] options() default {};

    boolean strict() default true;

    String validator() default "";
}

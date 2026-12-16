package com.vltir.aoc.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ParameterizedTest(name = "{0}")
@ArgumentsSource(AocRunner.class)
@ExtendWith(AocRunner.class)
public @interface AocTest {
    String example() default "";
    String part1() default "";
    String part2() default "";
    String input() default "";
}

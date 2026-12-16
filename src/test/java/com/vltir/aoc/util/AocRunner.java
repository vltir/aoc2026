package com.vltir.aoc.util;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.params.support.AnnotationConsumer;
import org.junit.jupiter.params.support.ParameterDeclarations;

import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@NullMarked
public class AocRunner implements ArgumentsProvider, AnnotationConsumer<AocTest>, InvocationInterceptor {

    private @Nullable AocTest config;
    private static final Map<String, String> expectedResults = new HashMap<>();

    @Override
    public void accept(AocTest config) {
        this.config = config;
    }

    @Override
    public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context) throws Exception {
        Objects.requireNonNull(config);
        expectedResults.clear();
        List<Arguments> cases = new ArrayList<>();
        addExample(cases, "Part 1 (Example)", config.part1(), false);
        addExample(cases, "Part 2 (Example)", config.part2(), true);
        if (!config.input().isEmpty() && Files.exists(Path.of(config.input()))) {
            Path path = Path.of(config.input());
            addReal(cases, "Part 1 (REAL)", path, false);
            addReal(cases, "Part 2 (REAL)", path, true);
        }
        return cases.stream();
    }

    private void addExample(List<Arguments> cases, String name, String expected, boolean part2) {
        if (expected.isEmpty()) return;
        Objects.requireNonNull(config);
        expectedResults.put(name, expected);
        cases.add(Arguments.of(Named.of(name, config.example().lines()), part2, new Out()));
    }

    private void addReal(List<Arguments> cases, String name, Path path, boolean part2) throws Exception {
        cases.add(Arguments.of(Named.of(name, Files.lines(path)), part2, new Out()));
    }

    @Override
    public void interceptTestTemplateMethod(Invocation<@Nullable Void> invocation, ReflectiveInvocationContext<Method> ctx, ExtensionContext extCtx) throws Throwable {
        try {
            invocation.proceed();
        } finally {
            // Schließt den Files.lines()-Stream nach dem Testlauf sauber
            if (ctx.getArguments().getFirst() instanceof Stream<?> stream) {
                stream.close();
            }
        }

        Out out = (Out) ctx.getArguments().get(2);
        String displayName = extCtx.getDisplayName();

        if (expectedResults.containsKey(displayName)) {
            assertEquals(expectedResults.get(displayName), String.valueOf(out.value));
        } else {
            System.out.println("⭐ " + extCtx.getRequiredTestClass().getSimpleName() + " - " + displayName + ": " + out.value);
        }
    }
}

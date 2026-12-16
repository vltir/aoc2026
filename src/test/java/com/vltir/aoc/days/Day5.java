package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.function.IntUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Day5 implements Day {
    private static final Pattern APPEND = Pattern.compile("^\\[(\\d+)]$");
    private static final Pattern MULTIPLY = Pattern.compile("^\\[\\*(\\d+)]$");
    private static final Pattern DIVIDE = Pattern.compile("^\\[/(\\d+)]$");
    private static final Pattern REPLACE = Pattern.compile("^\\[(\\d+)->(\\d+)]$");

    @AocTest(
            example = """
                    [9] [*9] [/2] [1->9] [oct] [bksp]
                    """,
            part1 = "4268",
            input = "./inputs/day5.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        String line = input.findFirst().orElseThrow();
        List<IntUnaryOperator> operators = Arrays.stream(line.split(" "))
                .map(this::parseOperator)
                .toList();

        Set<Integer> results = findReachableValues(operators, part2);
        int sum = results.stream().mapToInt(Integer::intValue).sum();
        out.result(sum);
    }

    private Set<Integer> findReachableValues(List<IntUnaryOperator> operators, boolean part2) {
        Set<Integer> visited = new HashSet<>(Set.of(0));
        Queue<Integer> queue = new ArrayDeque<>(visited);

        int steps = 0;
        while (!queue.isEmpty() && (part2 || steps < 3)) {
            int levelSize = queue.size();
            for (int s = 0; s < levelSize; s++) {
                int current = queue.poll();

                for (IntUnaryOperator op : operators) {
                    int next = op.applyAsInt(current);
                    if (part2 && next > 9999) continue;

                    if (visited.add(next)) {
                        queue.add(next);
                    }
                }
            }
            steps++;
        }
        return visited;
    }

    private IntUnaryOperator parseOperator(String token) {
        if (token.equals("[oct]")) return this::oct;
        if (token.equals("[bksp]")) return this::bksp;

        Matcher m;
        if ((m = APPEND.matcher(token)).matches()) {
            int appendix = Integer.parseInt(m.group(1));
            return i -> append(i, appendix);
        }
        if ((m = MULTIPLY.matcher(token)).matches()) {
            int factor = Integer.parseInt(m.group(1));
            return i -> multiply(i, factor);
        }
        if ((m = DIVIDE.matcher(token)).matches()) {
            int divisor = Integer.parseInt(m.group(1));
            return i -> divide(i, divisor);
        }
        if ((m = REPLACE.matcher(token)).matches()) {
            String from = m.group(1);
            String to = m.group(2);
            return i -> replace(i, from, to);
        }

        throw new IllegalArgumentException("Unknown Token: " + token);
    }

    private int append(int in, int appendix) {
        if (in == 0) return appendix;
        return Integer.parseInt(in + String.valueOf(appendix));
    }

    private int multiply(int in, int factor) {
        return in * factor;
    }

    private int divide(int in, int divisor) {
        return in / divisor;
    }

    private int replace(int in, String from, String to) {
        return Integer.parseInt(String.valueOf(in).replace(from, to));
    }

    private int oct(int in) {
        return Integer.parseInt(Integer.toOctalString(in));
    }

    private int bksp(int in) {
        return in / 10;
    }
}

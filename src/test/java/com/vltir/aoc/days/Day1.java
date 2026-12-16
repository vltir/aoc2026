package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class Day1 implements Day {

    @AocTest(
            example = """
                    57
                    57
                    55
                    57
                    76
                    78
                    57
                    45
                    43
                    78
                    43
                    76
                    43
                    78
                    57
                    45
                    57
                    76
                    43
                    43
                    76
                    """,
            part1 = "186276",
            part2 = "193050",
            input = "./inputs/day1.txt"
    )
    public void run (Stream<String> input, boolean part2, Out out) {
        Map<Integer, Integer> idCounter = new HashMap<>();
        input.map(Integer::valueOf).forEach(id -> idCounter.put(id, idCounter.getOrDefault(id, 0) + 1));

        Comparator<Map.Entry<Integer, Integer>> comparator = Comparator.comparingInt(Map.Entry::getValue);
        if (!part2) {
            comparator = comparator.reversed();
        }

        int product = idCounter.entrySet().stream()
                .sorted(comparator)
                .limit(3)
                .mapToInt(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b);
        out.result(String.valueOf(product));
    }
}

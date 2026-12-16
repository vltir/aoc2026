package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day2 implements Day {

    @AocTest(
            example = """
                    obbvb
                    """,
            part1 = "16",
            part2 = "25",
            input = "./inputs/day2.txt"
    )
    public void run (Stream<String> input, boolean part2, Out out) {
        String line = input.findFirst().orElseThrow();
        if (part2) {
            line = line.chars()
                    .mapToObj(c -> (char) c)
                    .sorted(Comparator.comparingInt("rvbgyo"::indexOf))
                    .map(String::valueOf)
                    .collect(Collectors.joining());
        }
        String order = "roygbv";

        int state = 0;
        int distance = 0;

        for (char c : line.toCharArray()) {
            int instruction = order.indexOf(c);

            if (instruction > state) {
                distance += instruction - state;
            } else {
                distance += order.length() - state + instruction;
            }
            state = instruction;
        }

        out.result(String.valueOf(distance));
    }
}

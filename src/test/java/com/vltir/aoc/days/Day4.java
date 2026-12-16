package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day4 implements Day {

    @AocTest(
            example = """
                    rro??
                    ?g
                    ?g???
                    ??r?????
                    ??g?
                    ??
                    yy?v?o
                    ???v
                    b?g??
                    ?y??v?or
                    ????r?o
                    ??
                    ?????
                    ?r??v?r
                    """,
            part1 = "31",
            part2 = "16",
            input = "./inputs/day4.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        if (!part2) {
            out.result(input.mapToInt(this::findShortestSequence).sum());
        } else {
            out.result(this.findShortestSequence(input.collect(Collectors.joining())));
        }
    }

    private int findShortestSequence(String line) {
        outer: for (int i = 1; i <= line.length(); i++) {
            char[] pattern = new char[i]; // remember first i characters (empty: '\0')
            for (int j = 0; j < line.length(); j++) {
                char c = line.charAt(j);
                if (c == '?') continue;

                int col = j % i;
                if (pattern[col] == '\0') {
                    pattern[col] = c; // remember first occurring non '?' char in the sequence
                } else if (pattern[col] != c) {
                    continue outer;   // if there is a remembered character, and it doesn't match break out.
                }
            }
            return i;
        }
        return line.length();
    }
}

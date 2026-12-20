package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.List;
import java.util.stream.Stream;

public class Day8 implements Day {
    @AocTest(
            example = """
                    Seed: abcde
                    Password start: 60
                    Password length: 8
                    """,
            part1 = "dceacbed",
            part2 = "edebcaac",
            input = "./inputs/day8.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        List<String> lines = input.toList();
        String seed = lines.getFirst().split(": ")[1];
        long passwordStart = Long.parseLong(lines.get(1).split(": ")[1]);
        int passwordLength = Integer.parseInt(lines.get(2).split(": ")[1]);

        if (part2) {
            passwordStart += 100_000_000_000_000L;
        }

        StringBuilder result = new StringBuilder();
        for (int offset = 0; offset < passwordLength; offset++) {
            // 1-based index to 0-based index
            long targetIndex = (passwordStart - 1) + offset;
            result.append(findCharAt(seed, targetIndex));
        }

        out.result(result.toString());
    }

    private char findCharAt(String seed, long pos) {
        long l0 = seed.length();

        while (pos >= l0) {
            // searching for step i, that produced 'pos'
            // l0 + i*(i+1)/2 <= pos
            // inverse of Gaussian summation formula:
            long diff = pos - l0;
            long i = (long) ((Math.sqrt(1 + 8.0 * diff) - 1) / 2);

            long stepStart = l0 + (i * (i + 1)) / 2;

            // double-rounding correction:
            if (stepStart + i < pos) {
                i++;
                stepStart = l0 + (i * (i + 1)) / 2;
            } else if (stepStart > pos) {
                i--;
                stepStart = l0 + (i * (i + 1)) / 2;
            }

            // map index on source
            long offsetInStep = pos - stepStart;
            pos = (2 * i) - offsetInStep;
        }

        return seed.charAt((int) pos);
    }
}

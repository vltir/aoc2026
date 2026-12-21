package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Day11 implements Day {

    private static final Pattern INSTRUCTION_PATTERN = Pattern.compile(
            "acc = (?:acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?"
    );

    @AocTest(
            example = """
                    acc = acc + 48 if acc < 460
                    acc = 1538 - acc
                    acc = 2109 - acc if acc > 1055
                    acc = acc + 513
                    acc = acc + -8 if acc > 1554
                    acc = 3937 - acc
                    acc = 4773 - acc if acc > 2385
                    acc = acc + 1 if acc > 2380
                    acc = 4765 - acc if acc < 2382
                    acc = acc + -1 if acc < 2384
                    acc = 4769 - acc if acc < 2385
                    acc = acc + -359
                    """,
            part1 = "3545",
            part2 = "40",
            input = "./inputs/day11.txt"
    )
    @Override
    public void run(Stream<String> input, boolean part2, Out out) {
        List<Instruction> instructions = input.map(this::parse).toList();

        if (!part2) {
            long acc = 2026L;
            for (Instruction inst : instructions) {
                acc = inst.applyForward(acc);
            }
            out.result(acc);
            return;
        }

        List<Range> ranges = List.of(new Range(2026L, 2026L));
        for (Instruction inst : instructions.reversed()) {
            List<Range> next = new ArrayList<>(ranges.size() * 2);
            for (Range r : ranges) {
                inst.applyBackward(r, next);
            }
            ranges = merge(next);
        }

        out.result(ranges.stream().mapToLong(Range::size).sum());
    }

    private Instruction parse(String line) {
        Matcher m = INSTRUCTION_PATTERN.matcher(line);
        if (!m.matches()) {
            throw new IllegalArgumentException("Unknown instruction: " + line);
        }

        boolean isAdd = m.group(1) != null;
        long x = Long.parseLong(isAdd ? m.group(1) : m.group(2));
        char comp = m.group(3) != null ? m.group(3).charAt(0) : 0;
        long y = m.group(4) != null ? Long.parseLong(m.group(4)) : 0L;

        return new Instruction(isAdd, x, comp, y);
    }

    private static List<Range> merge(List<Range> ranges) {
        if (ranges.size() <= 1) {
            return ranges;
        }

        ranges.sort(Comparator.comparingLong(Range::min));
        List<Range> merged = new ArrayList<>(ranges.size());

        Range current = ranges.getFirst();
        for (int i = 1; i < ranges.size(); i++) {
            Range next = ranges.get(i);
            if (next.min() <= current.max() + 1) {
                current = new Range(current.min(), Math.max(current.max(), next.max()));
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);
        return merged;
    }

    private record Instruction(boolean isAdd, long x, char comp, long y) {

        long applyForward(long acc) {
            boolean conditionMet = comp == 0 || (comp == '<' ? acc < y : acc > y);
            if (!conditionMet) {
                return acc;
            }
            return isAdd ? acc + x : x - acc;
        }

        void applyBackward(Range r, List<Range> out) {
            Range inv = isAdd
                    ? new Range(r.min() - x, r.max() - x)
                    : new Range(x - r.max(), x - r.min());

            if (comp == 0) {
                out.add(inv);
                return;
            }

            if (comp == '<') {
                addIfValid(out, Math.max(r.min(), y), r.max());
                addIfValid(out, inv.min(), Math.min(inv.max(), y - 1));
            } else {
                addIfValid(out, r.min(), Math.min(r.max(), y));
                addIfValid(out, Math.max(inv.min(), y + 1), inv.max());
            }
        }

        private static void addIfValid(List<Range> out, long min, long max) {
            if (min <= max) {
                out.add(new Range(min, max));
            }
        }
    }

    private record Range(long min, long max) {
        long size() {
            return max - min + 1;
        }
    }
}

package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.stream.Stream;

public class Day3 implements Day {

    @AocTest(
            example = """
                    #######
                    #######
                    #######
                    #######
                    #######
                    #######
                    #######
                    """,
            part1 = "91",
            part2 = "196",
            input = "./inputs/day3.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        List<Pos> trees = new ArrayList<>();
        Iterator<String> iterator = input.iterator();
        for (int y = 0; iterator.hasNext(); y++) {
            String line = iterator.next();
            for (int x = 0; x < line.length(); x++) {
                if (line.charAt(x) == '#') {
                    trees.add(new Pos(x, y));
                }
            }
        }

        Set<Pos> treeSet = new HashSet<>(trees);
        int squares = 0;

        for (int i = 0; i < trees.size(); i++) {
            Pos a = trees.get(i);
            for (int j = 0; j < trees.size(); j++) {
                if (i == j) continue;
                Pos b = trees.get(j);

                int dx = b.x - a.x;
                int dy = b.y - a.y;

                if (!part2 && (dy != 0 || dx <= 0)) {
                    continue;
                }

                Pos c = new Pos(b.x() - dy, b.y() + dx);
                Pos d = new Pos(a.x() - dy, a.y() + dx);

                if (treeSet.contains(c) && treeSet.contains(d)) {
                    squares++;
                }
            }
        }
        out.result(String.valueOf(part2 ? squares / 4 : squares));
    }

    public record Pos (int x, int y) {}
}

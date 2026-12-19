package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.stream.Stream;

public class Day6 implements Day {
    @AocTest(
            example = """
                    7-8
                    6-9,8
                    1-4,6
                    5-7,6,2
                    9-2,4
                    3-1
                    8-3
                    """,
            part1 = "6",
            input = "./inputs/day6.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        HashMap<Integer, Set<Integer>> adj = new HashMap<>();
        input.forEach(line -> {
            if (line.isBlank()) return;
            String[] parts = line.trim().split("-");
            int node = Integer.parseInt(parts[0].trim());
            for (String token : parts[1].split(",")) {
                int neighbor = Integer.parseInt(token.trim());
                adj.computeIfAbsent(node, _ -> new HashSet<>()).add(neighbor);
                adj.computeIfAbsent(neighbor, _ -> new HashSet<>()).add(node);
            }
        });

        int size = (int) Math.sqrt(adj.size());
        int[][] grid = new int[size][size];

        // top left corner
        grid[0][0] = adj.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .findFirst()
                .orElseThrow()
                .getKey();

        // left column
        for (int i = 0; i < size - 1; i++) {
            int prev = grid[i][0];
            int back = (i > 0) ? grid[i - 1][0] : -1;

            grid[i + 1][0] = adj.get(prev).stream()
                    .filter(key -> key != back && adj.get(key).size() <= 3)
                    .findFirst()
                    .orElseThrow();
        }

        // top row
        for (int i = 0; i < size - 1; i++) {
            int prev = grid[0][i];
            // the neighbor that was already selected for left column is forbidden.
            int forbidden = (i == 0) ? grid[1][0] : grid[0][i - 1];

            grid[0][i + 1] = adj.get(prev).stream()
                    .filter(key -> key != forbidden && adj.get(key).size() <= 3)
                    .findFirst()
                    .orElseThrow();
        }

        // inner grid
        for (int y = 1; y < size; y++) {
            for (int x = 1; x < size; x++) {
                int left = grid[y][x - 1];
                int top = grid[y - 1][x];
                int diag = grid[y - 1][x - 1]; // known neighbor

                Set<Integer> topNeighbors = adj.get(top);
                grid[y][x] = adj.get(left).stream()
                        .filter(key -> key != diag && topNeighbors.contains(key))
                        .findFirst()
                        .orElseThrow();
            }
        }
        if (!part2) {
            out.result(grid[size / 2][size / 2]);
            return;
        }

        Map<Integer, int[]> gridPos = new HashMap<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                gridPos.put(grid[y][x], new int[]{x, y});
            }
        }

        int[] g1 = gridPos.get(1);
        int[] g2 = gridPos.get(2);
        int[] g3 = gridPos.get(3);

        // relative vecs
        long a1 = g2[0] - g1[0], b1 = g2[1] - g1[1];
        long a2 = g3[0] - g1[0], b2 = g3[1] - g1[1];

        // light 1: (47, 30), light 2: (29, 59), light 3: (56, 35)
        long dw2x = 29 - 47, dw2y = 59 - 30;
        long dw3x = 56 - 47, dw3y = 35 - 30;

        // der & base vecs
        long det = a1 * b2 - a2 * b1;
        long vx = (dw2x * b2 - dw3x * b1) / det;
        long vy = (dw2y * b2 - dw3y * b1) / det;
        long wx = (a1 * dw3x - a2 * dw2x) / det;
        long wy = (a1 * dw3y - a2 * dw2y) / det;

        // calc coords of 2026
        int[] g2026 = gridPos.get(2026);
        long dx = g2026[0] - g1[0];
        long dy = g2026[1] - g1[1];

        long finalX = 47 + dx * vx + dy * wx;
        long finalY = 30 + dx * vy + dy * wy;

        out.result(finalX + "," + finalY);
    }
}

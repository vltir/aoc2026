package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day10 implements Day {

    @AocTest(
            example = """
                    ###################
                    #@#...#@....#@....#
                    #.#.#.#.###.#.#####
                    #...#.#.#.#.#.#...#
                    #.#####.#.#.#.#.#.#
                    #....S#...#S#...#S#
                    ###################
                    
                    #########################
                    #@..#.#@....#@..#.#@....#
                    #.###.#.#####.#.#.#####.#
                    #.....#.#...#.#.#.#.#...#
                    #####.#.#.###.###.#.#.###
                    #....S#....S#....S#....S#
                    #########################
                    
                    #########################
                    #@..#...#@....#.#@......#
                    #.#.#.#.#.#####.#.#.#####
                    #.#...#.#.#.....#.#.....#
                    #.#######.#.###.#.#####.#
                    #...#...#.#...#.#.#...#.#
                    #.#.#.###.###.#.#.###.#.#
                    #.#....S#.....#S#...#..S#
                    #########################
                    """,
            part1 = "48384",
            input = "./inputs/day10.txt"
    )
    public void run (Stream<String> input, boolean part2, Out out) {
        long product = Arrays.stream(input.collect(Collectors.joining("\n")).split("\n\n"))
                .map(region -> Arrays.stream(region.split("\n"))
                        .map(String::toCharArray)
                        .toArray(char[][]::new)
                ).mapToLong(region -> processRegion(region, part2))
                .reduce(1, (a,b) -> a * b);
        out.result(product);
    }

    private int processRegion(char[][] region, boolean part2) {
        int[][] distance = new int[region.length][region[0].length];
        for (int[] row : distance) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        List<Pos> shelters = new ArrayList<>();
        List<Pos> initialRobots = new ArrayList<>();
        for (int y = 0; y < region.length; y++) {
            for (int x = 0; x < region[0].length; x++) {
                if (region[y][x] == 'S') {
                    shelters.add(new Pos(x, y));
                } else if (region[y][x] == '@') {
                    initialRobots.add(new Pos(x, y));
                }
            }
        }

        Queue<Pos> queue = new LinkedList<>();
        for (Pos shelter : shelters) {
            queue.add(shelter);
            distance[shelter.y()][shelter.x()] = 0;
        }

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        while(!queue.isEmpty()) {
            Pos pos = queue.poll();
            for (int[] dir : dirs) {
                int nx = pos.x() + dir[0];
                int ny = pos.y() + dir[1];
                if ((region[ny][nx] != '#') && distance[ny][nx] == Integer.MAX_VALUE) {
                    distance[ny][nx] = distance[pos.y()][pos.x()] + 1;
                    queue.add(new Pos(nx, ny));
                }
            }
        }
        if (!part2) {
            return initialRobots.stream()
                    .mapToInt(pos -> distance[pos.y()][pos.x()])
                    .sum();
        }

        //Part2: A*
        record Node(List<Pos> robots, int steps, int fScore) {}

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(Node::fScore));
        Map<List<Pos>, Integer> gScore = new HashMap<>();

        int startH = initialRobots.stream().mapToInt(pos -> distance[pos.y()][pos.x()]).max().orElse(0);
        openSet.add(new Node(initialRobots, 0, startH));
        gScore.put(initialRobots, 0);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.robots.stream().allMatch(pos -> region[pos.y()][pos.x()] == 'S')) {
                return current.steps;
            }

            if (current.steps > gScore.getOrDefault(current.robots, Integer.MAX_VALUE)) {
                continue;
            }

            for (int[] dir : dirs) {
                List<Pos> nextRobots = new ArrayList<>(current.robots.size());
                int maxDist = 0;

                for (Pos robot : current.robots) {
                    int nx = robot.x() + dir[0];
                    int ny = robot.y() + dir[1];
                    Pos nextPos = region[ny][nx] != '#' ? new Pos(nx, ny) : robot;
                    nextRobots.add(nextPos);
                    maxDist = Math.max(maxDist, distance[nextPos.y()][nextPos.x()]);
                }

                int nextSteps = current.steps() + 1;
                if (nextSteps < gScore.getOrDefault(nextRobots, Integer.MAX_VALUE)) {
                    gScore.put(nextRobots, nextSteps);
                    openSet.add(new Node(nextRobots, nextSteps, nextSteps + maxDist));
                }
            }
        }

        throw new IllegalStateException("No path found");
    }

    private record Pos (int x, int y) {}
}

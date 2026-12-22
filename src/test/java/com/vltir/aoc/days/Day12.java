package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day12 implements Day {

    private static final Pattern ROOM_NAME = Pattern.compile("^Room \"(\\w)\":$");

    enum Door {
        TOP(0, -1), RIGHT(1, 0), BOTTOM(0, 1), LEFT(-1, 0);

        final int dx, dy;

        Door(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        Door opposite() {
            return switch (this) {
                case TOP -> BOTTOM;
                case BOTTOM -> TOP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
            };
        }
    }

    record Point(int x, int y) {
    }

    private record Room(char name, char[][] recursive, char[][] mundane) {}

    @AocTest(
            example = """
                    Room "T":
                    
                    92tt9
                    2929t
                    TTt2T
                    ttt29
                    99t9t
                    
                    ##.##
                    ##..#
                    ..#..
                    #...#
                    ##.##
                    
                    
                    Room "t":
                    
                    t9tt9
                    9t2tt
                    t9t9t
                    tt22t
                    9tt29
                    
                    ##.##
                    ##..#
                    ..#..
                    #..##
                    ##.##
                    
                    
                    Room "9":
                    
                    92229
                    ttt9t
                    t2ttt
                    t9t29
                    9tt9t
                    
                    ##.##
                    ###.#
                    ..#..
                    #.###
                    ##.##
                    
                    
                    Room "2":
                    
                    92299
                    222t2
                    222t2
                    9t222
                    29229
                    
                    ##.##
                    #..##
                    ..#..
                    ##..#
                    ##.##
                    """,
            part1 = "19472200",
            input = "./inputs/day12.txt"
    )
    @Override
    public void run(Stream<String> input, boolean part2, Out out) {
        List<Room> rooms = Arrays.stream(input.collect(Collectors.joining("\n")).trim().split("\n\n\n"))
                .map(lines -> {
                    String[] groups = lines.split("\n\n");
                    Matcher m = ROOM_NAME.matcher(groups[0].trim());
                    if (!m.matches()) {
                        throw new IllegalArgumentException("Ungültiger Header: " + groups[0]);
                    }
                    return new Room(
                            m.group(1).charAt(0),
                            Arrays.stream(groups[1].split("\n")).map(String::toCharArray).toArray(char[][]::new),
                            Arrays.stream(groups[2].split("\n")).map(String::toCharArray).toArray(char[][]::new)
                    );
                })
                .toList();

        Map<Character, Map<Door, Map<Integer, Map<Door, Map<Integer, Long>>>>> levelDistances = new HashMap<>();

        // Layer 0 mundane
        for (Room room : rooms) {
            int mid = room.mundane().length / 2;
            var raw = computeMundaneDistances(room.mundane());
            Map<Door, Map<Integer, Map<Door, Map<Integer, Long>>>> indexed = new EnumMap<>(Door.class);

            for (var e1 : raw.entrySet()) {
                for (var e2 : e1.getValue().entrySet()) {
                    indexed.computeIfAbsent(e1.getKey(), k -> new HashMap<>())
                            .computeIfAbsent(mid, k -> new EnumMap<>(Door.class))
                            .computeIfAbsent(e2.getKey(), k -> new HashMap<>())
                            .put(mid, e2.getValue());
                }
            }
            levelDistances.put(room.name(), indexed);
        }

        // 9 Steps
        int totalLayers = 9;
        for (int step = 0; step < totalLayers; step++) {
            boolean isFinalLayer = (step == totalLayers - 1);
            Map<Character, Map<Door, Map<Integer, Map<Door, Map<Integer, Long>>>>> nextLevel = new HashMap<>();

            for (Room room : rooms) {
                if (isFinalLayer && room.name() != 'T') {
                    continue;
                }
                nextLevel.put(room.name(), collapseRecursiveRoom(room.recursive(), levelDistances, isFinalLayer));
            }
            levelDistances = nextLevel;
        }

        // shortest path from any left door to any right door in T
        long answer = levelDistances.get('T').get(Door.LEFT).values().stream()
                .flatMap(m -> m.getOrDefault(Door.RIGHT, Map.of()).values().stream())
                .min(Long::compareTo)
                .orElseThrow();

        out.result(answer);
    }

    private Map<Door, Map<Door, Long>> computeMundaneDistances(char[][] grid) {
        int size = grid.length;
        int mid = size / 2;

        Map<Door, Point> doorPoints = Map.of(
                Door.TOP, new Point(mid, 0),
                Door.RIGHT, new Point(size - 1, mid),
                Door.BOTTOM, new Point(mid, size - 1),
                Door.LEFT, new Point(0, mid)
        );

        Map<Door, Map<Door, Long>> result = new EnumMap<>(Door.class);

        for (Door startDoor : Door.values()) {
            Point start = doorPoints.get(startDoor);
            if (grid[start.y()][start.x()] == '#') {
                continue;
            }

            Queue<Point> queue = new ArrayDeque<>();
            Map<Point, Long> distances = new HashMap<>();
            queue.add(start);
            distances.put(start, 0L);

            while (!queue.isEmpty()) {
                Point current = queue.poll();
                long curDist = distances.get(current);

                for (Door door : Door.values()) {
                    int nx = current.x() + door.dx;
                    int ny = current.y() + door.dy;
                    Point next = new Point(nx, ny);

                    if (nx >= 0 && ny >= 0 && nx < size && ny < size
                            && grid[ny][nx] != '#'
                            && !distances.containsKey(next)) {
                        queue.add(next);
                        distances.put(next, curDist + 1);
                    }
                }
            }

            Map<Door, Long> targets = new EnumMap<>(Door.class);
            for (Map.Entry<Door, Point> entry : doorPoints.entrySet()) {
                if (distances.containsKey(entry.getValue())) {
                    targets.put(entry.getKey(), distances.get(entry.getValue()));
                }
            }
            result.put(startDoor, targets);
        }

        return result;
    }

    private Map<Door, Map<Integer, Map<Door, Map<Integer, Long>>>> collapseRecursiveRoom(
            char[][] layout,
            Map<Character, Map<Door, Map<Integer, Map<Door, Map<Integer, Long>>>>> subRoomDistances,
            boolean isFinalLayer) {

        int size = layout.length;
        int mid = size / 2;
        boolean restrictToCenterBetweenLayers = (size > 5 && !isFinalLayer);

        record State(int x, int y, Door entrySide, int entryIdx, long cost) implements Comparable<State> {
            @Override
            public int compareTo(State other) {
                return Long.compare(this.cost, other.cost);
            }
        }

        Map<Door, Map<Integer, Map<Door, Map<Integer, Long>>>> result = new EnumMap<>(Door.class);

        for (Door startSide : Door.values()) {
            if (isFinalLayer && startSide != Door.LEFT) {
                continue;
            }

            int cellStart = restrictToCenterBetweenLayers ? mid : 0;
            int cellEnd = restrictToCenterBetweenLayers ? mid : size - 1;

            for (int startCell = cellStart; startCell <= cellEnd; startCell++) {
                int sx = switch (startSide) {
                    case TOP, BOTTOM -> startCell;
                    case LEFT -> 0;
                    case RIGHT -> size - 1;
                };
                int sy = switch (startSide) {
                    case LEFT, RIGHT -> startCell;
                    case TOP -> 0;
                    case BOTTOM -> size - 1;
                };

                char startRoomType = layout[sy][sx];
                var startPorts = subRoomDistances
                        .getOrDefault(startRoomType, Map.of())
                        .getOrDefault(startSide, Map.of());

                for (int startIdx : startPorts.keySet()) {
                    PriorityQueue<State> pq = new PriorityQueue<>();
                    Map<String, Long> bestCosts = new HashMap<>();

                    State init = new State(sx, sy, startSide, startIdx, 0L);
                    pq.add(init);
                    bestCosts.put(sx + "," + sy + "," + startSide + "," + startIdx, 0L);

                    while (!pq.isEmpty()) {
                        State curr = pq.poll();
                        String currKey = curr.x() + "," + curr.y() + "," + curr.entrySide() + "," + curr.entryIdx();
                        if (curr.cost() > bestCosts.getOrDefault(currKey, Long.MAX_VALUE)) {
                            continue;
                        }
                        char roomType = layout[curr.y()][curr.x()];
                        var exitsBySide = subRoomDistances
                                .getOrDefault(roomType, Map.of())
                                .getOrDefault(curr.entrySide(), Map.of())
                                .getOrDefault(curr.entryIdx(), Map.of());
                        for (var sideEntry : exitsBySide.entrySet()) {
                            Door exitSide = sideEntry.getKey();
                            for (var idxEntry : sideEntry.getValue().entrySet()) {
                                int exitIdx = idxEntry.getKey();
                                long newCost = curr.cost() + idxEntry.getValue();
                                boolean isOutside = switch (exitSide) {
                                    case TOP -> curr.y() == 0;
                                    case BOTTOM -> curr.y() == size - 1;
                                    case LEFT -> curr.x() == 0;
                                    case RIGHT -> curr.x() == size - 1;
                                };
                                if (isOutside) {
                                    int outerExitIdx = (exitSide == Door.TOP || exitSide == Door.BOTTOM) ? curr.x() : curr.y();
                                    if (!restrictToCenterBetweenLayers || outerExitIdx == mid) {
                                        result.computeIfAbsent(startSide, k -> new HashMap<>())
                                                .computeIfAbsent(startCell, k -> new EnumMap<>(Door.class))
                                                .computeIfAbsent(exitSide, k -> new HashMap<>())
                                                .merge(outerExitIdx, newCost, Math::min);
                                    }
                                } else {
                                    int nx = curr.x() + exitSide.dx;
                                    int ny = curr.y() + exitSide.dy;
                                    Door nextEntrySide = exitSide.opposite();
                                    long stepCost = newCost + 1;
                                    String nextKey = nx + "," + ny + "," + nextEntrySide + "," + exitIdx;
                                    if (stepCost < bestCosts.getOrDefault(nextKey, Long.MAX_VALUE)) {
                                        bestCosts.put(nextKey, stepCost);
                                        pq.add(new State(nx, ny, nextEntrySide, exitIdx, stepCost));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return result;
    }
}
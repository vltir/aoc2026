package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Day9 implements Day {

    static final int N = 1; // 0001 (up)
    static final int E = 2; // 0010 (right)
    static final int S = 4; // 0100 (down)
    static final int W = 8; // 1000 (left)

    enum Dir {
        NORTH(-1,  0, N, S),
        EAST ( 0,  1, E, W),
        SOUTH( 1,  0, S, N),
        WEST ( 0, -1, W, E);

        final int dr, dc, mask, opposite;

        Dir(int dr, int dc, int mask, int opposite) {
            this.dr = dr;
            this.dc = dc;
            this.mask = mask;
            this.opposite = opposite;
        }

        static Dir fromMask(int mask) {
            for (Dir d : values()) {
                if (d.mask == mask) return d;
            }
            throw new IllegalArgumentException("Invalid mask: " + mask);
        }
    }

    enum Tile {
        VERT('|', N | S, 2),
        HORZ('-', E | W, 3),
        F   ('F', S | E, 5),
        SEVEN('7', S | W, 7),
        L   ('L', N | E, 11),
        J   ('J', N | W, 13);

        final char symbol;
        final int mask;
        final int baseTime;

        Tile(char symbol, int mask, int baseTime) {
            this.symbol = symbol;
            this.mask = mask;
            this.baseTime = baseTime;
        }

        static Tile fromChar(char c) {
            for (Tile t : values()) {
                if (t.symbol == c) return t;
            }
            return null;
        }
    }

    @AocTest(
            example = """
                    ..........
                    .|.F..|...
                    ..|....-..
                    ...L.F-..J
                    L...#...-.
                    .....-...|
                    ..7#L..|..
                    |.........
                    ..||..-.-.
                    ..........
                    """,
            part1 = "1853455",
            part2 = "2663193",
            input = "./inputs/day9.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        char[][] board = input.map(String::toCharArray).toArray(char[][]::new);

        deduceObvious(board);

        if (part2) {
            int totalTraceTiles = 0;
            for (char[] row : board) {
                for (char c : row) {
                    if (c != '#') totalTraceTiles++;
                }
            }
            solvePart2(board, totalTraceTiles);
        }

        out.result(calculateTime(board));
    }

    private List<Tile> getCandidates(char[][] board, int r, int c) {
        int rows = board.length;
        int cols = board[0].length;
        int requiredMask = 0;
        int forbiddenMask = 0;

        for (Dir dir : Dir.values()) {
            int rn = r + dir.dr;
            int cn = c + dir.dc;
            if (rn < 0 || rn >= rows || cn < 0 || cn >= cols || board[rn][cn] == '#') {
                forbiddenMask |= dir.mask;
                continue;
            }
            Tile neighbour = Tile.fromChar(board[rn][cn]);
            if (neighbour == null) continue;
            if ((neighbour.mask & dir.opposite) != 0) {
                requiredMask |= dir.mask;
            } else {
                forbiddenMask |= dir.mask;
            }
        }

        List<Tile> candidates = new ArrayList<>();
        for (Tile candidate : Tile.values()) {
            if ((candidate.mask & requiredMask) == requiredMask && (candidate.mask & forbiddenMask) == 0) {
                candidates.add(candidate);
            }
        }
        return candidates;
    }

    private boolean deduceObvious(char[][] board) {
        int rows = board.length;
        int cols = board[0].length;
        boolean changed;
        do {
            changed = false;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (board[r][c] != '.') continue;
                    List<Tile> candidates = getCandidates(board, r, c);
                    if (candidates.isEmpty()) return false;
                    if (candidates.size() == 1) {
                        board[r][c] = candidates.getFirst().symbol;
                        changed = true;
                    }
                }
            }
        } while (changed);
        return true;
    }

    private boolean solvePart2(char[][] board, int totalTraceTiles) {
        int rows = board.length;
        int cols = board[0].length;
        int r = -1;
        int c = -1;
        List<Tile> candidates = null;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (board[i][j] == '.') {
                    List<Tile> currentCandidates = getCandidates(board, i, j);
                    if (candidates == null || currentCandidates.size() < candidates.size()) {
                        candidates = currentCandidates;
                        r = i;
                        c = j;
                    }
                }
            }
        }
        if (candidates == null) return isSingleLoop(board, totalTraceTiles);

        for (Tile candidate : candidates) {
            char[][] copy = copyBoard(board);
            copy[r][c] = candidate.symbol;
            if (deduceObvious(copy) && !hasPrematureLoop(copy, totalTraceTiles) && solvePart2(copy, totalTraceTiles)) {
                System.arraycopy(copy, 0, board, 0, rows);
                return true;
            }
        }
        return false;
    }

    private boolean isSingleLoop(char[][] board, int totalTraceTiles) {
        int startR = -1, startC = -1;
        // find first tile on board
        outer:
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] != '.' && board[i][j] != '#') {
                    startR = i;
                    startC = j;
                    break outer;
                }
            }
        }

        int r = startR;
        int c = startC;
        int visitedCount = 0;

        // select start-dir: lowestOneBit
        Tile startTile = Tile.fromChar(board[r][c]);
        Dir moveDir = Dir.fromMask(Integer.lowestOneBit(startTile.mask));

        do {
            r +=  moveDir.dr;
            c +=  moveDir.dc;
            visitedCount++;
            Tile tile = Tile.fromChar(board[r][c]);
            int nextMask = tile.mask ^moveDir.opposite;
            moveDir = Dir.fromMask(nextMask);
        } while (r != startR || c != startC);

        return visitedCount == totalTraceTiles;
    }

    private boolean hasPrematureLoop(char[][] board, int totalTraceTiles) {
        int rows = board.length;
        int cols = board[0].length;
        boolean[][] visited = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                // only unvisited known tiles
                if (visited[i][j] || board[i][j] == '.' || board[i][j] == '#') continue;

                int componentSize = 0;
                boolean touchesDot = false;

                java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
                queue.add(new int[]{i, j});
                visited[i][j] = true;

                while (!queue.isEmpty()) {
                    int[] curr = queue.poll();
                    int r = curr[0];
                    int c = curr[1];
                    componentSize++;

                    Tile tile = Tile.fromChar(board[r][c]);

                    for (Dir dir : Dir.values()) {
                        if ((tile.mask & dir.mask) == 0) continue;

                        int nr = r + dir.dr;
                        int nc = c + dir.dc;

                        if (board[nr][nc] == '.') {
                            touchesDot = true;
                        } else {
                            if (!visited[nr][nc]) {
                                visited[nr][nc] = true;
                                queue.add(new int[]{nr, nc});
                            }
                        }
                    }
                }

                if (!touchesDot && componentSize < totalTraceTiles) {
                    return true;
                }
            }
        }
        return false;
    }




    private char[][] copyBoard(char[][] board) {
        char[][] copy = new char[board.length][];
        for (int i = 0; i < board.length; i++) {
            copy[i] = board[i].clone();
        }
        return copy;
    }

    private long calculateTime(char[][] board) {
        long totalTime = 0;
        for (int r = 0; r < board.length; r++) {
            for (int c = 0; c < board[0].length; c++) {
                Tile t = Tile.fromChar(board[r][c]);
                if (t != null) {
                    totalTime += t.baseTime * (1 + r + 1000L * c);
                }
            }
        }
        return totalTime;
    }
}

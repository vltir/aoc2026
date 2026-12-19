package com.vltir.aoc.days;

import com.vltir.aoc.util.AocTest;
import com.vltir.aoc.util.Day;
import com.vltir.aoc.util.Out;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Day7 implements Day {

    private static final Pattern AT = Pattern.compile("^([A-Z]+) is at (\\d+),(\\d+)$");
    private static final Pattern FROM = Pattern.compile("^([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)$");
    private static final Pattern BETWEEN = Pattern.compile("^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$");

    @AocTest(
            example = """
                    A is at 10606,13707
                    B is +17,-161 from A
                    C is -91,+60 from D
                    E is at 10379,13888
                    G is +0,-0 from H
                    SHOVEL is between F and C
                    F is at 9960,13817
                    D is between E and B
                    """,
            part1 = "10185,13797",
            input = "./inputs/day7.txt"
    )
    public void run(Stream<String> input, boolean part2, Out out) {
        List<String> lines = input.toList();
        Map<String, Integer> varIndex = new LinkedHashMap<>();
        for (String line : lines) {
            Matcher m = Pattern.compile("[A-Z]+").matcher(line);
            while (m.find()) {
                varIndex.putIfAbsent(m.group(), varIndex.size());
            }
        }

        int vars = varIndex.size();
        int eqs = lines.size();
        double[][] matX = new double[eqs][vars + 1];
        double[][] matY = new double[eqs][vars + 1];

        for (int r = 0; r < eqs; r++) {
            String line = lines.get(r);
            Matcher m;
            if ((m = AT.matcher(line)).matches()) {
                int a = varIndex.get(m.group(1));
                matX[r][a] = 1;
                matX[r][vars] = Double.parseDouble(m.group(2));
                matY[r][a] = 1;
                matY[r][vars] = Double.parseDouble(m.group(3));
            } else if ((m = FROM.matcher(line)).matches()) {
                int a = varIndex.get(m.group(1));
                int b = varIndex.get(m.group(4));
                matX[r][a] = 1;
                matX[r][b] = -1;
                matX[r][vars] = Double.parseDouble(m.group(2));
                matY[r][a] = 1;
                matY[r][b] = -1;
                matY[r][vars] = Double.parseDouble(m.group(3));
            } else if ((m = BETWEEN.matcher(line)).matches()) {
                int a = varIndex.get(m.group(1));
                int b = varIndex.get(m.group(2));
                int c = varIndex.get(m.group(3));
                matX[r][a] = 2;
                matX[r][b] = -1;
                matX[r][c] = -1;
                matY[r][a] = 2;
                matY[r][b] = -1;
                matY[r][c] = -1;
            } else {
                throw new IllegalArgumentException("Unknown Token: " + line);
            }
        }

        int targetCol = varIndex.get(part2 ? "X" : "SHOVEL");
        long x = Math.round(solveVar(matX, vars, targetCol));
        long y = Math.round(solveVar(matY, vars, targetCol));
        out.result(x + "," + y);
    }

    private double solveVar(double[][] m, int vars, int targetCol) {
        int rows = m.length;
        int pivotRow = 0;
        int[] pivotColForRow = new int[rows];
        Arrays.fill(pivotColForRow, -1);

        for (int col = 0; col < vars && pivotRow < rows; col++) {
            int maxRow = pivotRow;
            for (int r = pivotRow + 1; r < rows; r++) {
                if (Math.abs(m[r][col]) > Math.abs(m[maxRow][col])) {
                    maxRow = r;
                }
            }
            if (Math.abs(m[maxRow][col]) < 1e-9) continue;

            double[] tmp = m[pivotRow];
            m[pivotRow] = m[maxRow];
            m[maxRow] = tmp;

            double pivotVal = m[pivotRow][col];
            for (int c = col; c <= vars; c++) m[pivotRow][c] /= pivotVal;

            for (int r = 0; r < rows; r++) {
                if (r != pivotRow && Math.abs(m[r][col]) > 1e-9) {
                    double factor = m[r][col];
                    for (int c = col; c <= vars; c++) {
                        m[r][c] -= factor * m[pivotRow][c];
                    }
                }
            }
            pivotColForRow[pivotRow] = col;
            pivotRow++;
        }

        for (int r = 0; r < pivotRow; r++) {
            if (pivotColForRow[r] == targetCol) {
                return m[r][vars];
            }
        }
        throw new IllegalStateException("Variable nicht eindeutig bestimmbar");
    }
}

package src.advent2026.day09;

import src.PuzzleSolver;

import java.util.List;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "...#..\n" +
                "......\n" +
                "F...F.\n" +
                "L..7..\n" +
                "......\n" +
                "...#.."/*
                , 
                "F-7\n" +
                "|#|\n" +
                "L-J"
                ,
                "..........\n" +
                ".|.F..|...\n" +
                "..|....-..\n" +
                "...L.F-..J\n" +
                "L...#...-.\n" +
                ".....-...|\n" +
                "..7#L..|..\n" +
                "|.........\n" +
                "..||..-.-.\n" +
                ".........." */
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(290521L/*, 50104L, 1853455L*/);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of();
    }

    private static int getBasePrintTime(char trace) {
        switch (trace) {
            case '.':
            case '#':
                return 0;
            case '|':
                return 2;
            case '-':
                return 3;
            case 'F':
                return 5;
            case '7':
                return 7;
            case 'L':
                return 11;
            case 'J':
                return 13;
            default:
                throw new IllegalArgumentException("Invalid trace: " + trace);
        }
    }

    private static int calculatePositionFactor(int topDistance, int leftDistance) {
        return 1 + topDistance + leftDistance * 1_000;
    }

    private static int calculatePrintTime(int topDistance, int leftDistance, char trace) {
        return getBasePrintTime(trace) * calculatePositionFactor(topDistance, leftDistance);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var mainboard = lines.map(String::toCharArray).toArray(char[][]::new);

        long printTime = -1;
        long newPrintTime = 0;
        while (printTime != newPrintTime) {
            printTime = newPrintTime;
            newPrintTime = 0;
            for (int row = 0; row < mainboard.length; row++) {
                var mainboardRow = mainboard[row];
                for (int column = 0; column < mainboard.length; column++) {
                    var trace = mainboardRow[column];
                    if (trace == '.') {
                        deduceTrace(mainboard, mainboardRow, row, column);
                        System.out.printf("");
                    }
                    newPrintTime += calculatePrintTime(row, column, trace);
                }
            }
        }
        return printTime;
    }

    private static void deduceTrace(char[][] mainboard, char[] mainboardRow, int row, int column) {
        boolean left = false, right = false, up = false;
        byte connections = 0;
        if (canConnectLeft(mainboardRow, column)) {
            left = true;
            ++connections;
        }
        if (canConnectRight(mainboardRow, column)) {
            right = true;
            ++connections;
        }
        if (canConnectUp(mainboard,  row, column)) {
            if (connections >= 2) {
                return;
            }
            up = true;
            ++connections;
        }
        if (canConnectDown(mainboard, row, column)) {
            ++connections;
        }
        if (connections != 2) {
            return;
        }

        if (left) {
            if (right) {
                mainboardRow[column] = '-';
            } else if (up) {
                mainboardRow[column] = 'J';
            } else {
                mainboardRow[column] = '7';
            }
        } else if (right) {
            if (up) {
                mainboardRow[column] = 'L';
            } else {
                mainboardRow[column] = 'F';
            }
        } else {
            mainboardRow[column] = '|';
        }
    }

    private static boolean canConnectLeft(char[] mainboardRow, int fromColumn) {
        if (fromColumn <= 0) {
            return false;
        }
        var leftTrace = mainboardRow[fromColumn - 1];
        return leftTrace == '.' || leftTrace == 'F' || leftTrace == 'L' || leftTrace == '-';
    }

    private static boolean canConnectRight(char[] mainboardRow, int fromColumn) {
        var toColumn = fromColumn + 1;
        if (toColumn >= mainboardRow.length) {
            return false;
        }
        var rightTrace = mainboardRow[toColumn];
        return rightTrace == '.' || rightTrace == 'J' || rightTrace == '7' || rightTrace == '-';
    }

    private static boolean canConnectUp(char[][] mainboard, int fromRow, int column) {
        if (fromRow <= 0) {
            return false;
        }
        var upTrace = mainboard[fromRow - 1][column];
        return upTrace == '.' || upTrace == 'F' || upTrace == '7' || upTrace == '|';
    }

    private static boolean canConnectDown(char[][] mainboard, int fromRow, int column) {
        var toRow = fromRow + 1;
        if (toRow >= mainboard.length) {
            return false;
        }
        var downTrace = mainboard[toRow][column];
        return downTrace == '.' || downTrace == 'L' || downTrace == 'J' || downTrace == '|';
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

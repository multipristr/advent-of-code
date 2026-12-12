package src.advent2026.day10;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "###################\n" +
                "#@#...#@....#@....#\n" +
                "#.#.#.#.###.#.#####\n" +
                "#...#.#.#.#.#.#...#\n" +
                "#.#####.#.#.#.#.#.#\n" +
                "#....S#...#S#...#S#\n" +
                "###################"
                ,
                "#########################\n" +
                "#@..#.#@....#@..#.#@....#\n" +
                "#.###.#.#####.#.#.#####.#\n" +
                "#.....#.#...#.#.#.#.#...#\n" +
                "#####.#.#.###.###.#.#.###\n" +
                "#....S#....S#....S#....S#\n" +
                "#########################"
                ,
                "#########################\n" +
                "#@..#...#@....#.#@......#\n" +
                "#.#.#.#.#.#####.#.#.#####\n" +
                "#.#...#.#.#.....#.#.....#\n" +
                "#.#######.#.###.#.#####.#\n" +
                "#...#...#.#...#.#.#...#.#\n" +
                "#.#.#.###.###.#.#.###.#.#\n" +
                "#.#....S#.....#S#...#..S#\n" +
                "#########################"
                ,
                "###################\n" +
                "#@#...#@....#@....#\n" +
                "#.#.#.#.###.#.#####\n" +
                "#...#.#.#.#.#.#...#\n" +
                "#.#####.#.#.#.#.#.#\n" +
                "#....S#...#S#...#S#\n" +
                "###################\n" +
                "\n" +
                "#########################\n" +
                "#@..#.#@....#@..#.#@....#\n" +
                "#.###.#.#####.#.#.#####.#\n" +
                "#.....#.#...#.#.#.#.#...#\n" +
                "#####.#.#.###.###.#.#.###\n" +
                "#....S#....S#....S#....S#\n" +
                "#########################\n" +
                "\n" +
                "#########################\n" +
                "#@..#...#@....#.#@......#\n" +
                "#.#.#.#.#.#####.#.#.#####\n" +
                "#.#...#.#.#.....#.#.....#\n" +
                "#.#######.#.###.#.#####.#\n" +
                "#...#...#.#...#.#.#...#.#\n" +
                "#.#.#.###.###.#.#.###.#.#\n" +
                "#.#....S#.....#S#...#..S#\n" +
                "#########################"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(28L, 36L, 48L, 48384L);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(21L, 16L, 34L, 11_424L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        return solve(lines, this::calculateFewestRegionInstructions);
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        return solve(lines, this::calculateFewestRegionBroadcastInstructions);
    }

    private long solve(Stream<String> lines, InstructionCalculator instructionCalculator) {
        return Arrays.stream(lines.collect(Collectors.joining("\n")).split("\\R{2}"))
                .mapToLong(regionString -> {
                    var regionLines = regionString.split("\\R");
                    var region = new char[regionLines.length][];
                    List<Map.Entry<Integer, Integer>> robotPositions = new ArrayList<>();
                    List<Map.Entry<Integer, Integer>> shelterPositions = new ArrayList<>();
                    for (int row = 0; row < regionLines.length; row++) {
                        var regionRow = regionLines[row].toCharArray();
                        region[row] = regionRow;
                        for (int column = 0; column < regionRow.length; column++) {
                            var letter = regionRow[column];
                            if (letter == '@') {
                                robotPositions.add(Map.entry(row, column));
                            } else if (letter == 'S') {
                                shelterPositions.add(Map.entry(row, column));
                            }
                        }
                    }
                    return instructionCalculator.calculateFewestInstruction(region, robotPositions, shelterPositions);
                })
                .reduce(1L, (a, b) -> a * b);
    }

    private long calculateFewestRegionBroadcastInstructions(char[][] region, Collection<Map.Entry<Integer, Integer>> robotPositions, Collection<Map.Entry<Integer, Integer>> shelterPositions) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    private long calculateFewestRegionInstructions(char[][] region, Collection<Map.Entry<Integer, Integer>> robotPositions, Collection<Map.Entry<Integer, Integer>> shelterPositions) {
        var shelters = shelterPositions.iterator();
        long instructions = 0;
        for (var robotPosition : robotPositions) {
            var shelterPosition = shelters.next();
            instructions += calculateFewestRobotInstructions(region,
                    robotPosition.getKey(), robotPosition.getValue(),
                    shelterPosition.getKey(), shelterPosition.getValue());
        }
        return instructions;
    }

    private int calculateFewestRobotInstructions(char[][] region, int robotRow, int robotColumn, int shelterRow, int shelterColumn) {
        Queue<Instruction> open = new PriorityQueue<>();
        open.add(new Instruction(shelterRow, shelterColumn, 0, robotRow, robotColumn));
        var closed = new boolean[region.length][region[0].length];
        closed[robotRow][robotColumn] = true;
        while (!open.isEmpty()) {
            var instruction = open.poll();
            if (instruction.row == shelterRow && instruction.column == shelterColumn) {
                return instruction.instructions;
            }

            var regionRow = region[instruction.row];
            var left = instruction.column - 1;
            if (canMoveToRow(regionRow, left) && !closed[instruction.row][left]) {
                open.add(new Instruction(shelterRow, shelterColumn, instruction.instructions + 1, instruction.row, left));
                closed[instruction.row][left] = true;
            }
            var up = instruction.row + 1;
            if (canMoveTo(region, up, instruction.column) && !closed[up][instruction.column]) {
                open.add(new Instruction(shelterRow, shelterColumn, instruction.instructions + 1, up, instruction.column));
                closed[up][instruction.column] = true;
            }
            var down = instruction.row - 1;
            if (canMoveTo(region, down, instruction.column) && !closed[down][instruction.column]) {
                open.add(new Instruction(shelterRow, shelterColumn, instruction.instructions + 1, down, instruction.column));
                closed[down][instruction.column] = true;
            }
            var right = instruction.column + 1;
            if (canMoveToRow(regionRow, right) && !closed[instruction.row][right]) {
                open.add(new Instruction(shelterRow, shelterColumn, instruction.instructions + 1, instruction.row, right));
                closed[instruction.row][right] = true;
            }
        }
        throw new IllegalStateException("No path from [" + robotRow + ", " + robotColumn + "] to [" + shelterRow + ", " + shelterColumn + "] in " + Arrays.deepToString(region));
    }

    private static boolean canMoveTo(char[][] region, int row, int column) {
        return row >= 0 && row < region.length && canMoveToRow(region[row], column);
    }

    private static boolean canMoveToRow(char[] regionRow, int column) {
        return column >= 0 && column < regionRow.length && regionRow[column] != '#';
    }

    private static final class Instruction implements Comparable<Instruction> {
        private final int row;
        private final int column;
        private final int instructions;
        private final int remainingDistance;

        private Instruction(int shelterRow, int shelterColumn, int instructions, int row, int column) {
            this.row = row;
            this.column = column;
            this.instructions = instructions;
            remainingDistance = Math.abs(row - shelterRow) + Math.abs(column - shelterColumn);
        }

        @Override
        public int compareTo(Instruction that) {
            return (instructions + remainingDistance) - (that.instructions + that.remainingDistance);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Instruction that = (Instruction) o;
            return row == that.row && column == that.column && instructions == that.instructions;
        }

        @Override
        public int hashCode() {
            return Objects.hash(row, column, instructions);
        }
    }

    @FunctionalInterface
    private interface InstructionCalculator {
        long calculateFewestInstruction(char[][] region, Collection<Map.Entry<Integer, Integer>> robotPositions, Collection<Map.Entry<Integer, Integer>> shelterPositions);
    }
}

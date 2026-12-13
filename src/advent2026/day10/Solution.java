package src.advent2026.day10;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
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

    @FunctionalInterface
    private interface InstructionCalculator {
        long calculateFewestInstruction(char[][] region, int[][] shelterDistances,
                                        Collection<Map.Entry<Integer, Integer>> robotPositions,
                                        Collection<Map.Entry<Integer, Integer>> shelterPositions);
    }

    private long solve(Stream<String> lines, InstructionCalculator instructionCalculator) {
        return Arrays.stream(lines.collect(Collectors.joining("\n")).split("\\R{2}"))
                .parallel()
                .mapToLong(regionString -> {
                    var regionLines = regionString.split("\\R");
                    var region = new char[regionLines.length][];
                    List<Map.Entry<Integer, Integer>> robotPositions = new ArrayList<>();
                    Set<Map.Entry<Integer, Integer>> shelterPositions = new LinkedHashSet<>();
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
                    var shelterDistances = calculateShelterDistances(region, shelterPositions);
                    return instructionCalculator.calculateFewestInstruction(region, shelterDistances, robotPositions, shelterPositions);
                })
                .reduce(1L, (a, b) -> a * b);
    }

    private int[][] calculateShelterDistances(char[][] region, Collection<Map.Entry<Integer, Integer>> shelterPositions) {
        var open = shelterPositions;
        var shelterDistances = new int[region.length][region[0].length];
        for (int distance = 0; !open.isEmpty(); distance++) {
            List<Map.Entry<Integer, Integer>> nextOpen = new ArrayList<>();
            for (var position : open) {
                var regionRow = region[position.getKey()];
                var rowShelterDistances = shelterDistances[position.getKey()];
                var left = position.getValue() - 1;
                if (canMoveToRow(regionRow, left) && (distance == 0 || rowShelterDistances[left] == 0)) {
                    nextOpen.add(Map.entry(position.getKey(), left));
                    rowShelterDistances[left] = distance;
                }
                var up = position.getKey() + 1;
                if (canMoveTo(region, up, position.getValue()) && (distance == 0 || shelterDistances[up][position.getValue()] == 0)) {
                    nextOpen.add(Map.entry(up, position.getValue()));
                    shelterDistances[up][position.getValue()] = distance;
                }
                var down = position.getKey() - 1;
                if (canMoveTo(region, down, position.getValue()) && (distance == 0 || shelterDistances[down][position.getValue()] == 0)) {
                    nextOpen.add(Map.entry(down, position.getValue()));
                    shelterDistances[down][position.getValue()] = distance;
                }
                var right = position.getValue() + 1;
                if (canMoveToRow(regionRow, right) && (distance == 0 || rowShelterDistances[right] == 0)) {
                    nextOpen.add(Map.entry(position.getKey(), right));
                    rowShelterDistances[right] = distance;
                }
            }
            open = nextOpen;
        }
        return shelterDistances;
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        return solve(lines, this::calculateFewestRegionInstructions);
    }

    private static boolean canMoveTo(char[][] region, int row, int column) {
        return row >= 0 && row < region.length && canMoveToRow(region[row], column);
    }

    private static boolean canMoveToRow(char[] regionRow, int column) {
        return column >= 0 && column < regionRow.length && regionRow[column] != '#';
    }

    private long calculateFewestRegionInstructions(char[][] region, int[][] shelterDistances,
                                                   Collection<Map.Entry<Integer, Integer>> robotPositions,
                                                   Collection<Map.Entry<Integer, Integer>> shelterPositions) {
        var shelters = shelterPositions.iterator();
        long instructions = 0;
        for (var robotPosition : robotPositions) {
            var shelterPosition = shelters.next();
            instructions += calculateFewestRobotInstructions(region, shelterDistances,
                    robotPosition.getKey(), robotPosition.getValue(),
                    shelterPosition.getKey(), shelterPosition.getValue());
        }
        return instructions;
    }

    private int calculateFewestRobotInstructions(char[][] region, int[][] shelterDistances,
                                                 int robotRow, int robotColumn, int shelterRow, int shelterColumn) {
        Queue<Instruction> open = new PriorityQueue<>();
        open.add(new Instruction(shelterDistances, 0, robotRow, robotColumn));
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
                open.add(new Instruction(shelterDistances, instruction.instructions + 1, instruction.row, left));
                closed[instruction.row][left] = true;
            }
            var up = instruction.row + 1;
            if (canMoveTo(region, up, instruction.column) && !closed[up][instruction.column]) {
                open.add(new Instruction(shelterDistances, instruction.instructions + 1, up, instruction.column));
                closed[up][instruction.column] = true;
            }
            var down = instruction.row - 1;
            if (canMoveTo(region, down, instruction.column) && !closed[down][instruction.column]) {
                open.add(new Instruction(shelterDistances, instruction.instructions + 1, down, instruction.column));
                closed[down][instruction.column] = true;
            }
            var right = instruction.column + 1;
            if (canMoveToRow(regionRow, right) && !closed[instruction.row][right]) {
                open.add(new Instruction(shelterDistances, instruction.instructions + 1, instruction.row, right));
                closed[instruction.row][right] = true;
            }
        }
        throw new IllegalStateException("No path from [" + robotRow + ", " + robotColumn + "] to [" + shelterRow + ", " + shelterColumn + "] in " + Arrays.deepToString(region));
    }

    private static final class Instruction extends Step {
        private final int row;
        private final int column;

        private Instruction(int[][] shelterDistances, int instructions, int row, int column) {
            super(instructions, shelterDistances[row][column]);
            this.row = row;
            this.column = column;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            Instruction that = (Instruction) o;
            return row == that.row && column == that.column;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), row, column);
        }
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        return solve(lines, this::calculateFewestRegionBroadcastInstructions);
    }

    private long calculateFewestRegionBroadcastInstructions(char[][] region, int[][] shelterDistances,
                                                            Collection<Map.Entry<Integer, Integer>> robotPositions,
                                                            Collection<Map.Entry<Integer, Integer>> shelterPositions) {
        Queue<Robots> open = new PriorityQueue<>();
        open.add(new Robots(shelterDistances, robotPositions, 0));
        Map<Collection<Map.Entry<Integer, Integer>>, Integer> closed = new HashMap<>();
        closed.put(robotPositions, 0);
        while (!open.isEmpty()) {
            var robots = open.poll();
            if (shelterPositions.containsAll(robots.positions)) {
                return robots.instructions;
            }
            var instructions = robots.instructions + 1;

            Collection<Map.Entry<Integer, Integer>> left = new ArrayList<>(robots.positions.size());
            if (moveAllRobots(region, robots.positions, left, 0, -1)) {
                var previousInstructions = closed.get(left);
                if (previousInstructions == null || previousInstructions > instructions) {
                    open.add(new Robots(shelterDistances, left, instructions));
                    closed.put(left, instructions);
                }
            }
            Collection<Map.Entry<Integer, Integer>> up = new ArrayList<>(robots.positions.size());
            if (moveAllRobots(region, robots.positions, up, -1, 0)) {
                var previousInstructions = closed.get(up);
                if (previousInstructions == null || previousInstructions > instructions) {
                    open.add(new Robots(shelterDistances, up, instructions));
                    closed.put(up, instructions);
                }
            }
            Collection<Map.Entry<Integer, Integer>> down = new ArrayList<>(robots.positions.size());
            if (moveAllRobots(region, robots.positions, down, 1, 0)) {
                var previousInstructions = closed.get(down);
                if (previousInstructions == null || previousInstructions > instructions) {
                    open.add(new Robots(shelterDistances, down, instructions));
                    closed.put(down, instructions);
                }
            }
            Collection<Map.Entry<Integer, Integer>> right = new ArrayList<>(robots.positions.size());
            if (moveAllRobots(region, robots.positions, right, 0, 1)) {
                var previousInstructions = closed.get(right);
                if (previousInstructions == null || previousInstructions > instructions) {
                    open.add(new Robots(shelterDistances, right, instructions));
                    closed.put(right, instructions);
                }
            }
        }
        throw new IllegalStateException("No broadcast path from " + robotPositions + " to " + shelterPositions + " in " + Arrays.deepToString(region));
    }

    private boolean moveAllRobots(char[][] region,
            Collection<Map.Entry<Integer, Integer>> fromPositions,
            Collection<Map.Entry<Integer, Integer>> toPositions,
            int rowDirection, int columnDirection) {
        boolean anyMoved = false;
        for (var fromPosition : fromPositions) {
            var toRow = fromPosition.getKey() + rowDirection;
            var toColumn = fromPosition.getValue() + columnDirection;
            if (canMoveTo(region, toRow, toColumn)) {
                toPositions.add(Map.entry(toRow, toColumn));
                anyMoved = true;
            } else {
                toPositions.add(fromPosition);
            }
        }
        return anyMoved;
    }

    private static final class Robots extends Step {
        private final Collection<Map.Entry<Integer, Integer>> positions;

        private Robots(int[][] shelterDistances, Collection<Map.Entry<Integer, Integer>> robotPositions, int instructions) {
            super(instructions,
                    robotPositions.stream().mapToInt(position -> shelterDistances[position.getKey()][position.getValue()]).max().orElseThrow()
            );
            this.positions = robotPositions;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            Robots robots = (Robots) o;
            return Objects.equals(positions, robots.positions);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), positions);
        }
    }

    private static abstract class Step implements Comparable<Step> {
        final int instructions;
        final int remainingDistance;

        private Step(int instructions, int remainingDistance) {
            this.instructions = instructions;
            this.remainingDistance = remainingDistance;
        }

        @Override
        public int compareTo(Step that) {
            return (instructions + remainingDistance) - (that.instructions + that.remainingDistance);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Step step = (Step) o;
            return instructions == step.instructions;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(instructions);
        }
    }
}

package src.advent2026.day12;

import src.PuzzleSolver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "Room \"T\":\n" +
                "\n" +
                "92tt9\n" +
                "2929t\n" +
                "TTt2T\n" +
                "ttt29\n" +
                "99t9t\n" +
                "\n" +
                "##.##\n" +
                "##..#\n" +
                "..#..\n" +
                "#...#\n" +
                "##.##\n" +
                "\n" +
                "\n" +
                "Room \"t\":\n" +
                "\n" +
                "t9tt9\n" +
                "9t2tt\n" +
                "t9t9t\n" +
                "tt22t\n" +
                "9tt29\n" +
                "\n" +
                "##.##\n" +
                "##..#\n" +
                "..#..\n" +
                "#..##\n" +
                "##.##\n" +
                "\n" +
                "\n" +
                "Room \"9\":\n" +
                "\n" +
                "92229\n" +
                "ttt9t\n" +
                "t2ttt\n" +
                "t9t29\n" +
                "9tt9t\n" +
                "\n" +
                "##.##\n" +
                "###.#\n" +
                "..#..\n" +
                "#.###\n" +
                "##.##\n" +
                "\n" +
                "\n" +
                "Room \"2\":\n" +
                "\n" +
                "92299\n" +
                "222t2\n" +
                "222t2\n" +
                "9t222\n" +
                "29229\n" +
                "\n" +
                "##.##\n" +
                "#..##\n" +
                "..#..\n" +
                "##..#\n" +
                "##.##"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(19472200L);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of();
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var workshopSchematic = lines.collect(Collectors.joining("\n")).split("\\R{2}");
        Map<Character, Room> rooms = new HashMap<>(workshopSchematic.length / 3);
        for (int group = 0; group < workshopSchematic.length; group += 3) {
            var nameLine = workshopSchematic[group];
            var roomName = nameLine.charAt(nameLine.indexOf('"') + 1);
            var room = rooms.computeIfAbsent(roomName, Room::new);

            var recursiveModeLines = workshopSchematic[group + 1].split("\\R");
            room.recursiveMode = Arrays.stream(recursiveModeLines)
                    .map(line -> line.chars().mapToObj(c -> rooms.computeIfAbsent((char) c, Room::new)).toArray(Room[]::new))
                    .toArray(Room[][]::new);

            var mundaneModeLines = workshopSchematic[group + 2].split("\\R");
            room.mundaneMode = Arrays.stream(mundaneModeLines).map(String::toCharArray).toArray(char[][]::new);
        }

        var paths = expandRoom(rooms.get('T'), 9);
        throw new UnsupportedOperationException("Not yet implemented");
    }

    private static Map<Map.Entry<Integer, Integer>, List<Path>> expandRoom(Room room, int remainingRecursiveExpansions) {
        var memorisedExpansionPaths = room.expansionPaths.get(remainingRecursiveExpansions);
        if (memorisedExpansionPaths != null) {
            return memorisedExpansionPaths;
        } else if (remainingRecursiveExpansions <= 0) {
            var mundanePaths = computeMundanePaths(room.mundaneMode);
            room.expansionPaths.put(remainingRecursiveExpansions, mundanePaths);
            return mundanePaths;
        }

        var recursiveExpansions = remainingRecursiveExpansions - 1;
        Map<Map.Entry<Integer, Integer>, List<Path>> paths = new HashMap<>();
        for (int row = 0; row < room.recursiveMode.length; row++) {
            var rowRecursiveMode = room.recursiveMode[row];
            for (int column = 0; column < rowRecursiveMode.length; column++) {
                var toRoom = rowRecursiveMode[column];
                var path = toRoom.expansionPaths.getOrDefault(recursiveExpansions, expandRoom(toRoom, recursiveExpansions));
                // TODO FIXME merge paths
            }
        }

        room.expansionPaths.put(remainingRecursiveExpansions, paths);
        return paths;
    }

    private static Map<Map.Entry<Integer, Integer>, List<Path>> computeMundanePaths(char[][] mundaneMode) {
        Map<Map.Entry<Integer, Integer>, List<Path>> paths = new HashMap<>();

        for (int i = 0; i < mundaneMode.length; i++) {
            if (mundaneMode[0][i] == '.') {
                paths.put(Map.entry(0, i), computeMundanePath(mundaneMode, 0, i));
            }
            if (mundaneMode[i][0] == '.') {
                paths.put(Map.entry(i, 0), computeMundanePath(mundaneMode, i, 0));
            }
            if (mundaneMode[mundaneMode.length - 1][i] == '.') {
                paths.put(Map.entry(mundaneMode.length - 1, i), computeMundanePath(mundaneMode, mundaneMode.length - 1, i));
            }
        }

        return paths;
    }

    private static List<Path> computeMundanePath(char[][] mundaneMode, int fromRow, int fromColumn) {
        List<Path> paths = new ArrayList<>(3);
        var open = new ArrayDeque<>(List.of(new Path(fromRow, fromColumn, 0)));
        var closed = new boolean[mundaneMode.length][mundaneMode[0].length];
        closed[fromRow][fromColumn] = true;

        while (!open.isEmpty()) {
            var path = open.poll();
            if ((path.toRow != fromRow || path.toColumn != fromColumn) &&
                    (path.toRow == 0 || path.toRow == mundaneMode.length - 1 || path.toColumn == mundaneMode.length - 1)) {
                paths.add(path);
            }

            var up = path.toRow - 1;
            if (canStepTo(mundaneMode, closed, up, path.toColumn)) {
                open.add(new Path(up, path.toColumn, path.steps + 1));
                closed[up][path.toColumn] = true;
            }
            var down = path.toRow + 1;
            if (canStepTo(mundaneMode, closed, down, path.toColumn)) {
                open.add(new Path(down, path.toColumn, path.steps + 1));
                closed[down][path.toColumn] = true;
            }
            var right = path.toColumn + 1;
            if (canStepTo(mundaneMode, closed, path.toRow, right)) {
                open.add(new Path(path.toRow, right, path.steps + 1));
                closed[path.toRow][right] = true;
            }
        }

        return paths;
    }

    private static boolean canStepTo(char[][] mundaneMode, boolean[][] closed, int toRow, int toColumn) {
        return toRow >= 0 && toRow < mundaneMode.length && toColumn >= 0 && toColumn < mundaneMode[toRow].length
                && mundaneMode[toRow][toColumn] == '.' && !closed[toRow][toColumn];
    }

    private static final class Room {
        private final Map<Integer, Map<Map.Entry<Integer, Integer>, List<Path>>> expansionPaths = new HashMap<>();
        private final char name;
        private Room[][] recursiveMode;
        private char[][] mundaneMode;

        private Room(char name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return String.valueOf(name);
        }
    }

    private static final class Path {
        private final int toRow;
        private final int toColumn;
        private final int steps;

        private Path(int toRow, int toColumn, int steps) {
            this.toRow = toRow;
            this.toColumn = toColumn;
            this.steps = steps;
        }

        @Override
        public String toString() {
            return " → [" + toRow + ", " + toColumn + "] = " + steps;
        }
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

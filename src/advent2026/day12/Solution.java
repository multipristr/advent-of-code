package src.advent2026.day12;

import src.PuzzleSolver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.StringJoiner;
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

        long fewestSteps = Long.MAX_VALUE;
        var tRoomRecursiveMode = rooms.get('T').recursiveMode;
        for (int row = 0; row < tRoomRecursiveMode.length; row++) {
            var paths = computeRecursivePath(tRoomRecursiveMode, 9, row, 0);
            for (var path : paths) {
                // TODO FIXME filter last column
                if (path.steps < fewestSteps) {
                    fewestSteps = path.steps;
                }
            }
        }
        return fewestSteps;
    }

    private static Paths expandRoom(Room room, int remainingRecursiveExpansions) {
        var memorisedExpansionPaths = room.getExpansionPaths(remainingRecursiveExpansions);
        if (memorisedExpansionPaths != null) {
            return memorisedExpansionPaths;
        } else {
            var paths = remainingRecursiveExpansions <= 0
                    ? computeMundanePaths(room.mundaneMode)
                    : computeRecursivePaths(room.recursiveMode, remainingRecursiveExpansions - 1);
            room.addExpansionPaths(remainingRecursiveExpansions, paths);
            return paths;
        }
    }

    private static Paths computeRecursivePaths(Room[][] recursiveMode, int recursiveExpansion) {
        Paths paths = new Paths();

        var firstRowRecursiveMode = recursiveMode[0];
        for (int column = 0; column < firstRowRecursiveMode.length; column++) {
            if (expandRoom(firstRowRecursiveMode[column], recursiveExpansion).) {
                paths.put(Map.entry(0, column), computeRecursivePath(recursiveMode, recursiveExpansion, 0, column));
            }
        }
        var lastRow = recursiveMode.length - 1;
        for (int row = 1; row < lastRow; row++) {
            if (expandRoom(recursiveMode[row][0], recursiveExpansion).) {
                paths.put(Map.entry(row, 0), computeRecursivePath(recursiveMode, recursiveExpansion, row, 0));
            }
        }
        var lastRowRecursiveMode = recursiveMode[lastRow];
        for (int column = 0; column < lastRowRecursiveMode.length; column++) {
            if (expandRoom(lastRowRecursiveMode[column], recursiveExpansion).) {
                paths.put(Map.entry(lastRow, column), computeRecursivePath(recursiveMode, recursiveExpansion, lastRow, column));
            }
        }

        return paths;
    }

    private static List<Path> computeRecursivePath(Room[][] recursiveMode, int recursiveExpansion, int fromRow, int fromColumn) {
        List<Path> paths = new ArrayList<>();
        Queue<RecursivePath> open = new ArrayDeque<>();
        open.add(new RecursivePath(fromRow, fromColumn, 0));
        var closed = new boolean[recursiveMode.length][recursiveMode[0].length];
        closed[fromRow][fromColumn] = true;

        while (!open.isEmpty()) {
            var path = open.poll();
            if ((path.toRow != fromRow || path.toColumn != fromColumn) &&
                    (path.toRow == 0 || path.toRow == recursiveMode.length - 1 || path.toColumn == recursiveMode.length - 1)) {
                paths.add(path);
            }

            var up = path.toRow - 1;
            if (canStepTo(recursiveMode, recursiveExpansion, closed, up, path.toColumn)) {
                open.add(new Path(up, path.toColumn, path.steps + 1));
                closed[up][path.toColumn] = true;
            }
            var down = path.toRow + 1;
            if (canStepTo(recursiveMode, recursiveExpansion, closed, down, path.toColumn)) {
                open.add(new Path(down, path.toColumn, path.steps + 1));
                closed[down][path.toColumn] = true;
            }
            var right = path.toColumn + 1;
            if (canStepTo(recursiveMode, recursiveExpansion, closed, path.toRow, right)) {
                open.add(new Path(path.toRow, right, path.steps + 1));
                closed[path.toRow][right] = true;
            }
        }

        return paths;
    }

    private static boolean canStepTo(Room[][] recursiveMode, int recursiveExpansion, boolean[][] closed, int toRow, int toColumn) {
        if (toRow < 0 || toRow >= recursiveMode.length || toColumn < 0) {
            return false;
        }
        var rowRecursiveMode = recursiveMode[toRow];
        return toColumn < rowRecursiveMode.length && recursiveMode[toColumn] == '.' && !closed[toRow][toColumn];
    }

    private static Paths computeMundanePaths(char[][] mundaneMode) {
        Paths paths = new Paths();

        var firstRowMundaneMode = mundaneMode[0];
        for (int column = 0; column < firstRowMundaneMode.length; column++) {
            if (firstRowMundaneMode[column] == '.') {
                paths.addFromTopPaths(column, computeMundanePath(mundaneMode, 0, column));
            }
        }
        var lastRow = mundaneMode.length - 1;
        for (int row = 1; row < lastRow; row++) {
            if (mundaneMode[row][0] == '.') {
                paths.addFromLeftPaths(row, computeMundanePath(mundaneMode, row, 0));
            }
        }
        var lastRowMundaneMode = mundaneMode[lastRow];
        for (int column = 0; column < lastRowMundaneMode.length; column++) {
            if (lastRowMundaneMode[column] == '.') {
                paths.addFromBottomPaths(column, computeMundanePath(mundaneMode, lastRow, column));
            }
        }

        return paths;
    }

    private static List<Path> computeMundanePath(char[][] mundaneMode, int fromRow, int fromColumn) {
        List<Path> paths = null;
        Queue<MundanePath> open = new ArrayDeque<>();
        open.add(new MundanePath(fromRow, fromColumn, 0));
        var closed = new boolean[mundaneMode.length][mundaneMode[0].length];
        closed[fromRow][fromColumn] = true;

        while (!open.isEmpty()) {
            var path = open.poll();
            if ((path.toRow != fromRow || path.toColumn != fromColumn) &&
                    (path.toRow == 0 || path.toRow == mundaneMode.length - 1 || path.toColumn == mundaneMode.length - 1)) {
                if (paths == null) {
                    paths = new ArrayList<>(3);
                }
                paths.add(path);
                if (paths.size() >= 3) {
                    break;
                }
            }

            stepTo(mundaneMode, open, closed, path, path.toRow - 1, path.toColumn);
            stepTo(mundaneMode, open, closed, path, path.toRow + 1, path.toColumn);
            stepTo(mundaneMode, open, closed, path, path.toRow, path.toColumn + 1);
        }

        return paths;
    }

    private static void stepTo(char[][] mundaneMode, Collection<MundanePath> open, boolean[][] closed, MundanePath from, int toRow, int toColumn) {
        if (toRow < 0 || toRow >= mundaneMode.length || toColumn < 0) {
            return;
        }
        var rowMundaneMode = mundaneMode[toRow];
        if (toColumn < rowMundaneMode.length && rowMundaneMode[toColumn] == '.' && !closed[toRow][toColumn]) {
            open.add(new MundanePath(toRow, toColumn, from.steps + 1));
            closed[toRow][toColumn] = true;
        }
    }

    private static final class Room {
        private final char name;
        private Map<Integer, Paths> expansionPaths;
        private Room[][] recursiveMode;
        private char[][] mundaneMode;

        private Room(char name) {
            this.name = name;
        }

        private Paths getExpansionPaths(int expansion) {
            return expansionPaths == null ? null : expansionPaths.get(expansion);
        }

        private void addExpansionPaths(int expansion, Paths paths) {
            if (expansionPaths == null) {
                expansionPaths = new HashMap<>();
            }
            expansionPaths.put(expansion, paths);
        }

        @Override
        public String toString() {
            return String.valueOf(name);
        }
    }

    private static final class Paths {
        private Map<Long, List<Path>> fromLeftPaths;
        private Map<Long, List<Path>> fromTopPaths;
        private Map<Long, List<Path>> fromBottomPaths;

        private void addFromLeftPaths(long fromLeftRow, List<Path> path) {
            if (path == null) {
                return;
            } else if (fromLeftPaths == null) {
                fromLeftPaths = new HashMap<>();
            }
            fromLeftPaths.put(fromLeftRow, path);
        }

        private void addFromTopPaths(long fromTopColumn, List<Path> path) {
            if (path == null) {
                return;
            } else if (fromTopPaths == null) {
                fromTopPaths = new HashMap<>();
            }
            fromTopPaths.put(fromTopColumn, path);
        }

        private void addFromBottomPaths(long fromBottomColumn, List<Path> path) {
            if (path == null) {
                return;
            } else if (fromBottomPaths == null) {
                fromBottomPaths = new HashMap<>();
            }
            fromBottomPaths.put(fromBottomColumn, path);
        }

        @Override
        public String toString() {
            var joiner = new StringJoiner("; ");

            if (fromLeftPaths != null) {
                fromLeftPaths.forEach((fromLeftRow, paths) -> paths.forEach(path -> joiner.add("[" + fromLeftRow + ", 0] " + path)));
            }
            if (fromTopPaths != null) {
                fromTopPaths.forEach((fromTopColumn, paths) -> paths.forEach(path -> joiner.add("[0, " + fromTopColumn + "] " + paths)));
            }
            if (fromBottomPaths != null) {
                fromBottomPaths.forEach((fromBottomColumn, paths) -> paths.forEach(path -> joiner.add("[end, " + fromBottomColumn + "] " + paths)));
            }

            return joiner.toString();
        }
    }

    private static final class MundanePath extends Path {
        private final int toRow;
        private final int toColumn;

        private MundanePath(int toRow, int toColumn, long steps) {
            super(steps);
            this.toRow = toRow;
            this.toColumn = toColumn;
        }

        @Override
        long getToRow() {
            return toRow;
        }

        @Override
        long getToColumn() {
            return toColumn;
        }
    }

    private static final class RecursivePath extends Path {
        private final long toRow;
        private final long toColumn;

        private RecursivePath(long toRow, long toColumn, long steps) {
            super(steps);
            this.toRow = toRow;
            this.toColumn = toColumn;
        }

        @Override
        long getToRow() {
            return toRow;
        }

        @Override
        long getToColumn() {
            return toColumn;
        }
    }

    private static abstract class Path {
        final long steps;

        private Path(long steps) {
            this.steps = steps;
        }

        abstract long getToRow();

        abstract long getToColumn();

        @Override
        public String toString() {
            return "→ [" + getToRow() + ", " + getToColumn() + "] = " + steps;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Path that = (Path) o;
            return getToRow() == that.getToRow() && getToColumn() == that.getToColumn() && steps == that.steps;
        }

        @Override
        public int hashCode() {
            return Objects.hash(getToRow(), getToColumn(), steps);
        }
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new IllegalStateException("Not part 2 on last day");
    }
}

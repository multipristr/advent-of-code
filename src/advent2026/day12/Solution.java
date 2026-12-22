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
import java.util.PriorityQueue;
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

        Paths paths = expandRoom(rooms.get('T'), 1);
        long fewestSteps = Long.MAX_VALUE;
        var tRoomRecursiveMode = rooms.get('T').recursiveMode;
        long offset = (long) Math.pow(tRoomRecursiveMode.length, 1);
        for (int mundaneRow = 0; mundaneRow < tRoomRecursiveMode.length; mundaneRow++) {
            for (var recursiveRow : expandRoom(tRoomRecursiveMode[mundaneRow][0], 1).getFromLeftPaths().keySet()) {
                for (var path : computeRecursivePath(tRoomRecursiveMode, 1, offset, mundaneRow, 0, recursiveRow, 0)) {
                    if (path.steps < fewestSteps && path.toMundaneColumn >= tRoomRecursiveMode.length - 1 && path.getToColumn() >= offset - 1) {
                        fewestSteps = path.steps;
                    }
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
        long offset = (long) Math.pow(recursiveMode.length, recursiveExpansion);

        var firstRowRecursiveMode = recursiveMode[0];
        for (int mundaneColumn = 0; mundaneColumn < firstRowRecursiveMode.length; mundaneColumn++) {
            for (var recursiveColumn : expandRoom(firstRowRecursiveMode[mundaneColumn], recursiveExpansion).getFromTopPaths().keySet()) {
                paths.addFromTopPaths(
                        mundaneColumn * offset + recursiveColumn,
                        computeRecursivePath(recursiveMode, recursiveExpansion, offset, 0, mundaneColumn, 0, recursiveColumn)
                );
            }
        }
        var lastRow = recursiveMode.length - 1;
        for (int mundaneRow = 1; mundaneRow < lastRow; mundaneRow++) {
            for (var recursiveRow : expandRoom(recursiveMode[mundaneRow][0], recursiveExpansion).getFromLeftPaths().keySet()) {
                paths.addFromLeftPaths(
                        mundaneRow * offset + recursiveRow,
                        computeRecursivePath(recursiveMode, recursiveExpansion, offset, mundaneRow, 0, recursiveRow, 0)
                );
            }
        }
        var lastRowRecursiveMode = recursiveMode[lastRow];
        for (int mundaneColumn = 0; mundaneColumn < lastRowRecursiveMode.length; mundaneColumn++) {
            for (var recursiveColumn : expandRoom(lastRowRecursiveMode[mundaneColumn], recursiveExpansion).getFromBottomPaths().keySet()) {
                paths.addFromBottomPaths(
                        mundaneColumn * offset + recursiveColumn,
                        computeRecursivePath(recursiveMode, recursiveExpansion, offset, lastRow, mundaneColumn, offset - 1, recursiveColumn)
                );
            }
        }

        return paths;
    }

    private static List<Path> computeRecursivePath(Room[][] recursiveMode, int recursiveExpansion, long offset,
                                                   int fromMundaneRow, int fromMundaneColumn, long fromRecursiveRow, long fromRecursiveColumn) {
        var lastMundaneIndex = recursiveMode.length - 1;
        var lastRecursiveIndex = offset - 1;

        List<Path> paths = null;
        Queue<RecursivePath> open = new PriorityQueue<>();
        open.add(new RecursivePath(fromMundaneRow, fromMundaneColumn, 0, fromRecursiveRow, fromRecursiveColumn));
        Map<Position, Long> closed = new HashMap<>();
        closed.put(new Position(fromMundaneRow, fromMundaneColumn, fromRecursiveRow, fromRecursiveColumn), 0L);

        while (!open.isEmpty()) {
            var path = open.poll();
            if ((path.toMundaneRow != fromMundaneRow || path.toMundaneColumn != fromMundaneColumn ||
                    path.toRecursiveRow != fromRecursiveRow || path.toRecursiveColumn != fromRecursiveColumn)
                    && (
                    (path.toMundaneRow == 0 && path.toRecursiveRow == 0) ||
                            (path.toMundaneRow == lastMundaneIndex && path.toRecursiveRow == lastRecursiveIndex) ||
                            (path.toMundaneColumn == lastMundaneIndex && path.toRecursiveColumn == lastRecursiveIndex)
            )) {
                if (paths == null) {
                    paths = new ArrayList<>();
                }
                paths.add(new RecursivePath(-1, -1, path.steps,
                        path.toMundaneRow * offset + path.toRecursiveRow,
                        path.toMundaneColumn * offset + path.toRecursiveColumn
                ));
            }

            if (path.toRecursiveRow - 1 < 0) {
                stepTo(recursiveMode, open, closed, path, path.toMundaneRow - 1, path.toMundaneColumn, lastRecursiveIndex, path.toRecursiveColumn);
            }
            if (path.toRecursiveRow + 1 > lastRecursiveIndex) {
                stepTo(recursiveMode, open, closed, path, path.toMundaneRow + 1, path.toMundaneColumn, 0, path.toRecursiveColumn);
            }
            if (path.toRecursiveColumn + 1 > lastRecursiveIndex) {
                stepTo(recursiveMode, open, closed, path, path.toMundaneRow, path.toMundaneColumn + 1, path.toRecursiveRow, 0);
            }
            var expansionPaths = expandRoom(recursiveMode[path.toMundaneRow][path.toMundaneColumn], recursiveExpansion);
            Stream.of(expansionPaths.getFromTopPaths(), expansionPaths.getFromBottomPaths(), expansionPaths.getFromLeftPaths())
                    .flatMap(map -> map.values().stream())
                    .flatMap(Collection::stream)
                    .forEach(expansionPath -> stepTo(open, closed, path.steps + expansionPath.steps,
                            path.toMundaneRow, path.toMundaneColumn, expansionPath.getToRow(), expansionPath.getToColumn()));
        }

        return paths;
    }

    private static void stepTo(Room[][] recursiveMode, Collection<RecursivePath> open, Map<Position, Long> closed,
                               RecursivePath from, int toMundaneRow, int toMundaneColumn, long toRecursiveRow, long toRecursiveColumn) {
        if (toMundaneRow < 0 || toMundaneRow >= recursiveMode.length || toMundaneColumn < 0) {
            return;
        }
        var rowRecursiveMode = recursiveMode[toMundaneRow];
        if (toMundaneColumn >= rowRecursiveMode.length) {
            return;
        }
        stepTo(open, closed, from.steps + 1, toMundaneRow, toMundaneColumn, toRecursiveRow, toRecursiveColumn);
    }

    private static void stepTo(Collection<RecursivePath> open, Map<Position, Long> closed,
                               long steps, int toMundaneRow, int toMundaneColumn, long toRecursiveRow, long toRecursiveColumn) {
        var position = new Position(toMundaneRow, toMundaneColumn, toRecursiveRow, toRecursiveColumn);
        var previousSteps = closed.get(position);
        if (previousSteps != null && previousSteps <= steps) {
            return;
        }
        open.add(new RecursivePath(toMundaneRow, toMundaneColumn, steps, toRecursiveRow, toRecursiveColumn));
        closed.put(position, steps);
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
        Queue<Path> open = new ArrayDeque<>();
        open.add(new Path(fromRow, fromColumn, 0));
        var closed = new boolean[mundaneMode.length][mundaneMode[0].length];
        closed[fromRow][fromColumn] = true;

        while (!open.isEmpty()) {
            var path = open.poll();
            if ((path.toMundaneRow != fromRow || path.toMundaneColumn != fromColumn) &&
                    (path.toMundaneRow == 0 || path.toMundaneRow == mundaneMode.length - 1 || path.toMundaneColumn == mundaneMode.length - 1)) {
                if (paths == null) {
                    paths = new ArrayList<>(3);
                }
                paths.add(path);
                if (paths.size() >= 3) {
                    break;
                }
            }

            stepTo(mundaneMode, open, closed, path, path.toMundaneRow - 1, path.toMundaneColumn);
            stepTo(mundaneMode, open, closed, path, path.toMundaneRow + 1, path.toMundaneColumn);
            stepTo(mundaneMode, open, closed, path, path.toMundaneRow, path.toMundaneColumn + 1);
        }

        return paths;
    }

    private static void stepTo(char[][] mundaneMode, Collection<Path> open, boolean[][] closed, Path from, int toRow, int toColumn) {
        if (toRow < 0 || toRow >= mundaneMode.length || toColumn < 0) {
            return;
        }
        var rowMundaneMode = mundaneMode[toRow];
        if (toColumn < rowMundaneMode.length && rowMundaneMode[toColumn] == '.' && !closed[toRow][toColumn]) {
            open.add(new Path(toRow, toColumn, from.steps + 1));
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

        private Map<Long, List<Path>> getFromLeftPaths() {
            return fromLeftPaths != null ? fromLeftPaths : Map.of();
        }

        private Map<Long, List<Path>> getFromTopPaths() {
            return fromTopPaths != null ? fromTopPaths : Map.of();
        }

        private Map<Long, List<Path>> getFromBottomPaths() {
            return fromBottomPaths != null ? fromBottomPaths : Map.of();
        }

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
                fromTopPaths.forEach((fromTopColumn, paths) -> paths.forEach(path -> joiner.add("[0, " + fromTopColumn + "] " + path)));
            }
            if (fromBottomPaths != null) {
                fromBottomPaths.forEach((fromBottomColumn, paths) -> paths.forEach(path -> joiner.add("[end, " + fromBottomColumn + "] " + path)));
            }

            return joiner.toString();
        }
    }

    private static final class RecursivePath extends Path {
        private final long toRecursiveRow;
        private final long toRecursiveColumn;

        private RecursivePath(int toMundaneRow, int toMundaneColumn, long steps, long toRecursiveRow, long toRecursiveColumn) {
            super(toMundaneRow, toMundaneColumn, steps);
            this.toRecursiveRow = toRecursiveRow;
            this.toRecursiveColumn = toRecursiveColumn;
        }

        @Override
        public long getToRow() {
            return toRecursiveRow;
        }

        @Override
        public long getToColumn() {
            return toRecursiveColumn;
        }

        @Override
        public String toString() {
            return toString(toRecursiveRow, toRecursiveColumn);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            RecursivePath that = (RecursivePath) o;
            return toMundaneRow == that.toMundaneRow && toMundaneColumn == that.toMundaneColumn && steps == that.steps
                    && toRecursiveRow == that.toRecursiveRow && toRecursiveColumn == that.toRecursiveColumn;
        }

        @Override
        public int hashCode() {
            return Objects.hash(toMundaneRow, toMundaneColumn, steps, toRecursiveRow, toRecursiveColumn);
        }
    }

    private static class Path implements Comparable<Path> {
        final int toMundaneRow;
        final int toMundaneColumn;
        final long steps;

        private Path(int toMundaneRow, int toMundaneColumn, long steps) {
            this.toMundaneRow = toMundaneRow;
            this.toMundaneColumn = toMundaneColumn;
            this.steps = steps;
        }

        public long getToRow() {
            return toMundaneRow;
        }

        public long getToColumn() {
            return toMundaneColumn;
        }

        @Override
        public int compareTo(Path that) {
            return Long.compare(this.steps, that.steps);
        }

        @Override
        public String toString() {
            return toString(toMundaneRow, toMundaneColumn);
        }

        String toString(long row, long column) {
            return "→ [" + row + ", " + column + "] = " + steps;
        }
    }

    private static final class Position {
        private final int mundaneRow;
        private final int mundaneColumn;
        private final long recursiveRow;
        private final long recursiveColumn;

        private Position(int mundaneRow, int mundaneColumn, long recursiveRow, long recursiveColumn) {
            this.mundaneRow = mundaneRow;
            this.mundaneColumn = mundaneColumn;
            this.recursiveRow = recursiveRow;
            this.recursiveColumn = recursiveColumn;
        }

        @Override
        public String toString() {
            return "[[" + mundaneRow + ", " + mundaneColumn + "], [" + recursiveRow + ", " + recursiveColumn + "]]";
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Position position = (Position) o;
            return mundaneRow == position.mundaneRow && mundaneColumn == position.mundaneColumn && recursiveRow == position.recursiveRow && recursiveColumn == position.recursiveColumn;
        }

        @Override
        public int hashCode() {
            return Objects.hash(mundaneRow, mundaneColumn, recursiveRow, recursiveColumn);
        }
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new IllegalStateException("Not part 2 on last day");
    }
}

package src.advent2026.day09;

import src.PuzzleSolver;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.stream.Collectors;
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
                "...#.."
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
                ".........."
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(290521L, 50104L, 1853455L);
    }

    @Override
    public List<String> getExampleInput2() {
        return List.of(
                "...#..\n" +
                "......\n" +
                "F...F.\n" +
                "L..7..\n" +
                "......\n" +
                "...#.."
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
                ".........."
        );
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(662985L, 2663193L);
    }

    private static int calculatePositionFactor(int topDistance, int leftDistance) {
        return 1 + topDistance + leftDistance * 1_000;
    }

    private static int calculatePrintTime(int topDistance, int leftDistance, Trace trace) {
        return trace.basePrintTime * calculatePositionFactor(topDistance, leftDistance);
    }

    private static Trace[][] parseMainboard(Stream<String> lines) {
        return lines.map(line -> line.chars().mapToObj(trace -> Trace.valueOf((char) trace)).toArray(Trace[]::new))
                .toArray(Trace[][]::new);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var mainboard = parseMainboard(lines);
        long printTime = -1;
        long newPrintTime = 0;
        while (printTime != newPrintTime) {
            printTime = newPrintTime;
            newPrintTime = 0;
            for (int row = 0; row < mainboard.length; row++) {
                var mainboardRow = mainboard[row];
                for (int column = 0; column < mainboardRow.length; column++) {
                    var trace = mainboardRow[column];
                    if (trace == Trace.DOT) {
                        var allPossibleTraces = findAllPossibleTraces(mainboard, mainboardRow, row, column);
                        if (allPossibleTraces.size() == 1) {
                            var deducedTrace = allPossibleTraces.iterator().next();
                            mainboardRow[column] = deducedTrace;
                            trace = deducedTrace;
                        }
                    }
                    newPrintTime += calculatePrintTime(row, column, trace);
                }
            }
        }
        return printTime;
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        var mainboard = parseMainboard(lines);
        long initialPrintTime = -1;
        long newPrintTime = 0;
        int circuitLength = 0;
        while (initialPrintTime != newPrintTime) {
            initialPrintTime = newPrintTime;
            newPrintTime = 0;
            circuitLength = 0;
            for (int row = 0; row < mainboard.length; row++) {
                var mainboardRow = mainboard[row];
                for (int column = 0; column < mainboardRow.length; column++) {
                    var trace = mainboardRow[column];
                    if (trace == Trace.DOT) {
                        var allPossibleTraces = findAllPossibleTraces(mainboard, mainboardRow, row, column);
                        if (allPossibleTraces.size() == 1) {
                            var deducedTrace = allPossibleTraces.iterator().next();
                            mainboardRow[column] = deducedTrace;
                            trace = deducedTrace;
                        }
                    }
                    if (trace != Trace.HASH) {
                        ++circuitLength;
                    }
                    newPrintTime += calculatePrintTime(row, column, trace);
                }
            }
        }

        return initialPrintTime + tryTrace(mainboard, circuitLength, 0, 0)
                .orElseThrow(() -> new IllegalStateException("No single connected circuit in " + Arrays.deepToString(mainboard)));
    }

    private OptionalLong tryTrace(Trace[][] mainboard, int circuitLength, int row, int column) {
        for (; row < mainboard.length; row++) {
            var mainboardRow = mainboard[row];
            for (; column < mainboardRow.length; column++) {
                if (mainboardRow[column] == Trace.DOT) {
                    var allPossibleTraces = findAllPossibleTraces(mainboard, mainboardRow, row, column);
                    if (allPossibleTraces.isEmpty()) {
                        return OptionalLong.empty();
                    }

                    for (var possibleTrace : allPossibleTraces) {
                        mainboardRow[column] = possibleTrace;
                        if (isCorrectCircuit(mainboard, circuitLength, row, column)) {
                            var nextPrintTime = tryTrace(mainboard, circuitLength, row, column + 1);
                            if (nextPrintTime.isPresent()) {
                                return OptionalLong.of(calculatePrintTime(row, column, possibleTrace) + nextPrintTime.getAsLong());
                            }
                        }
                        mainboardRow[column] = Trace.DOT;
                    }
                    return OptionalLong.empty();
                }
            }
            column = 0;
        }
        return isCorrectCircuit(mainboard, circuitLength, 0, 0) ? OptionalLong.of(0) : OptionalLong.empty();
    }

    private boolean isCorrectCircuit(Trace[][] mainboard, int circuitLength, int row, int column) {
        var closed = new boolean[mainboard.length][mainboard[0].length];
        var trace = mainboard[row][column];
        var directions = trace.directions.keySet().iterator().next();
        while (!closed[row][column]) {
            closed[row][column] = true;
            --circuitLength;
            trace = mainboard[row][column];
            if (trace == Trace.DOT) {
                return true;
            }
            directions = trace.getDirections(directions);
            row += directions.getKey();
            column += directions.getValue();
        }
        return circuitLength == 0;
    }

    private static EnumSet<Trace> findAllPossibleTraces(Trace[][] mainboard, Trace[] mainboardRow, int row, int column) {
        var left = getTraceAtRow(mainboardRow, column - 1);
        var allPossibleTraces = EnumSet.copyOf(left.rightConnections);

        var up = getTraceAt(mainboard, row - 1, column);
        allPossibleTraces.retainAll(up.downConnections);

        var down = getTraceAt(mainboard, row + 1, column);
        allPossibleTraces.retainAll(down.upConnections);

        var right = getTraceAtRow(mainboardRow, column + 1);
        allPossibleTraces.retainAll(right.leftConnections);

        return allPossibleTraces;
    }

    private static Trace getTraceAt(Trace[][] mainboard, int row, int column) {
        return row < 0 || row >= mainboard.length ? Trace.HASH : getTraceAtRow(mainboard[row], column);
    }

    private static Trace getTraceAtRow(Trace[] mainboardRow, int column) {
        return column < 0 || column >= mainboardRow.length ? Trace.HASH : mainboardRow[column];
    }

    private enum Trace {
        DOT(0, null),
        HASH(0, null),
        PIPE(2, -1, 0, -1, 0),
        DASH(3, 0, -1, 0, -1),
        F(5, 0, -1, 1, 0),
        SEVEN(7, 0, 1, 1, 0),
        L(11, 1, 0, 0, 1),
        J(13, 1, 0, 0, -1);

        private final int basePrintTime;
        private final Map<Map.Entry<Integer, Integer>, Map.Entry<Integer, Integer>> directions;
        private EnumSet<Trace> leftConnections;
        private EnumSet<Trace> upConnections;
        private EnumSet<Trace> downConnections;
        private EnumSet<Trace> rightConnections;

        Trace(int basePrintTime, int fromRow, int fromColumn, int toRow, int toColumn) {
            this(basePrintTime, Map.of(
                    Map.entry(fromRow, fromColumn), Map.entry(toRow, toColumn),
                    Map.entry(-toRow, -toColumn), Map.entry(-fromRow, -fromColumn)
            ));
        }

        Trace(int basePrintTime, Map<Map.Entry<Integer, Integer>, Map.Entry<Integer, Integer>> directions) {
            this.basePrintTime = basePrintTime;
            this.directions = directions;
        }

        static {
            var left = EnumSet.of(Trace.DASH, Trace.F, Trace.L);
            var up = EnumSet.of(Trace.PIPE, Trace.F, Trace.SEVEN);
            var down = EnumSet.of(Trace.PIPE, Trace.J, Trace.L);
            var right = EnumSet.of(Trace.DASH, Trace.J, Trace.SEVEN);
            var all = Stream.of(up, down, left, right).flatMap(Collection::stream).collect(Collectors.toCollection(() -> EnumSet.noneOf(Trace.class)));

            var notLeft = EnumSet.copyOf(all);
            notLeft.removeAll(left);
            var notUp = EnumSet.copyOf(all);
            notUp.removeAll(up);
            var notDown = EnumSet.copyOf(all);
            notDown.removeAll(down);
            var notRight = EnumSet.copyOf(all);
            notRight.removeAll(right);

            DOT.setConnections(all, all, all, all);
            PIPE.setConnections(notLeft, up, down, notRight);
            HASH.setConnections(notLeft, notUp, notDown, notRight);
            DASH.setConnections(left, notUp, notDown, right);
            F.setConnections(notLeft, notUp, down, right);
            SEVEN.setConnections(left, notUp, down, notRight);
            L.setConnections(notLeft, up, notDown, right);
            J.setConnections(left, up, notDown, notRight);
        }

        private void setConnections(EnumSet<Trace> leftConnections, EnumSet<Trace> upConnections, EnumSet<Trace> downConnections, EnumSet<Trace> rightConnections) {
            this.leftConnections = leftConnections;
            this.upConnections = upConnections;
            this.downConnections = downConnections;
            this.rightConnections = rightConnections;
        }

        public Map.Entry<Integer, Integer> getDirections(Map.Entry<Integer, Integer> fromDirections) {
            return directions.get(fromDirections);
        }

        private static Trace valueOf(char trace) {
            switch (trace) {
                case '.':
                    return Trace.DOT;
                case '#':
                    return Trace.HASH;
                case '|':
                    return Trace.PIPE;
                case '-':
                    return Trace.DASH;
                case 'F':
                    return Trace.F;
                case '7':
                    return Trace.SEVEN;
                case 'L':
                    return Trace.L;
                case 'J':
                    return Trace.J;
                default:
                    throw new IllegalArgumentException("Invalid trace: " + trace);
            }
        }

        @Override
        public String toString() {
            switch (this) {
                case DOT:
                    return ".";
                case HASH:
                    return "#";
                case PIPE:
                    return "|";
                case DASH:
                    return "-";
                case F:
                    return "F";
                case SEVEN:
                    return "7";
                case L:
                    return "L";
                case J:
                    return "J";
                default:
                    throw new UnsupportedOperationException("Trace " + name());
            }
        }
    }
}

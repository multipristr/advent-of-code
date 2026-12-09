package src.advent2026.day09;

import src.PuzzleSolver;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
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

    private static int calculatePositionFactor(int topDistance, int leftDistance) {
        return 1 + topDistance + leftDistance * 1_000;
    }

    private static int calculatePrintTime(int topDistance, int leftDistance, Trace trace) {
        return trace.basePrintTime * calculatePositionFactor(topDistance, leftDistance);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var mainboard = lines.map(line -> line.chars().mapToObj(trace -> Trace.valueOf((char) trace)).toArray(Trace[]::new))
                .toArray(Trace[][]::new);

        long printTime = -1;
        long newPrintTime = 0;
        while (printTime != newPrintTime) {
            printTime = newPrintTime;
            newPrintTime = 0;
            for (int row = 0; row < mainboard.length; row++) {
                var mainboardRow = mainboard[row];
                for (int column = 0; column < mainboard.length; column++) {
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

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    private enum Trace {
        DOT(0),
        HASH(0),
        PIPE(2),
        DASH(3),
        F(5),
        SEVEN(7),
        L(11),
        J(13);

        private final int basePrintTime;
        private EnumSet<Trace> leftConnections;
        private EnumSet<Trace> upConnections;
        private EnumSet<Trace> downConnections;
        private EnumSet<Trace> rightConnections;

        Trace(int basePrintTime) {
            this.basePrintTime = basePrintTime;
        }

        static {
            EnumSet<Trace> left = EnumSet.of(Trace.DASH, Trace.F, Trace.L);
            EnumSet<Trace> up = EnumSet.of(Trace.PIPE, Trace.F, Trace.SEVEN);
            EnumSet<Trace> down = EnumSet.of(Trace.PIPE, Trace.J, Trace.L);
            EnumSet<Trace> right = EnumSet.of(Trace.DASH, Trace.J, Trace.SEVEN);
            EnumSet<Trace> all = Stream.of(up, down, left, right).flatMap(Collection::stream).collect(Collectors.toCollection(() -> EnumSet.noneOf(Trace.class)));

            DOT.setConnections(all, all, all, all);
            PIPE.setConnections(EnumSet.noneOf(Trace.class), up, down, EnumSet.noneOf(Trace.class));
            HASH.setConnections(EnumSet.noneOf(Trace.class), EnumSet.noneOf(Trace.class), EnumSet.noneOf(Trace.class), EnumSet.noneOf(Trace.class));
            DASH.setConnections(left, EnumSet.noneOf(Trace.class), EnumSet.noneOf(Trace.class), right);
            F.setConnections(EnumSet.noneOf(Trace.class), EnumSet.noneOf(Trace.class), down, right);
            SEVEN.setConnections(left, EnumSet.noneOf(Trace.class), down, EnumSet.noneOf(Trace.class));
            L.setConnections(EnumSet.noneOf(Trace.class), up, EnumSet.noneOf(Trace.class), right);
            J.setConnections(left, up, EnumSet.noneOf(Trace.class), EnumSet.noneOf(Trace.class));
        }

        private void setConnections(EnumSet<Trace> upConnections, EnumSet<Trace> leftConnections, EnumSet<Trace> downConnections, EnumSet<Trace> rightConnections) {
            this.upConnections = upConnections;
            this.leftConnections = leftConnections;
            this.downConnections = downConnections;
            this.rightConnections = rightConnections;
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
    }
}

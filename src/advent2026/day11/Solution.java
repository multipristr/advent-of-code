package src.advent2026.day11;

import src.PuzzleSolver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {
    private static final Pattern LOGISTIC_SOFTWARE_PATTERN = Pattern.compile(
            "(?<left>acc|-?\\d+) (?<operator>[+-]) (?<right>acc|-?\\d+)(?: if acc (?<accumulatorCondition>[<>]) (?<accumulatorGuard>-?\\d+))?"
            );

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "acc = acc + 48 if acc < 460\n" +
                "acc = 1538 - acc\n" +
                "acc = 2109 - acc if acc > 1055\n" +
                "acc = acc + 513\n" +
                "acc = acc + -8 if acc > 1554\n" +
                "acc = 3937 - acc\n" +
                "acc = 4773 - acc if acc > 2385\n" +
                "acc = acc + 1 if acc > 2380\n" +
                "acc = 4765 - acc if acc < 2382\n" +
                "acc = acc + -1 if acc < 2384\n" +
                "acc = 4769 - acc if acc < 2385\n" +
                "acc = acc + -359"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(3545L);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(40L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        long accumulator = 2026;
        var linesIterator = lines.iterator();
        while (linesIterator.hasNext()) {
            var line = linesIterator.next();
            var matcher = LOGISTIC_SOFTWARE_PATTERN.matcher(line);
            matcher.find();

            var accumulatorCondition = matcher.group("accumulatorCondition");
            if (accumulatorCondition == null) {
                accumulator = computeLocationId(matcher, accumulator);
            } else {
                var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
                if ("<".equals(accumulatorCondition) && accumulator < accumulatorGuard ||
                    ">".equals(accumulatorCondition) && accumulator > accumulatorGuard) {
                    accumulator = computeLocationId(matcher, accumulator);
                }
            }
        }
        return accumulator;
    }

    private static long computeLocationId(Matcher matcher, long accumulator) {
        var operator = matcher.group("operator");
        if ("+".equals(operator)) {
            var rightString = matcher.group("right");
            return accumulator + Long.parseLong(rightString);
        } else {
            var leftString = matcher.group("left");
            return Long.parseLong(leftString) - accumulator;
        }
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        Iterable<String> reversedLines = lines.collect(ArrayDeque::new, ArrayDeque::addFirst, (a, b) -> b.forEach(a::addFirst));
        List<Range> itemNumbers = List.of(new Range(2026, 2026));
        for (var line : reversedLines) {
            var matcher = LOGISTIC_SOFTWARE_PATTERN.matcher(line);
            matcher.find();
            itemNumbers = computeItemNumbers(itemNumbers, matcher);
        }
        return itemNumbers.stream().mapToLong(Range::length).sum();
    }

    private static List<Range> computeItemNumbers(List<Range> locationIds, Matcher matcher) {
        var computeItemNumber = createItemNumberComputation(matcher);

        var accumulatorCondition = matcher.group("accumulatorCondition");
        if (accumulatorCondition == null) {
            return locationIds.stream().map(computeItemNumber).collect(Collectors.toList());
        } else {
            var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
            Range inCondition, outsideCondition;
            if ("<".equals(accumulatorCondition)) {
                inCondition = new Range(Long.MIN_VALUE, accumulatorGuard - 1);
                outsideCondition = new Range(accumulatorGuard, Long.MAX_VALUE);
            } else {
                inCondition = new Range(accumulatorGuard + 1, Long.MAX_VALUE);
                outsideCondition = new Range(Long.MIN_VALUE, accumulatorGuard);
            }
            List<Range> itemNumbers = new ArrayList<>();
            for (var locationId : locationIds) {
                locationId.intersection(outsideCondition).ifPresent(itemNumbers::add);

                var itemNumber = computeItemNumber.apply(locationId);
                itemNumber.intersection(inCondition).ifPresent(itemNumbers::add);
            }
            return merge(itemNumbers);
        }
    }

    private static List<Range> merge(List<Range> ranges) {
        ranges.sort(null);

        List<Range> merged = new ArrayList<>();
        var left = ranges.get(0);
        var rangeIterator = ranges.listIterator(1);
        while (rangeIterator.hasNext()) {
            var right = rangeIterator.next();

            if (right.from <= left.to + 1) {
                left = new Range(left.from, Math.max(left.to, right.to));
            } else {
                merged.add(left);
                left = right;
            }
        }
        merged.add(left);
        return merged;
    }

    private static UnaryOperator<Range> createItemNumberComputation(Matcher matcher) {
        var operator = matcher.group("operator");
        if ("+".equals(operator)) {
            var right = Long.parseLong(matcher.group("right"));
            return range -> new Range(range.from - right, range.to - right);
        } else {
            var left = Long.parseLong(matcher.group("left"));
            return range -> new Range(left - range.to, left - range.from);
        }
    }

    private static final class Range implements Comparable<Range> {
        private final long from;
        private final long to;

        private Range(long from, long to) {
            this.from = from;
            this.to = to;
        }

        private Optional<Range> intersection(Range other) {
            long f = Math.max(from, other.from);
            long t = Math.min(to, other.to);
            return f <= t ? Optional.of(new Range(f, t)) : Optional.empty();
        }

        private long length() {
            return to - from + 1;
        }

        @Override
        public int compareTo(Range that) {
            return Long.compare(from, that.from);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Range range = (Range) o;
            return from == range.from && to == range.to;
        }

        @Override
        public int hashCode() {
            return Objects.hash(from, to);
        }
    }
}

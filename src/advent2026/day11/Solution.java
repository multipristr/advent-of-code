package src.advent2026.day11;

import src.PuzzleSolver;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Integer> {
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
    public List<Integer> getExampleOutput2() {
        return List.of(40);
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
    public Integer solvePartTwo(Stream<String> lines) {
        var reversedLines = lines.collect(ArrayDeque<String>::new, ArrayDeque::addFirst, (a, b) -> b.forEach(a::addFirst));
        Collection<Long> itemNumbers = Set.of(2026L);
        for (var line : reversedLines) {
            var matcher = LOGISTIC_SOFTWARE_PATTERN.matcher(line);
            matcher.find();
            itemNumbers = computeItemNumbers(itemNumbers, matcher);
        }
        return itemNumbers.size();
    }

    private static Collection<Long> computeItemNumbers(Collection<Long> locationIds, Matcher matcher) {
        var computeItemNumber = createItemNumberComputation(matcher);

        var accumulatorCondition = matcher.group("accumulatorCondition");
        if (accumulatorCondition == null) {
            return locationIds.stream().map(computeItemNumber::applyAsLong).collect(Collectors.toSet());
        } else {
            var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
            LongPredicate passesCondition = "<".equals(accumulatorCondition)
                    ? accumulator -> accumulator < accumulatorGuard
                    : accumulator -> accumulator > accumulatorGuard;
            Collection<Long> itemNumbers = new HashSet<>();
            for (var locationId : locationIds) {
                if (!passesCondition.test(locationId)) {
                    itemNumbers.add(locationId);
                }
                var itemNumber = computeItemNumber.applyAsLong(locationId);
                if (passesCondition.test(itemNumber)) {
                    itemNumbers.add(itemNumber);
                }
            }
            return itemNumbers;
        }
    }

    private static LongUnaryOperator createItemNumberComputation(Matcher matcher) {
        var operator = matcher.group("operator");
        if ("+".equals(operator)) {
            var right = Long.parseLong(matcher.group("right"));
            return accumulator -> accumulator - right;
        } else {
            var left = Long.parseLong(matcher.group("left"));
            return accumulator -> left - accumulator;
        }
    }
}

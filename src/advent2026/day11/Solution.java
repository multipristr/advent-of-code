package src.advent2026.day11;

import src.PuzzleSolver;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {
    private static final Pattern LOGISTIC_SOFTWARE_PATTERN = Pattern.compile(
            "(?<left>acc|-?\\d+) (?<operator>[+\\-]) (?<right>acc|-?\\d+)(?: if acc (?<accumulatorCondition>[<>]) (?<accumulatorGuard>-?\\d+))?"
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
        AtomicLong accumulator = new AtomicLong(2026);
        lines.map(line -> {
                    var matcher = LOGISTIC_SOFTWARE_PATTERN.matcher(line);
                    matcher.find();
                    return matcher;
                })
                .forEach(matcher -> {
                    var accumulatorCondition = matcher.group("accumulatorCondition");
                    if (accumulatorCondition != null) {
                        var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
                        if ("<".equals(accumulatorCondition) && accumulator.get() < accumulatorGuard ||
                            ">".equals(accumulatorCondition) && accumulator.get() > accumulatorGuard)
                            executeOperation(accumulator, matcher);
                    } else {
                        executeOperation(accumulator, matcher);
                    }
                });
        return accumulator.get();
    }

    private static void executeOperation(AtomicLong accumulator, Matcher matcher) {
        var leftString = matcher.group("left");
        var left = determineOperandValue(accumulator, leftString);
        var rightString = matcher.group("right");
        var right = determineOperandValue(accumulator, rightString);
        var operator = matcher.group("operator");
        if ("+".equals(operator)) {
            accumulator.set(left + right);
        } else {
            accumulator.set(left - right);
        }
    }

    private static long determineOperandValue(AtomicLong accumulator, String operand) {
        return "acc".equals(operand) ? accumulator.get() : Long.parseLong(operand);
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

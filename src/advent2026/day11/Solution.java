package src.advent2026.day11;

import src.PuzzleSolver;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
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

    private List<Function<Long, Long>> parseInstructions(Stream<String> lines) {
        return lines.map(line -> {
                    var matcher = LOGISTIC_SOFTWARE_PATTERN.matcher(line);
                    matcher.find();
                    return matcher;
                })
                .map(this::parseInstruction)
                .collect(Collectors.toList());
    }

    private Function<Long, Long> parseInstruction(Matcher matcher) {
        var operator = matcher.group("operator");
        Function<Long, Long> instruction;
        if ("+".equals(operator)) {
            var right = Long.parseLong(matcher.group("right"));
            instruction = acc -> acc + right;
        } else {
            var left = Long.parseLong(matcher.group("left"));
            instruction = acc -> left - acc;
        }

        var accumulatorCondition = matcher.group("accumulatorCondition");
        if (accumulatorCondition != null) {
            var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
            return "<".equals(accumulatorCondition) ?
                    (acc -> acc < accumulatorGuard ? instruction.apply(acc) : acc) :
                    (acc -> acc > accumulatorGuard ? instruction.apply(acc) : acc);
        } else {
            return instruction;
        }
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var instructions = parseInstructions(lines);
        return computeItemNumber(instructions, 2026);
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        var instructions = parseInstructions(lines);
        return LongStream.rangeClosed(Long.MIN_VALUE, Long.MAX_VALUE).parallel()
                .filter(locationId -> computeItemNumber(instructions, locationId) == 2026)
                .count();
    }

    private static long computeItemNumber(Collection<Function<Long, Long>> instructions, long accumulator) {
        for (var instruction : instructions) {
            accumulator = instruction.apply(accumulator);
        }
        return accumulator;
    }

}

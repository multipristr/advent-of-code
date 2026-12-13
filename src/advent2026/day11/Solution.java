package src.advent2026.day11;

import src.PuzzleSolver;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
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
        var reversedLines = lines.collect(ArrayDeque<String>::new, ArrayDeque::addFirst, (a, b) -> b.forEach(a::addFirst));
        var itemNumbers = Set.of(2026L);
        for (var line : reversedLines) {
            var matcher = LOGISTIC_SOFTWARE_PATTERN.matcher(line);
            matcher.find();

            var accumulatorCondition = matcher.group("accumulatorCondition");
            var operator = matcher.group("operator");
            if ("+".equals(operator)) {
                var right = Long.parseLong(matcher.group("right"));
                if (accumulatorCondition != null) {
                    var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
                    var boundary = accumulatorGuard + right;
                    Set<Long> newItemNumbers = new HashSet<>();
                    if ("<".equals(accumulatorCondition)) {
                        itemNumbers.forEach(itemNumber -> {
                            if (itemNumber < boundary) {
                                newItemNumbers.add(itemNumber - right);
                            }
                            if (itemNumber >= accumulatorGuard) {
                                newItemNumbers.add(itemNumber);
                            }
                        });
                    } else {
                        itemNumbers.forEach(itemNumber -> {
                            if (itemNumber <= accumulatorGuard) {
                                newItemNumbers.add(itemNumber);
                            }
                            if (itemNumber > boundary) {
                                newItemNumbers.add(itemNumber - right);
                            }
                        });
                    }
                    itemNumbers = newItemNumbers;
                } else {
                    itemNumbers = itemNumbers.stream().map(itemNumber -> itemNumber - right).collect(Collectors.toSet());
                }
            } else {
                var left = Long.parseLong(matcher.group("left"));
                if (accumulatorCondition != null) {
                    var accumulatorGuard = Long.parseLong(matcher.group("accumulatorGuard"));
                    var boundary = left - accumulatorGuard;
                    Set<Long> newItemNumbers = new TreeSet<>();
                    if ("<".equals(accumulatorCondition)) {
                        itemNumbers.forEach(itemNumber -> {
                            if (itemNumber >= accumulatorGuard) {
                                newItemNumbers.add(itemNumber);
                                if (itemNumber > boundary) {
                                    newItemNumbers.add(left - itemNumber);
                                }
                            }
                        });
                    } else {
                        itemNumbers.forEach(itemNumber -> {
                            if (itemNumber <= accumulatorGuard) {
                                newItemNumbers.add(itemNumber);
                                if (itemNumber < boundary) {
                                    newItemNumbers.add(left - itemNumber);
                                }
                            }
                        });
                    }
                    itemNumbers = newItemNumbers;
                } else {
                    itemNumbers = itemNumbers.stream().map(itemNumber -> left - itemNumber).collect(Collectors.toSet());
                }
            }
        }
        return (long) itemNumbers.size();
    }
}

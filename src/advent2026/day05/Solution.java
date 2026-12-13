package src.advent2026.day05;

import src.PuzzleSolver;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of("[9] [*9] [/2] [1->9] [oct] [bksp]");
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(4268L);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(35332647L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        return solve(lines, 3);
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        return solve(lines, Integer.MAX_VALUE);
    }

    private long solve(Stream<String> lines, int buttonPresses) {
        var buttonFunctionalities = lines.flatMap(line -> Arrays.stream(line.split("\\s+")))
                .map(this::mapButtonToFunctionality)
                .collect(Collectors.toList());

        long reachableNumbersSum = 0;
        Set<Integer> reachableNumbers = new HashSet<>(10_000);
        reachableNumbers.add(0);
        for (int buttonPress = 0; buttonPress < buttonPresses; buttonPress++) {
            Set<Integer> pressReachedNumbers = new HashSet<>(10_000);
            for (var displayValue : reachableNumbers) {
                for (var buttonFunctionality : buttonFunctionalities) {
                    var newDisplayValue = buttonFunctionality.applyAsInt(displayValue);
                    if (newDisplayValue < 10_000 && !reachableNumbers.contains(newDisplayValue) && pressReachedNumbers.add(newDisplayValue)) {
                        reachableNumbersSum += newDisplayValue;
                    }
                }
            }
            if (pressReachedNumbers.isEmpty()) {
                break;
            }
            reachableNumbers.addAll(pressReachedNumbers);
        }
        return reachableNumbersSum;
    }

    private IntUnaryOperator mapButtonToFunctionality(String button) {
        if (button.charAt(1) == '*') {
            int buttonValue = Character.getNumericValue(button.charAt(2));
            return displayValue -> displayValue * buttonValue;
        } else if (button.charAt(1) == '/') {
            int buttonValue = Character.getNumericValue(button.charAt(2));
            return displayValue -> displayValue / buttonValue;
        } else if (button.contains("->")) {
            var targetValue = button.charAt(1);
            var replacementValue = button.charAt(4);
            return displayValue -> {
                var oldDisplayString = Integer.toString(displayValue);
                var newDisplayString = oldDisplayString.replace(targetValue, replacementValue);
                return Integer.parseInt(newDisplayString);
            };
        } else if (Character.isDigit(button.charAt(1))) {
            int buttonValue = Character.getNumericValue(button.charAt(1));
            return displayValue -> displayValue * 10 + buttonValue;
        } else if ("[oct]".equals(button)) {
            return displayValue -> Integer.parseInt(Integer.toOctalString(displayValue));
        } else if ("[bksp]".equals(button)) {
            return displayValue -> displayValue / 10;
        } else {
            throw new UnsupportedOperationException("Unknown button functionality: " + button);
        }
    }
}

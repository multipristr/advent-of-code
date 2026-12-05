package src.advent2026.day05;

import src.PuzzleSolver;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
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

        Map<Integer, Integer> reachableNumberButtonPresses = new HashMap<>(10_000);
        reachableNumberButtonPresses.put(0, buttonPresses);
        pressButtons(buttonFunctionalities, reachableNumberButtonPresses, 0, buttonPresses);
        return reachableNumberButtonPresses.keySet().stream()
                .mapToLong(i -> i)
                .sum();
    }

    private Function<Integer, Integer> mapButtonToFunctionality(String button) {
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

    private static void pressButtons(Collection<Function<Integer, Integer>> buttonFunctionalities, Map<Integer, Integer> reachableNumbers,
                                     int displayValue, int remainingButtonPresses) {
        if (remainingButtonPresses <= 0) {
            return;
        }
        var nextButtonPresses = remainingButtonPresses - 1;
        for (Function<Integer, Integer> buttonFunctionality : buttonFunctionalities) {
            var newDisplayValue = buttonFunctionality.apply(displayValue);
            if (newDisplayValue > 9999) {
                continue;
            }
            var previousButtonPresses = reachableNumbers.get(newDisplayValue);
            if (previousButtonPresses != null && previousButtonPresses >= nextButtonPresses) {
                continue;
            }
            reachableNumbers.put(newDisplayValue, nextButtonPresses);
            pressButtons(buttonFunctionalities, reachableNumbers, newDisplayValue, nextButtonPresses);
        }
    }
}

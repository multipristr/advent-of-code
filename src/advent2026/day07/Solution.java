package src.advent2026.day07;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<String, String> {
    private static final Pattern LOCATION_INSTRUCTIONS_PATTERN = Pattern.compile("(?<location>\\p{Upper}+) is (?<instruction>\\p{Print}+)");
    private static final Pattern AT_PATTERN = Pattern.compile("at (?<x>\\d+),(?<y>\\d+)");
    private static final Pattern FROM_PATTERN = Pattern.compile("(?<x>[+-]?\\d+),(?<y>[+-]?\\d+) from (?<location>\\p{Upper}+)");
    private static final Pattern BETWEEN_PATTERN = Pattern.compile("between (?<location1>\\p{Upper}+) and (?<location2>\\p{Upper}+)");

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "A is at 10606,13707\n" +
                "B is +17,-161 from A\n" +
                "C is -91,+60 from D\n" +
                "E is at 10379,13888\n" +
                "G is +0,-0 from H\n" +
                "SHOVEL is between F and C\n" +
                "F is at 9960,13817\n" +
                "D is between E and B"
        );
    }

    @Override
    public List<String> getExampleOutput1() {
        return List.of("10185,13797");
    }

    @Override
    public List<String> getExampleInput2() {
        return List.of(
                "A is at 0,0\n" +
                "A is between SHOVEL and X\n" +
                "SHOVEL is 10,10 from X"
        );
    }

    @Override
    public List<String> getExampleOutput2() {
        return List.of("-5,-5");
    }

    @Override
    public String solvePartOne(Stream<String> lines) {
        return solve(lines, "SHOVEL");
    }

    @Override
    public String solvePartTwo(Stream<String> lines) {
        return solve(lines, "X");
    }

    private String solve(Stream<String> lines, String locationToFind) {
        Map<String, Map.Entry<Integer, Integer>> locationCoordinates = new HashMap<>();
        List<Instruction> locationInstructions = new ArrayList<>();
        lines.map(line -> {
                    var matcher = LOCATION_INSTRUCTIONS_PATTERN.matcher(line);
                    matcher.find();
                    return matcher;
                })
                .forEach(matcher -> {
                    var location = matcher.group("location");
                    var instruction = matcher.group("instruction");

                    var atMatcher = AT_PATTERN.matcher(instruction);
                    var fromMatcher = FROM_PATTERN.matcher(instruction);
                    var betweenMatcher = BETWEEN_PATTERN.matcher(instruction);
                    if (atMatcher.find()) {
                        var x = Integer.parseInt(atMatcher.group("x"));
                        var y = Integer.parseInt(atMatcher.group("y"));
                        locationCoordinates.put(location, Map.entry(x, y));
                    } else if (fromMatcher.find()) {
                        var x = Integer.parseInt(fromMatcher.group("x"));
                        var y = Integer.parseInt(fromMatcher.group("y"));
                        var locationName = fromMatcher.group("location");
                        locationInstructions.add(new Instruction(location, x, y, locationName));
                    } else if (betweenMatcher.find()) {
                        var location1Name = betweenMatcher.group("location1");
                        var location2Name = betweenMatcher.group("location2");
                        locationInstructions.add(new Instruction(location, location1Name, location2Name));
                    } else {
                        throw new IllegalArgumentException("Invalid instruction: " + instruction);
                    }
                });
        if (locationCoordinates.containsKey(locationToFind)) {
            var coordinates = locationCoordinates.get(locationToFind);
            return coordinates.getKey() + "," + coordinates.getValue();
        }

        List<Instruction> solvedEquations;
        do {
            solvedEquations = locationInstructions.stream()
                    .filter(instruction -> {
                        locationCoordinates.forEach(instruction::plugIn);
                        return instruction.terms.size() <= 1;
                    })
                    .collect(Collectors.toList());
            for (var solvedEquation : solvedEquations) {
                if (solvedEquation.terms.size() == 1) {
                    var solution = solvedEquation.getSolution();
                    if (locationToFind.equals(solution.getKey())) {
                        return solution.getValue().getKey() + "," + solution.getValue().getValue();
                    }
                    locationCoordinates.put(solution.getKey(), solution.getValue());
                }
                locationInstructions.remove(solvedEquation);
            }
        } while (!solvedEquations.isEmpty());

        while (!locationInstructions.isEmpty()) {
            var solution = locationInstructions.stream()
                    .filter(instruction -> instruction.terms.size() == 1 && instruction.terms.containsKey(locationToFind))
                    .map(Instruction::getSolution)
                    .findAny();
            if (solution.isPresent()) {
                return solution.get().getValue().getKey() + "," + solution.get().getValue().getValue();
            }

            Instruction pivotInstruction = null;
            String pivot = null;
            int shortestInstruction = Integer.MAX_VALUE;
            for (var instruction : locationInstructions) {
                if (instruction.terms.size() < shortestInstruction) {
                    for (var term : instruction.terms.keySet()) {
                        if (!locationToFind.equals(term)) {
                            pivotInstruction = instruction;
                            pivot = term;
                            shortestInstruction = instruction.terms.size();
                            break;
                        }
                    }
                }
            }
            if (pivot == null) {
                break;
            }

            locationInstructions.remove(pivotInstruction);
            pivotInstruction.normalize(pivot);
            for (var instruction : locationInstructions) {
                instruction.substitute(pivot, pivotInstruction);
            }
            locationInstructions.removeIf(instruction -> instruction.terms.isEmpty());
        }
        throw new IllegalStateException(locationToFind + " coordinates not found");
    }

    private static final class Instruction {
        private final Map<String, Double> terms = new HashMap<>();
        private double x;
        private double y;

        private Instruction(String locationBetween, String locationFrom, String locationTo) {
            addTerm(locationBetween, 2.0);
            addTerm(locationFrom, -1.0);
            addTerm(locationTo, -1.0);
        }

        private Instruction(String location, double x, double y, String locationFrom) {
            addTerm(location, 1.0);
            this.x = x;
            this.y = y;
            addTerm(locationFrom, -1.0);
        }

        private void plugIn(String location, Map.Entry<Integer, Integer> locationCoordinates) {
            var coefficient = terms.remove(location);
            if (coefficient == null) {
                return;
            }

            x -= coefficient * locationCoordinates.getKey();
            y -= coefficient * locationCoordinates.getValue();
        }

        private void normalize(String location) {
            var coefficient = terms.remove(location);
            terms.replaceAll((k, v) -> v / coefficient);
            x /= coefficient;
            y /= coefficient;
        }

        private void substitute(String location, Instruction instruction) {
            var coefficient = terms.remove(location);
            if (coefficient == null) {
                return;
            }

            instruction.terms.forEach((k, v) -> addTerm(k, -v * coefficient));
            x -= coefficient * instruction.x;
            y -= coefficient * instruction.y;
        }

        private void addTerm(String location, double coefficient) {
            terms.merge(location, coefficient, (a, b) -> Math.abs(a + b) < 1e-9 ? null : a + b);
        }

        private Map.Entry<String, Map.Entry<Integer, Integer>> getSolution() {
            var term = terms.entrySet().iterator().next();
            int x = (int) Math.round(this.x / term.getValue());
            int y = (int) Math.round(this.y / term.getValue());
            return Map.entry(term.getKey(), Map.entry(x, y));
        }
    }
}

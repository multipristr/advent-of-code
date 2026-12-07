package src.advent2026.day07;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<String, String> {
    private static final Pattern LOCATION_INSTRUCTIONS_PATTERN = Pattern.compile("(?<location>\\p{Upper}+) is (?<instruction>\\p{Print}+)");
    private static final Pattern AT_PATTERN = Pattern.compile("at (?<x>\\d+),(?<y>\\d+)");
    private static final Pattern FROM_PATTERN = Pattern.compile("(?<x>\\+?-?\\d+),(?<y>\\+?-?\\d+) from (?<location>\\p{Upper}+)");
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
        return List.of("-10,-10");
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
        Map<String, List<Function<Set<String>, Optional<Map.Entry<Integer, Integer>>>>> locationInstructions = new HashMap<>();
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
                        locationCoordinates.put(location, Map.entry(Integer.parseInt(atMatcher.group("x")), Integer.parseInt(atMatcher.group("y"))));
                    } else if (fromMatcher.find()) {
                        var x = Integer.parseInt(fromMatcher.group("x"));
                        var y = Integer.parseInt(fromMatcher.group("y"));
                        var locationName = fromMatcher.group("location");
                        locationInstructions.computeIfAbsent(location, k -> new ArrayList<>()).add(visited ->
                                findLocationCoordinates(locationInstructions, locationCoordinates, visited, locationName)
                                        .map(coordinates -> Map.entry(coordinates.getKey() + x, coordinates.getValue() + y))
                        );
                        locationInstructions.computeIfAbsent(locationName, k -> new ArrayList<>()).add(visited ->
                                findLocationCoordinates(locationInstructions, locationCoordinates, visited, location)
                                        .map(coordinates -> Map.entry(coordinates.getKey() - x, coordinates.getValue() - y))
                        );
                    } else if (betweenMatcher.find()) {
                        var location1Name = betweenMatcher.group("location1");
                        var location2Name = betweenMatcher.group("location2");
                        locationInstructions.computeIfAbsent(location, k -> new ArrayList<>()).add(visited -> findLocationCoordinates(locationInstructions, locationCoordinates, visited, location1Name)
                                .flatMap(location1Coordinates -> findLocationCoordinates(locationInstructions, locationCoordinates, visited, location2Name)
                                        .map(location2Coordinates -> Map.entry(
                                                (location1Coordinates.getKey() + location2Coordinates.getKey()) / 2,
                                                (location1Coordinates.getValue() + location2Coordinates.getValue()) / 2
                                        )))
                        );
                        locationInstructions.computeIfAbsent(location1Name, k -> new ArrayList<>()).add(visited -> findLocationCoordinates(locationInstructions, locationCoordinates, visited, location)
                                .flatMap(coordinates -> findLocationCoordinates(locationInstructions, locationCoordinates, visited, location2Name)
                                        .map(location2Coordinates -> Map.entry(
                                                2 * coordinates.getKey() - location2Coordinates.getKey(),
                                                2 * coordinates.getValue() - location2Coordinates.getValue()
                                        )))
                        );
                        locationInstructions.computeIfAbsent(location2Name, k -> new ArrayList<>()).add(visited -> findLocationCoordinates(locationInstructions, locationCoordinates, visited, location)
                                .flatMap(coordinates -> findLocationCoordinates(locationInstructions, locationCoordinates, visited, location1Name)
                                        .map(location1Coordinates -> Map.entry(
                                                2 * coordinates.getKey() - location1Coordinates.getKey(),
                                                2 * coordinates.getValue() - location1Coordinates.getValue()
                                        )))
                        );
                    } else {
                        throw new IllegalArgumentException("Invalid instruction: " + instruction);
                    }
                });

        var coordinates = findLocationCoordinates(locationInstructions, locationCoordinates, new HashSet<>(), locationToFind)
                .orElseThrow(() -> new IllegalStateException(locationToFind + " coordinates not found"));
        return coordinates.getKey() + "," + coordinates.getValue();
    }

    private static Optional<Map.Entry<Integer, Integer>> findLocationCoordinates(
            Map<String, List<Function<Set<String>, Optional<Map.Entry<Integer, Integer>>>>> locationInstructions,
            Map<String, Map.Entry<Integer, Integer>> locationCoordinates,
            Set<String> visited,
            String location
    ) {
        var coordinates = locationCoordinates.get(location);
        if (coordinates != null) {
            return Optional.of(coordinates);
        }
        if (!visited.add(location)) {
            return Optional.empty();
        }

        for (var instruction : locationInstructions.get(location)) {
            var instructionCoordinates = instruction.apply(visited);
            if (instructionCoordinates.isPresent()) {
                locationCoordinates.put(location, instructionCoordinates.get());
                visited.remove(location);
                return instructionCoordinates;
            }
        }
        visited.remove(location);
        return Optional.empty();
    }
}

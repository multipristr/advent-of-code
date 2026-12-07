package src.advent2026.day07;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<String, String> {
    private static final Pattern LOCATION_INSTRUCTIONS_PATTERN = Pattern.compile("(?<location>\\p{Upper}+) is (?<instructions>\\p{Print}+)");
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
    public List<String> getExampleOutput2() {
        return List.of("X");
    }

    @Override
    public String solvePartOne(Stream<String> lines) {
        var locationInstructions = lines.map(line -> {
                    var matcher = LOCATION_INSTRUCTIONS_PATTERN.matcher(line);
                    matcher.find();
                    return matcher;
                })
                .collect(Collectors.groupingBy(
                        matcher -> matcher.group("location"),
                        Collectors.mapping(matcher -> matcher.group("instructions"), Collectors.toList())
                ));

        Map<String, Map.Entry<Integer, Integer>> locationCoordinates = new HashMap<>();
        var shovelCoordinates = findLocationCoordinates(locationInstructions, locationCoordinates, "SHOVEL").orElseThrow();
        return shovelCoordinates.getKey() + "," + shovelCoordinates.getValue();
    }

    private static Optional<Map.Entry<Integer, Integer>> findLocationCoordinates(
            Map<String, List<String>> locationInstructions,
            Map<String, Map.Entry<Integer, Integer>> locationCoordinates,
            String location
    ) {
        var coordinates = locationCoordinates.get(location);

        if (coordinates == null) {
            for (var instructions : locationInstructions.get(location)) {
                var atMatcher = AT_PATTERN.matcher(instructions);
                var fromMatcher = FROM_PATTERN.matcher(instructions);
                var betweenMatcher = BETWEEN_PATTERN.matcher(instructions);
                if (atMatcher.find()) {
                    coordinates = Map.entry(Integer.parseInt(atMatcher.group("x")), Integer.parseInt(atMatcher.group("y")));
                } else if (fromMatcher.find()) {
                    var x = Integer.parseInt(fromMatcher.group("x"));
                    var y = Integer.parseInt(fromMatcher.group("y"));
                    var fromCoordinates = findLocationCoordinates(locationInstructions, locationCoordinates, fromMatcher.group("location"));
                    if (fromCoordinates.isEmpty()) {
                        continue;
                    }
                    coordinates = Map.entry(fromCoordinates.get().getKey() + x, fromCoordinates.get().getValue() + y);
                } else if (betweenMatcher.find()) {
                    var location1 = findLocationCoordinates(locationInstructions, locationCoordinates, betweenMatcher.group("location1"));
                    if (location1.isEmpty()) {
                        continue;
                    }
                    var location2 = findLocationCoordinates(locationInstructions, locationCoordinates, betweenMatcher.group("location2"));
                    if (location2.isEmpty()) {
                        continue;
                    }
                    coordinates = Map.entry(
                            (location1.get().getKey() + location2.get().getKey()) / 2,
                            (location1.get().getValue() + location2.get().getValue()) / 2
                    );
                } else {
                    throw new IllegalArgumentException("Invalid instruction: " + instructions);
                }
                if (coordinates != null) {
                    break;
                }
            }
            if (coordinates == null) {
                return Optional.empty();
            }
            locationCoordinates.put(location, coordinates);
        }

        return Optional.of(coordinates);
    }

    @Override
    public String solvePartTwo(Stream<String> lines) {
        Map<String, List<String>> locationInstructions = new HashMap<>();
        lines.map(line -> {
                    var matcher = LOCATION_INSTRUCTIONS_PATTERN.matcher(line);
                    matcher.find();
                    return matcher;
                })
                .forEach(matcher -> {
                    var location = matcher.group("location");
                    var instructions = matcher.group("instructions");
                    locationInstructions.computeIfAbsent(location, k -> new ArrayList<>()).add(instructions);

                    var fromMatcher = FROM_PATTERN.matcher(instructions);
                    var betweenMatcher = BETWEEN_PATTERN.matcher(instructions);
                    if (fromMatcher.find()) {
                        var x = Integer.parseInt(fromMatcher.group("x"));
                        var y = Integer.parseInt(fromMatcher.group("y"));
                        var locationName = fromMatcher.group("location");
                        var additionalInstruction = -x + "," + -y + " from " + location;
                        locationInstructions.computeIfAbsent(locationName, k -> new ArrayList<>()).add(additionalInstruction);
                    } else if (betweenMatcher.find()) {
                        var location1Name = betweenMatcher.group("location1");
                        var location2Name = betweenMatcher.group("location2");
                    }
                });

        Map<String, Map.Entry<Integer, Integer>> locationCoordinates = new HashMap<>();
        var xCoordinates = findLocationCoordinates(locationInstructions, locationCoordinates, "X").orElseThrow();
        return xCoordinates.getKey() + "," + xCoordinates.getValue();
    }
}

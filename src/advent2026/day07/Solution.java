package src.advent2026.day07;

import src.PuzzleSolver;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<String, String> {
    private static final Pattern LOCATION_INSTRUCTIONS_PATTERN = Pattern.compile("(?<name>\\p{Upper}+) is (?<location>\\p{Print}+)");
    private static final Pattern AT_PATTERN = Pattern.compile("at (?<x>\\d+),(?<y>\\d+)");
    private static final Pattern FROM_PATTERN = Pattern.compile("(?<x>\\+?-?\\d+),(?<y>\\+?-?\\d+) from (?<name>\\p{Upper}+)");
    private static final Pattern BETWEEN_PATTERN = Pattern.compile("between (?<name1>\\p{Upper}+) and (?<name2>\\p{Upper}+)");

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
                .collect(Collectors.toMap(
                        matcher -> matcher.group("name"),
                        matcher -> matcher.group("location"),
                        (a, b) -> a
                ));

        Map<String, Map.Entry<Integer, Integer>> locationCoordinates = new HashMap<>();
        var shovelCoordinates = findLocationCoordinates(locationInstructions, locationCoordinates, "SHOVEL");
        return shovelCoordinates.getKey() + "," + shovelCoordinates.getValue();
    }

    private static Map.Entry<Integer, Integer> findLocationCoordinates(
            Map<String, String> locationInstructions,
            Map<String, Map.Entry<Integer, Integer>> locationCoordinates,
            String location
    ) {
        var coordinates = locationCoordinates.get(location);
        if (coordinates != null) {
            return coordinates;
        }

        var instructions = locationInstructions.get(location);
        var atMatcher = AT_PATTERN.matcher(instructions);
        var fromMatcher = FROM_PATTERN.matcher(instructions);
        var betweenMatcher = BETWEEN_PATTERN.matcher(instructions);
        if (atMatcher.find()) {
            coordinates = Map.entry(Integer.parseInt(atMatcher.group("x")), Integer.parseInt(atMatcher.group("y")));
        } else if (fromMatcher.find()) {
            var x = Integer.parseInt(fromMatcher.group("x"));
            var y = Integer.parseInt(fromMatcher.group("y"));
            var from = findLocationCoordinates(locationInstructions, locationCoordinates, fromMatcher.group("name"));
            coordinates = Map.entry(from.getKey() + x, from.getValue() + y);
        } else if (betweenMatcher.find()) {
            var location1 = findLocationCoordinates(locationInstructions, locationCoordinates, betweenMatcher.group("name1"));
            var location2 = findLocationCoordinates(locationInstructions, locationCoordinates, betweenMatcher.group("name2"));
            coordinates = Map.entry((location1.getKey() + location2.getKey()) / 2, (location1.getValue() + location2.getValue()) / 2);
        } else {
            throw new UnsupportedOperationException("Unexpected instruction: " + instructions);
        }

        locationCoordinates.put(location, coordinates);
        return coordinates;
    }

    @Override
    public String solvePartTwo(Stream<String> lines) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

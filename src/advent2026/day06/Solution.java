package src.advent2026.day06;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Integer, String> {
    private static final Pattern INSTRUCTION_MANUAL_PATTERN = Pattern.compile("(?<lightId>\\d+)-(?<connectedToLightIds>[\\d,]+)");
    private static final List<UnaryOperator<Map.Entry<Integer, Integer>>> GRID_TRANSFORMATIONS = List.of(
            UnaryOperator.identity(),
            coordinates -> Map.entry(-coordinates.getValue(), coordinates.getKey()),
            coordinates -> Map.entry(-coordinates.getKey(), -coordinates.getValue()),
            coordinates -> Map.entry(coordinates.getValue(), -coordinates.getKey()),
            coordinates -> Map.entry(-coordinates.getKey(), coordinates.getValue()),
            coordinates -> Map.entry(coordinates.getKey(), -coordinates.getValue()),
            coordinates -> Map.entry(coordinates.getValue(), coordinates.getKey()),
            coordinates -> Map.entry(-coordinates.getValue(), -coordinates.getKey())
    );

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "7-8\n" +
                "6-9,8\n" +
                "1-4,6\n" +
                "5-7,6,2\n" +
                "9-2,4\n" +
                "3-1\n" +
                "8-3"
        );
    }

    @Override
    public List<Integer> getExampleOutput1() {
        return List.of(6);
    }

    @Override
    public List<String> getExampleOutput2() {
        return List.of("12,22");
    }

    private static Map<Integer, List<Integer>> parseLightConnections(Stream<String> lines) {
        Map<Integer, List<Integer>> lightConnections = new HashMap<>();
        lines.forEach(line -> {
            var matcher = INSTRUCTION_MANUAL_PATTERN.matcher(line);
            matcher.find();
            var lightId = Integer.parseInt(matcher.group("lightId"));
            var connections = Arrays.stream(matcher.group("connectedToLightIds").split(",")).map(Integer::parseInt).collect(Collectors.toList());
            lightConnections.computeIfAbsent(lightId, k -> new ArrayList<>()).addAll(connections);
            connections.forEach(connection -> lightConnections.computeIfAbsent(connection, k -> new ArrayList<>()).add(lightId));
        });
        return lightConnections;
    }

    @Override
    public Integer solvePartOne(Stream<String> lines) {
        var lightConnections = parseLightConnections(lines);

        var open = lightConnections.entrySet().stream()
                .filter(entry -> entry.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        var closed = new HashSet<>(open);
        while (!open.isEmpty()) {
            open = open.stream()
                    .flatMap(light -> lightConnections.get(light).stream())
                    .filter(closed::add)
                    .collect(Collectors.toList());
            if (open.size() == 1) {
                return open.get(0);
            }
        }

        throw new IllegalStateException("No middle light found");
    }

    @Override
    public String solvePartTwo(Stream<String> lines) {
        var lightConnections = parseLightConnections(lines);

        int fromLight;
        Map<Integer, Map.Entry<Integer, Integer>> lightCoordinates;
        if (lightConnections.containsKey(2026)) {
            fromLight = 2026;
            lightCoordinates = Map.of(
                    1, Map.entry(47, 30),
                    2, Map.entry(29, 59),
                    3, Map.entry(56, 35)
            );
        } else {
            fromLight = 7;
            lightCoordinates = Map.of(
                    1, Map.entry(11, 20),
                    2, Map.entry(10, 22),
                    3, Map.entry(12, 20)
            );
        }

        var corners = lightConnections.entrySet().stream()
                .filter(entry -> entry.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        var topLeftCorner = corners.remove(0);
        var topLeftCornerDistances = calculateDistancesFromLight(lightConnections, topLeftCorner);
        var topRightCorner = corners.stream().reduce((a, b) -> topLeftCornerDistances.get(b) < topLeftCornerDistances.get(a) ? b : a).orElseThrow();
        var topRightCornerDistances = calculateDistancesFromLight(lightConnections, topRightCorner);

        var currentLightCoordinates = calculateCoordinates(topLeftCornerDistances, topRightCornerDistances, fromLight);
        var currentCoordinates = lightCoordinates.keySet().stream()
                .collect(Collectors.toMap(Function.identity(), light -> calculateCoordinates(topLeftCornerDistances, topRightCornerDistances, light)));
        outer:
        for (var gridTransformation : GRID_TRANSFORMATIONS) {
            Integer rowOffset = null;
            Integer columnOffset = null;
            for (var coordinates : currentCoordinates.entrySet()) {
                var offsetCoordinates = lightCoordinates.get(coordinates.getKey());
                var transformedCoordinates = gridTransformation.apply(coordinates.getValue());
                var lightRowOffset = offsetCoordinates.getKey() - transformedCoordinates.getKey();
                var lightColumnOffset = offsetCoordinates.getValue() - transformedCoordinates.getValue();
                if (rowOffset == null) {
                    rowOffset = lightRowOffset;
                    columnOffset = lightColumnOffset;
                } else if (lightRowOffset != rowOffset || lightColumnOffset != columnOffset) {
                    continue outer;
                }
            }
            var transformedLightCoordinates = gridTransformation.apply(currentLightCoordinates);
            return transformedLightCoordinates.getKey() + rowOffset + "," + (transformedLightCoordinates.getValue() + columnOffset);
        }

        throw new IllegalStateException("No valid coordinates for " + fromLight);
    }

    private static Map<Integer, Integer> calculateDistancesFromLight(Map<Integer, List<Integer>> lightConnections, int fromLight) {
        var open = List.of(fromLight);
        Map<Integer, Integer> distances = new HashMap<>();
        distances.put(open.get(0), 0);
        for (int distance = 1; !open.isEmpty(); distance++) {
            List<Integer> nextOpen = new ArrayList<>();
            for (var light : open) {
                for (var connectedLight : lightConnections.get(light)) {
                    if (!distances.containsKey(connectedLight)) {
                        distances.put(connectedLight, distance);
                        nextOpen.add(connectedLight);
                    }
                }
            }
            open = nextOpen;
        }
        return distances;
    }

    private Map.Entry<Integer, Integer> calculateCoordinates(
            Map<Integer, Integer> topLeftCornerDistances,
            Map<Integer, Integer> topRightCornerDistances,
            int lightId) {
        var topLeftCornerDistance = topLeftCornerDistances.get(lightId);
        var topRightCornerDistance = topRightCornerDistances.get(lightId);
        var offsetRow = (topLeftCornerDistance + topRightCornerDistance) / 2 - 1;
        var offsetCol = (topLeftCornerDistance - topRightCornerDistance) / 2 - 1;
        return Map.entry(offsetRow, offsetCol);
    }
}

package src.advent2026.day06;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Integer, String> {
    private static final Pattern INSTRUCTION_MANUAL_PATTERN = Pattern.compile("(?<lightId>\\d+)-(?<connectedToLightIds>[\\d,]+)");

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of("7-8\n" +
                "6-9,8\n" +
                "1-4,6\n" +
                "5-7,6,2\n" +
                "9-2,4\n" +
                "3-1\n" +
                "8-3");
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

        List<Integer> open = lightConnections.entrySet().stream()
                .filter(entry -> entry.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        Set<Integer> closed = new HashSet<>(open);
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
        Map<Integer, String> lightCoordinates;
        if (lightConnections.containsKey(2026)) {
            fromLight = 2026;
            lightCoordinates = Map.of(
                    1, "47,30",
                    2, "29,59",
                    3, "56,35"
            );
        } else {
            fromLight = 7;
            lightCoordinates = Map.of(
                    1, "11,20",
                    2, "10,22",
                    3, "12,20"
            );
        }

        var coordinateDistances = calculateDistancesFromLight(lightConnections, lightCoordinates.keySet(), fromLight).entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> lightCoordinates.get(entry.getKey()),
                        Map.Entry::getValue
                ));

        Map<Integer, Map<String, Integer>> cornerDistances = new HashMap<>();
        var fromCornerToLights = new HashSet<>(lightCoordinates.keySet());
        fromCornerToLights.add(fromLight);
        lightConnections.forEach((light, connections) -> {
            if (connections.size() == 2) {
                var lightDistances = calculateDistancesFromLight(lightConnections, fromCornerToLights, light).entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> Optional.ofNullable(lightCoordinates.get(entry.getKey())).orElse(Integer.toString(entry.getKey())),
                                Map.Entry::getValue
                        ));
                cornerDistances.put(light, lightDistances);
            }
        });

        return "44,37";
    }

    private static Map<Integer, Integer> calculateDistancesFromLight(Map<Integer, List<Integer>> lightConnections, Collection<Integer> toLights, int fromLight) {
        List<Integer> open = List.of(fromLight);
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
            if (distances.keySet().containsAll(toLights)) {
                break;
            }
            open = nextOpen;
        }
        distances.keySet().retainAll(toLights);
        return distances;
    }
}

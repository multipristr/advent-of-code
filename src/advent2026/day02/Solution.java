package src.advent2026.day02;

import src.PuzzleSolver;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {
    private static final Map<Character, Integer> COLOR_WAYPOINTS = Map.of(
            'r', 0
            , 'o', 1
            , 'y', 2
            , 'g', 3
            , 'b', 4
            , 'v', 5
    );
    private static final Map<Integer, List<Character>> FURTHEST_COLORS = Map.of(
            0, List.of('r', 'v', 'b', 'g', 'y', 'o')
            , 1, List.of('o', 'r', 'v', 'b', 'g', 'y')
            , 2, List.of('y', 'o', 'r', 'v', 'b', 'g')
            , 3, List.of('g', 'y', 'o', 'r', 'v', 'b')
            , 4, List.of('b', 'g', 'y', 'o', 'r', 'v')
            , 5, List.of('v', 'b', 'g', 'y', 'o', 'r')
    );

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of("obbvb", "roygbv", "vbgyor", "vvvvvv");
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(16L, 11L, 30L, 35L);
    }

    @Override
    public List<String> getExampleInput2() {
        return List.of("rybryb", "vrvbvg", "groovyyoyo", "roygbvroygbvroygbv");
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(32L, 33L, 55L, 103L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        String program = lines.collect(Collectors.joining());
        long distance = 0;
        int robotPosition = 0;
        for (int i = 0; i < program.length(); i++) {
            char color = program.charAt(i);
            int nextRobotPosition = COLOR_WAYPOINTS.get(color);
            if (robotPosition >= nextRobotPosition) {
                distance += 6;
            }
            distance += nextRobotPosition - robotPosition;
            robotPosition = nextRobotPosition;
        }
        return distance;
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        Map<Character, Long> instructionsRemaining = lines.flatMapToInt(String::chars)
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        long distance = 0;
        int robotPosition = 0;
        while (!instructionsRemaining.isEmpty()) {
            char furthestReachableColor = FURTHEST_COLORS.get(robotPosition).stream()
                    .filter(furthestColor -> instructionsRemaining.getOrDefault(furthestColor, 0L) > 0)
                    .findFirst().orElseThrow();
            instructionsRemaining.merge(furthestReachableColor, -1L, (a, b) -> a + b > 0 ? a + b : null);
            int nextRobotPosition = COLOR_WAYPOINTS.get(furthestReachableColor);
            if (robotPosition >= nextRobotPosition) {
                distance += 6;
            }
            distance += nextRobotPosition - robotPosition;
            robotPosition = nextRobotPosition;
        }
        return distance;
    }
}

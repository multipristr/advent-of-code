package src.advent2026.day02;

import src.PuzzleSolver;

import java.util.List;
import java.util.Map;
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
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

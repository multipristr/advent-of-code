package src.advent2026.day01;

import src.PuzzleSolver;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "57\n" +
                "57\n" +
                "55\n" +
                "57\n" +
                "76\n" +
                "78\n" +
                "57\n" +
                "45\n" +
                "43\n" +
                "78\n" +
                "43\n" +
                "76\n" +
                "43\n" +
                "78\n" +
                "57\n" +
                "45\n" +
                "57\n" +
                "76\n" +
                "43\n" +
                "43\n" +
                "76"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(186276L);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(193050L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        return solve(lines, Map.Entry.<Long, Long>comparingByValue().reversed());
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        return solve(lines, Map.Entry.comparingByValue());
    }

    private long solve(Stream<String> lines, Comparator<Map.Entry<Long, Long>> comparator) {
        var idCounts = lines.collect(Collectors.groupingBy(Long::parseLong, Collectors.counting()));
        return idCounts.entrySet().stream()
                .sorted(comparator)
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, (a, b) -> a * b);
    }
}

package src.advent2026.day08;

import src.PuzzleSolver;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<String, String> {
    private static final Pattern SEED_PARAMETERS_PATTERN = Pattern.compile(
            "Seed: (?<seed>\\p{Lower}+)" +
            "Password start: (?<passwordStart>\\d+)" +
            "Password length: (?<passwordLength>\\d+)"
    );

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "Seed: abcde\n" +
                "Password start: 60\n" +
                "Password length: 8"
        );
    }

    @Override
    public List<String> getExampleOutput1() {
        return List.of("dceacbed");
    }

    @Override
    public List<String> getExampleOutput2() {
        return List.of("edebcaac");
    }

    @Override
    public String solvePartOne(Stream<String> lines) {
        return solve(lines, 0);
    }

    @Override
    public String solvePartTwo(Stream<String> lines) {
        return solve(lines, 100_000_000_000_000L);
    }

    private String solve(Stream<String> lines, long passwordStartOffset) {
        var matcher = SEED_PARAMETERS_PATTERN.matcher(lines.collect(Collectors.joining()));
        matcher.find();
        var seed = matcher.group("seed");
        var passwordStart = Integer.parseUnsignedInt(matcher.group("passwordStart")) + passwordStartOffset;
        var passwordLength = Integer.parseUnsignedInt(matcher.group("passwordLength"));

        var requiredLength = passwordLength + passwordStart;
        var extendedSeed = new StringBuilder(seed);
        long extendedLength = extendedSeed.length();
        for (int step = 1; ; step++) {
            var copyLetters = extendedSeed.substring(0, step);
            extendedSeed.delete(0, 1).append(new StringBuilder(copyLetters).reverse());
            extendedLength += copyLetters.length();
            if (extendedLength >= requiredLength) {
                int to = Math.toIntExact(extendedSeed.length() + requiredLength - extendedLength - 1);
                return extendedSeed.substring(to - passwordLength, to);
            }
        }
    }
}

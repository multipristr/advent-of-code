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
        return solve(lines, 100000000000000L);
    }

    private String solve(Stream<String> lines, long passwordStartOffset) {
        var matcher = SEED_PARAMETERS_PATTERN.matcher(lines.collect(Collectors.joining()));
        matcher.find();
        var seed = matcher.group("seed");
        var passwordStart = Integer.parseUnsignedInt(matcher.group("passwordStart")) - 1;
        var passwordLength = Integer.parseUnsignedInt(matcher.group("passwordLength"));

        var extendedSeed = new char[passwordStart + passwordLength];
        var end = 0;
        for (; end < seed.length(); end++) {
            extendedSeed[end] = seed.charAt(end);
        }
        for (int step = 1; ; step++) {
            for (int nLetters = 0; nLetters < step; nLetters++) {
                var start = 2 * step - 2 - nLetters;
                extendedSeed[end++] = extendedSeed[start];
                if (end >= extendedSeed.length) {
                    return new String(extendedSeed, passwordStart, passwordLength);
                }
            }
        }
    }
}

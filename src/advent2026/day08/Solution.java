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
        long passwordStart = Integer.parseInt(matcher.group("passwordStart")) + passwordStartOffset - 1; // -1 because index
        int passwordLength = Integer.parseInt(matcher.group("passwordLength"));

        StringBuilder password = new StringBuilder(passwordLength);
        for (int passwordLetter = 0; passwordLetter < passwordLength; passwordLetter++) {
            password.append(computePasswordLetter(seed, passwordStart + passwordLetter));
        }
        return password.toString();
    }

    private char computePasswordLetter(String seed, long letterPosition) {
        while (letterPosition >= seed.length()) {
            long length = seed.length();
            long lastStep = 0;
            while (length <= letterPosition) { // = because length is index + 1
                ++lastStep;
                length += lastStep;
            }

            var preStepLength = length - lastStep;
            var stepPosition = letterPosition - preStepLength;
            var preReversePosition = lastStep - stepPosition - 1; // index so -1
            letterPosition = (lastStep - 1) + preReversePosition;
        }
        return seed.charAt((int) letterPosition);
    }
}

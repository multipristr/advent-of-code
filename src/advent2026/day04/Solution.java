package src.advent2026.day04;

import src.PuzzleSolver;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "rgbrgbrgbr"
                ,
                "?rv"
                ,
                "o??v???y"
                ,
                "??bg?v??"
                ,
                "??b?????"
                ,
                "???"
                ,
                "rgbrgbrgbr\n" +
                "?rv\n" +
                "o??v???y\n" +
                "??bg?v??\n" +
                "??b?????\n" +
                "???"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(3L, 2L, 5L, 4L, 1L, 1L, 16L);
    }

    @Override
    public List<String> getExampleInput2() {
        return List.of(
                "rro??\n" +
                "?g\n" +
                "?g???\n" +
                "??r?????\n" +
                "??g?\n" +
                "??\n" +
                "yy?v?o\n" +
                "???v\n" +
                "b?g??\n" +
                "?y??v?or\n" +
                "????r?o\n" +
                "??\n" +
                "?????\n" +
                "?r??v?r"
        );
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(16L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        return lines.mapToLong(this::findMinimumInstructions).sum();
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        var longBarcode = lines.collect(Collectors.joining());
        return findMinimumInstructions(longBarcode);
    }

    private long findMinimumInstructions(String barcode) {
        for (int instructionsLength = 1; instructionsLength < barcode.length(); instructionsLength++) {
            if (isRepeatingInBarcode(barcode, instructionsLength)) {
                return instructionsLength;
            }
        }
        return barcode.length();
    }

    private static boolean isRepeatingInBarcode(String barcode, int instructionsLength) {
        var instructions = new char[instructionsLength];

        for (int i = 0; i < barcode.length(); i++) {
            var color = barcode.charAt(i);
            if (color == '?') {
                continue;
            }

            var instructionsPosition = i % instructionsLength;
            if (instructions[instructionsPosition] == Character.MIN_VALUE) {
                instructions[instructionsPosition] = color;
            } else if (instructions[instructionsPosition] != color) {
                return false;
            }
        }

        return true;
    }
}

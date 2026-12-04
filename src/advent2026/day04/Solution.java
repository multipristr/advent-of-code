package src.advent2026.day04;

import src.PuzzleSolver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {
    private static final char[] COLORS = {'r', 'o', 'y', 'g', 'b', 'v'};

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
        return lines.parallel()
                .mapToLong(line -> {
                    Map<Character, Integer> letterCounts = new HashMap<>(line.length());
                    for (int i = 0; i < line.length(); i++) {
                        letterCounts.merge(line.charAt(i), 1, Integer::sum);
                    }
                    if (letterCounts.size() == 1 || letterCounts.size() == 2 && letterCounts.containsKey('?')) {
                        return 1L;
                    }

                    Collection<String> barcodes = new ArrayList<>();
                    generateAllPossibleBarcodes(barcodes, 0, line);
                    return barcodes.stream()
                            .mapToLong(barcode -> findMinimumInstructions(barcode).length())
                            .min().orElseThrow();
                })
                .sum();
    }

    private void generateAllPossibleBarcodes(Collection<String> barcodes, int fromIndex, String barcode) {
        var replacementIndex = barcode.indexOf("?", fromIndex);
        if (replacementIndex < 0) {
            barcodes.add(barcode);
            return;
        }

        for (char color : COLORS) {
            var newBarcode = barcode.substring(0, replacementIndex) + color + barcode.substring(replacementIndex + 1);
            generateAllPossibleBarcodes(barcodes, replacementIndex + 1, newBarcode);
        }
    }

    private static String findMinimumInstructions(String barcode) {
        int n = barcode.length();
        for (int len = 1; len <= n; len++) {
            boolean matches = true;
            for (int i = len; i < n; i++) {
                if (barcode.charAt(i) != barcode.charAt(i % len)) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                return barcode.substring(0, len);
            }
        }
        return barcode;
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        String originalBarcode = lines.collect(Collectors.joining());
        Collection<String> barcodes = new ArrayList<>();
        generateAllPossibleBarcodes(barcodes, 0, originalBarcode);
        return barcodes.parallelStream()
                .mapToLong(barcode -> findMinimumInstructions(barcode).length())
                .min().orElseThrow();
    }
}

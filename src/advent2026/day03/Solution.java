package src.advent2026.day03;

import src.PuzzleSolver;

import java.util.List;
import java.util.stream.Stream;

public class Solution extends PuzzleSolver<Long, Long> {

    public static void main(String[] args) {
        new Solution().run();
    }

    @Override
    public List<String> getExampleInput1() {
        return List.of(
                "#...#\n" +
                ".....\n" +
                ".....\n" +
                ".....\n" +
                "#...#"
                ,
                ".#..#\n" +
                ".....\n" +
                ".....\n" +
                ".#..#\n" +
                "....."
                ,
                ".....\n" +
                ".....\n" +
                ".##..\n" +
                ".##..\n" +
                "....."
                ,
                "#.###\n" +
                ".##.#\n" +
                "##.##\n" +
                ".#.#.\n" +
                ".##.#"
                ,
                "#..#\n" +
                ".##.\n" +
                ".##.\n" +
                "#..#"
                ,
                "#...#\n" +
                ".....\n" +
                "..#.#\n" +
                ".....\n" +
                "#.#.#"
                ,
                "#...#..\n" +
                ".......\n" +
                "..#...#\n" +
                ".......\n" +
                "#...#..\n" +
                ".......\n" +
                "..#...#"
                ,
                ".##..\n" +
                ".##.#\n" +
                ".....\n" +
                "#.##.\n" +
                "..##."
                ,
                "#.#.#\n" +
                ".....\n" +
                "#.#.#\n" +
                ".....\n" +
                "#.#.#"
                ,
                "#####\n" +
                "#####\n" +
                "#####\n" +
                "#####\n" +
                "#####"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(1L, 1L, 1L, 1L, 2L, 2L, 2L, 2L, 5L, 30L);
    }

    @Override
    public List<String> getExampleInput2() {
        return List.of(
                "#...#\n" +
                ".....\n" +
                ".....\n" +
                ".....\n" +
                "#...#"
                ,
                ".#...\n" +
                "....#\n" +
                ".....\n" +
                "#....\n" +
                "...#."
                ,
                "..#..\n" +
                ".....\n" +
                "#...#\n" +
                ".....\n" +
                "..#.."
                ,
                "....#..\n" +
                ".......\n" +
                "#......\n" +
                ".......\n" +
                "......#\n" +
                ".......\n" +
                "..#...."
                ,
                "#..#..#\n" +
                ".......\n" +
                ".......\n" +
                "#..#..#\n" +
                ".......\n" +
                ".......\n" +
                "#..#..#"
                ,
                "..#....\n" +
                "....#..\n" +
                ".#....#\n" +
                "...#...\n" +
                "#....#.\n" +
                "..#....\n" +
                "....#.."
                ,
                "#.###\n" +
                ".##.#\n" +
                "##.##\n" +
                ".#.#.\n" +
                ".##.#"
                ,
                "#######\n" +
                "#######\n" +
                "#######\n" +
                "#######\n" +
                "#######\n" +
                "#######\n" +
                "#######"
        );
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of(1L, 1L, 1L, 1L, 6L, 6L, 5L, 196L);
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var map = lines.map(String::toCharArray).toArray(char[][]::new);

        long squareCount = 0;
        for (int row = 0; row < map.length; row++) {
            var mapRow = map[row];
            for (int column1 = 0; column1 < mapRow.length; column1++) {
                if (mapRow[column1] != '#') {
                    continue;
                }
                for (int column2 = column1 + 1; column2 < mapRow.length; column2++) {
                    if (mapRow[column2] != '#') {
                        continue;
                    }
                    var bottomSquareRow = row + column2 - column1;
                    if (bottomSquareRow < map.length) {
                        var bottomMapRow = map[bottomSquareRow];
                        if (bottomMapRow[column1] == '#' && bottomMapRow[column2] == '#') {
                            ++squareCount;
                        }
                    }
                }
            }
        }
        return squareCount;
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        var map = lines.map(String::toCharArray).toArray(char[][]::new);

        long squareCount = 0;
        for (int row1 = 0; row1 < map.length; row1++) {
            var mapRow1 = map[row1];
            for (int column1 = 0; column1 < mapRow1.length; column1++) {
                if (mapRow1[column1] != '#') {
                    continue;
                }
                for (int row2 = row1; row2 < map.length; row2++) {
                    var mapRow2 = map[row2];
                    for (int column2 = column1 + 1; column2 < mapRow2.length; column2++) {
                        if (mapRow2[column2] != '#') {
                            continue;
                        }

                        var rowDifference = row2 - row1;
                        var columnDifference = column2 - column1;
                        if (isTreeAt(map, row1, rowDifference, column1, columnDifference)
                                && isTreeAt(map, row2, rowDifference, column2, columnDifference)) {
                            ++squareCount;
                        }
                    }
                }
            }
        }
        return squareCount;
    }

    private static boolean isTreeAt(char[][] map, int row, int rowDifference, int column, int columnDifference) {
        var cornerRow = row + columnDifference;
        if (cornerRow >= map.length) {
            return false;
        }
        var cornerColumn = column - rowDifference;
        if (cornerColumn < 0) {
            return false;
        }
        return map[cornerRow][cornerColumn] == '#';
    }
}

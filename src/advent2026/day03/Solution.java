package src.advent2026.day03;

import src.PuzzleSolver;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
        var map = lines.map(String::toCharArray)
                .toArray(char[][]::new);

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
                    int bottomSquareRow = row + column2 - column1;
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
        var lineCounter = new AtomicInteger(0);
        var treeIndices = lines.collect(Collectors.toMap(
                line -> lineCounter.getAndIncrement(),
                line -> IntStream.range(0, line.length())
                        .filter(i -> line.charAt(i) == '#')
                        .boxed()
                        .collect(Collectors.toCollection(TreeSet::new)),
                (v1, v2) -> { throw new IllegalStateException("Duplicate key (attempted merging values " + v1 + " +  and " + v2 + ')'); },
                TreeMap::new
        ));

        long squareCount = 0;
        for (var rowIndices1 : treeIndices.entrySet()) {
            var row1 = rowIndices1.getKey();
            for (var column1 : rowIndices1.getValue()) {
                for (var rowIndices2 : treeIndices.tailMap(row1).entrySet()) {
                    var row2 = rowIndices2.getKey();
                    var rowDifference = row2 - row1;
                    for (var column2 : rowIndices2.getValue().tailSet(column1, false)) {
                        var columnDifference = column2 - column1;
                        if (isTreeAt(treeIndices, rowDifference, columnDifference, row1, column1)
                                && isTreeAt(treeIndices, rowDifference, columnDifference, row2, column2)) {
                            ++squareCount;
                        }
                    }
                }
            }
        }
        return squareCount;
    }

    private static boolean isTreeAt(Map<Integer, ? extends Collection<Integer>> treeIndices, int rowDifference, int columnDifference, int row, int column) {
        var cornerRow = row + columnDifference;
        var rowIndices = treeIndices.get(cornerRow);
        if (rowIndices == null) {
            return false;
        }
        var cornerColumn = column - rowDifference;
        return rowIndices.contains(cornerColumn);
    }
}

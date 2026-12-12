package src.advent2026.day12;

import src.PuzzleSolver;

import java.util.Arrays;
import java.util.HashMap;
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
                "Room \"T\":\n" +
                "\n" +
                "92tt9\n" +
                "2929t\n" +
                "TTt2T\n" +
                "ttt29\n" +
                "99t9t\n" +
                "\n" +
                "##.##\n" +
                "##..#\n" +
                "..#..\n" +
                "#...#\n" +
                "##.##\n" +
                "\n" +
                "\n" +
                "Room \"t\":\n" +
                "\n" +
                "t9tt9\n" +
                "9t2tt\n" +
                "t9t9t\n" +
                "tt22t\n" +
                "9tt29\n" +
                "\n" +
                "##.##\n" +
                "##..#\n" +
                "..#..\n" +
                "#..##\n" +
                "##.##\n" +
                "\n" +
                "\n" +
                "Room \"9\":\n" +
                "\n" +
                "92229\n" +
                "ttt9t\n" +
                "t2ttt\n" +
                "t9t29\n" +
                "9tt9t\n" +
                "\n" +
                "##.##\n" +
                "###.#\n" +
                "..#..\n" +
                "#.###\n" +
                "##.##\n" +
                "\n" +
                "\n" +
                "Room \"2\":\n" +
                "\n" +
                "92299\n" +
                "222t2\n" +
                "222t2\n" +
                "9t222\n" +
                "29229\n" +
                "\n" +
                "##.##\n" +
                "#..##\n" +
                "..#..\n" +
                "##..#\n" +
                "##.##"
        );
    }

    @Override
    public List<Long> getExampleOutput1() {
        return List.of(19472200L);
    }

    @Override
    public List<Long> getExampleOutput2() {
        return List.of();
    }

    @Override
    public Long solvePartOne(Stream<String> lines) {
        var workshopSchematic = lines.collect(Collectors.joining("\n")).split("\\R{2}");
        Map<Character, Room> rooms = new HashMap<>(workshopSchematic.length / 3);
        for (int group = 0; group < workshopSchematic.length; group += 3) {
            var nameLine = workshopSchematic[group];
            var roomName = nameLine.charAt(nameLine.indexOf('"') + 1);
            var room = rooms.computeIfAbsent(roomName, Room::new);

            var recursiveModeLines = workshopSchematic[group + 1].split("\\R");
            room.recursiveMode = Arrays.stream(recursiveModeLines)
                    .map(line -> line.chars().mapToObj(c -> new Room((char) c)).toArray(Room[]::new))
                    .toArray(Room[][]::new);

            var mundaneModeLines = workshopSchematic[group + 2].split("\\R");
            room.mundaneMode = Arrays.stream(mundaneModeLines).map(String::toCharArray).toArray(char[][]::new);
        }

        // T = [9, 2], 9 = [2, 9], 2 = [9, 2]
        // 92
        // 2 [T-00, 9-00] 9 [T-00, 9-01] 9 [T-01, 2-00] 2 [T-01, 2-01]
        // 9 [T-00, 9-00, 2-00] 2 [T-00, 9-00, 2-01] 2 [T-00, 9-01, 9-00] 9 [T-00, 9-01, 9-01] 2 [T-01, 2-00, 9-00] 9 [T-01, 2-00, 9-01] 9 [T-01, 2-01, 2-00] 2 [T-01, 2-01, 2-01]
        // 9[0, 0] 9[0, 1] 2[0, 0] 2[0, 1] ...

        // 3 % s = 1
        // (3 / s) % s
        // (1 / s) % s

        throw new UnsupportedOperationException("Not yet implemented");
    }

    private static char computeLetterAt(Map<Character, Room> rooms, int roomSize, long row, long column) {
        var roomIndices = new int[2][10];
        for (byte i = 9; i >= 0; --i) {
            roomIndices[0][i] = (int) (row % roomSize);
            roomIndices[1][i] = (int) (column % roomSize);
            row /= roomSize;
            column /= roomSize;
        }
        var roomName = rooms.get('T');
        for (byte i = 0; i < 9; i++) {
            var recursiveMode = rooms.get(roomName.name).recursiveMode;
            var r = roomIndices[0][i];
            var c = roomIndices[1][i];
            roomName = recursiveMode[r][c];
        }
        var mundaneMode = rooms.get(roomName.name).mundaneMode;
        var r = roomIndices[0][9];
        var c = roomIndices[1][9];
        return mundaneMode[r][c];
    }

    private static final class Room {
        private final char name;
        private Room[][] recursiveMode;
        private char[][] mundaneMode;

        private Room(char name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return String.valueOf(name);
        }
    }

    @Override
    public Long solvePartTwo(Stream<String> lines) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}

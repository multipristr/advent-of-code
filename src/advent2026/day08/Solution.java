package src.advent2026.day08;

import src.PuzzleSolver;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;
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
    public String solvePartOne(Stream<String> lines) throws IOException {
        return solve(lines, 0);
    }

    @Override
    public String solvePartTwo(Stream<String> lines) throws IOException {
        return solve(lines, 100_000_000_000_000L);
    }

    private String solve(Stream<String> lines, long passwordStartOffset) throws IOException {
        var matcher = SEED_PARAMETERS_PATTERN.matcher(lines.collect(Collectors.joining()));
        matcher.find();
        var seed = matcher.group("seed");
        long passwordStart = Integer.parseInt(matcher.group("passwordStart")) + passwordStartOffset;
        int passwordLength = Integer.parseInt(matcher.group("passwordLength"));

        long requiredLength = passwordLength + passwordStart;
        try (FileChannel channel = FileChannel.open(
                Paths.get("password-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId() + ".txt").toAbsolutePath(),
                StandardOpenOption.READ,
                StandardOpenOption.WRITE,
                StandardOpenOption.CREATE
        )) {
            channel.write(ByteBuffer.wrap(seed.getBytes(StandardCharsets.US_ASCII)));
            for (int step = 1; ; step++) {
                var password = writeAndRead(channel, requiredLength, passwordLength, step);
                if (password.isPresent()) {
                    return password.get();
                }
            }
        }
    }

    private Optional<String> writeAndRead(FileChannel channel, long requiredLength, int passwordLength, int step) throws IOException {
        var startOffset = step - 1;

        // 1. Get first N letters from the string
        ByteBuffer frontBuffer = ByteBuffer.allocate(step);
        channel.read(frontBuffer, startOffset);
        byte[] firstNBytes = frontBuffer.array();

        // 3. Reverse the previously read N letters and add them to the end
        reverseArray(firstNBytes);
        ByteBuffer appendBuffer = ByteBuffer.wrap(firstNBytes);
        channel.write(appendBuffer, channel.size());

        // 4. If the string is at least S + L long, return the part from S to S + L
        if (channel.size() % 1_000_000 == 0) {
            System.out.println(channel.size());
        }
        if (channel.size() >= requiredLength) {
            ByteBuffer sliceBuffer = ByteBuffer.allocate(passwordLength);
            channel.read(sliceBuffer, requiredLength - passwordLength - 1);
            return Optional.of(new String(sliceBuffer.array(), StandardCharsets.US_ASCII));
        }
        return Optional.empty();
    }

    private void reverseArray(byte[] array) {
        int left = 0;
        int right = array.length - 1;
        while (left < right) {
            byte temp = array[left];
            array[left++] = array[right];
            array[right--] = temp;
        }
    }
}

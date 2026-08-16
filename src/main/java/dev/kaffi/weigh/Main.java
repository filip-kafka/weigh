package dev.kaffi.weigh;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    public static List<Path> walk(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile).toList();
        }
    }

    private static long sizeOf(Path file) {
        try {
            return Files.size(file);
        } catch (IOException e) {
            throw new WeighException("Failed to get size of file: " + file, e);
        }
    }

    private static Map<Long, List<Path>> groupBySize(List<Path> files) {
        return files.stream()
                .collect(Collectors.groupingBy(Main::sizeOf));
    }

    private static Map<FileFingerprint, List<Path>> findDuplicates(Map<Long, List<Path>> candidates) {
        HashMap<FileFingerprint, List<Path>> output = new HashMap<>();

        for (var candidate : candidates.entrySet()) {
            var value = candidate.getValue();
            var size = candidate.getKey();
            if (value.size() > 1) {
                for (var file : value) {
                    output.computeIfAbsent(
                            Fingerprinter.fingerprint(file, size),
                            k -> new ArrayList<>()
                    ).add(file);
                }
            }
        }

        return output.entrySet().stream()
                .filter(e -> e.getValue().size() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    static void main(String[] args) throws IOException{
        var grouped = groupBySize(walk(Path.of(args[0])));
        var duplicates = findDuplicates(grouped);

        for (var entry : duplicates.entrySet()) {
            System.out.println(entry.getKey());
            System.out.println(entry.getValue());
            System.out.println();
        }
    }
}

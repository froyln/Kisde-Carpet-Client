package dev.bulletcarpet.singleplayer.rules;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CarpetConfigFile {
    private CarpetConfigFile() {
    }

    public static final class ConfData {
        public final Map<String, String> rules;
        public final boolean locked;

        public ConfData(Map<String, String> rules, boolean locked) {
            this.rules = rules;
            this.locked = locked;
        }
    }

    public static ConfData read(Path file) throws IOException {
        List<String> lines = readLines(file);
        Map<String, String> rules = new LinkedHashMap<>();
        boolean locked = false;
        for (String raw : lines) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            if ("locked".equalsIgnoreCase(trimmed)) {
                locked = true;
                continue;
            }
            String[] parts = trimmed.split("\\s+", 2);
            if (parts.length == 2) {
                rules.put(parts[0], parts[1].trim());
            }
        }
        return new ConfData(rules, locked);
    }

    public static void writeRule(Path file, String canonicalName, String value) throws IOException {
        List<String> original = readLines(file);
        List<String> updated = new ArrayList<>();
        String targetLower = canonicalName.toLowerCase(Locale.ENGLISH);
        for (String line : original) {
            String trimmed = line.trim();
            if ("locked".equalsIgnoreCase(trimmed)) {
                throw new IOException("carpet.conf is locked");
            }
            String[] parts = trimmed.split("\\s+", 2);
            if (parts.length == 2 && parts[0].toLowerCase(Locale.ENGLISH).equals(targetLower)) {
                continue;
            }
            updated.add(line);
        }
        if (value != null) {
            updated.add(canonicalName + " " + value);
        }
        writeAtomically(file, updated);
    }

    private static List<String> readLines(Path file) throws IOException {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException missing) {
            return Collections.emptyList();
        }
    }

    private static void writeAtomically(Path file, List<String> lines) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path pending = Files.createTempFile(parent, ".carpet-", ".tmp");
        try {
            Files.write(pending, lines, StandardCharsets.UTF_8);
            try {
                Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException atomicUnsupported) {
                Files.move(pending, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(pending);
        }
    }
}

package me.jaymar921.bulwark.api;

import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Keeps the API what it promises: no plugin internals, no server internals, Java 8 bytecode. Runs in
 * the {@code api} module, so the paths are relative to it.
 */
class ApiGuardTest {

    private static final Path SOURCES = Paths.get("src", "main", "java");
    private static final Path CLASSES = Paths.get("target", "classes");

    /** Any reference to these is refused, imported or written out in full. */
    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\bme\\.jaymar921\\.bulwark\\.(?!api\\b)\\w+"
                    + "|\\bnet\\.minecraft\\." + "|\\borg\\.bukkit\\.craftbukkit\\." + "|\\bcom\\.mojang\\."
                    + "|\\bio\\.papermc\\." + "|\\bcom\\.destroystokyo\\." + "|\\bnet\\.kyori\\.");

    /** Java 8. */
    private static final int MAX_MAJOR = 52;

    @Test
    void sourcesReferNeitherToThePluginNorToServerInternals() throws IOException {
        List<Path> files = files(SOURCES, ".java");
        assertFalse(files.isEmpty(), "no sources found under " + SOURCES.toAbsolutePath());
        List<String> found = new ArrayList<>();
        for (Path file : files) {
            int number = 0;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                number++;
                Matcher matcher = FORBIDDEN.matcher(line);
                if (matcher.find()) found.add(SOURCES.relativize(file) + ":" + number + " " + matcher.group());
            }
        }
        assertEquals(new ArrayList<String>(), found, "the API must stand alone");
    }

    @Test
    void everyClassIsJava8Bytecode() throws IOException {
        List<Path> files = files(CLASSES, ".class");
        assertFalse(files.isEmpty(), "no classes found under " + CLASSES.toAbsolutePath());
        List<String> found = new ArrayList<>();
        for (Path file : files) {
            try (InputStream in = Files.newInputStream(file); DataInputStream data = new DataInputStream(in)) {
                data.readInt();
                data.readUnsignedShort();
                int major = data.readUnsignedShort();
                if (major > MAX_MAJOR) found.add(CLASSES.relativize(file) + " " + major);
            }
        }
        assertEquals(new ArrayList<String>(), found, "the API must load on Java 8");
    }

    private static List<Path> files(Path root, String suffix) throws IOException {
        if (!Files.isDirectory(root)) return new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(path -> path.toString().endsWith(suffix)).sorted().collect(Collectors.toList());
        }
    }
}

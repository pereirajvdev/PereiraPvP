package com.pereirapvp.pvp.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Safe file helpers shared by the configuration classes.
 * Pure JDK on purpose, so it can be tested without Minecraft on the classpath.
 */
public final class AtomicConfigFile {

    private AtomicConfigFile() {}

    /**
     * Writes {@code content} to {@code target} through a temporary file in the same directory and then
     * replaces the target. If anything fails, the previous target file is left untouched.
     */
    public static void writeAtomically(Path target, String content) throws IOException {
        Path absolute = target.toAbsolutePath();
        Path dir = absolute.getParent();
        Files.createDirectories(dir);

        Path tmp = Files.createTempFile(dir, absolute.getFileName().toString(), ".tmp");
        try {
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    /**
     * Copies an unreadable file to {@code <name>.corrupt} so the user can recover it by hand.
     *
     * @return the backup path
     */
    public static Path backupCorrupt(Path file) throws IOException {
        Path backup = file.resolveSibling(file.getFileName() + ".corrupt");
        Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
        return backup;
    }
}

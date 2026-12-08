package com.deardaughtercafe.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RememberMeStore {
    private static Path file() {
        return Path.of(System.getProperty("user.home"), ".dear-daughter-cafe", "remember.txt");
    }

    private RememberMeStore() {
    }

    public static void save(String username) {
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            Files.writeString(path, username == null ? "" : username);
        } catch (IOException ignored) {
            // Remember-me is optional for this project.
        }
    }

    public static String load() {
        try {
            Path path = file();
            if (!Files.exists(path)) {
                return "";
            }
            return Files.readString(path).trim();
        } catch (IOException ex) {
            return "";
        }
    }

    public static void clear() {
        save("");
    }
}

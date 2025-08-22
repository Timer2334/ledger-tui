package org.example.utils;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Utils {
    public static String readFileContentsOrNull(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            System.out.println("Невозможно прочитать файл с месячным отчётом. Возможно, файл");
            return "";
        }
    }

    private Utils() {
        throw new AssertionError("Cannot instantiate utility class");
    }

}

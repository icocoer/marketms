package top.icocoer.marketms.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class UserData {
    private final Path userDataPath = Paths.get("runtime-data", "User.dat");

    public UserData() {
        ensureFileExists();
    }

    public Path getUserDataPath() {
        return userDataPath;
    }

    public List<String> readAll() {
        try {
            ensureFileExists();
            return Files.readAllLines(userDataPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public boolean appendLine(String line) {
        try {
            ensureFileExists();
            Files.write(
                    userDataPath,
                    Collections.singletonList(line),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean overwrite(List<String> lines) {
        try {
            ensureFileExists();
            Files.write(
                    userDataPath,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private void ensureFileExists() {
        try {
            if (userDataPath.getParent() != null) {
                Files.createDirectories(userDataPath.getParent());
            }
            if (Files.notExists(userDataPath)) {
                Files.createFile(userDataPath);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize user data file: " + userDataPath, e);
        }
    }
}

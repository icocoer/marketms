package top.icocoer.marketms.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;

public class OrdersData {
    private final Path ordersDataPath = Paths.get("runtime-data", "Orders.dat");

    public OrdersData() {
        ensureFileExists();
    }

    public List<String> readAll() {
        try {
            ensureFileExists();
            return Files.readAllLines(ordersDataPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public boolean appendLine(String line) {
        try {
            ensureFileExists();
            Files.write(
                    ordersDataPath,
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
                    ordersDataPath,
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
            if (ordersDataPath.getParent() != null) {
                Files.createDirectories(ordersDataPath.getParent());
            }
            if (Files.notExists(ordersDataPath)) {
                Files.createFile(ordersDataPath);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize orders data file: " + ordersDataPath, e);
        }
    }
}

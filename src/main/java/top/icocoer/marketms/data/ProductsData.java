package top.icocoer.marketms.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;

public class ProductsData {
    private final Path productsDataPath = Paths.get("runtime-data", "Products.dat");

    public ProductsData() {
        ensureFileExists();
    }

    public List<String> readAll() {
        try {
            ensureFileExists();
            return Files.readAllLines(productsDataPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public boolean appendLine(String line) {
        try {
            ensureFileExists();
            Files.write(
                    productsDataPath,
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
                    productsDataPath,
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
            if (productsDataPath.getParent() != null) {
                Files.createDirectories(productsDataPath.getParent());
            }
            if (Files.notExists(productsDataPath)) {
                Files.createFile(productsDataPath);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize products data file: " + productsDataPath, e);
        }
    }
}

package top.icocoer.marketms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import top.icocoer.marketms.data.ProductsData;
import top.icocoer.marketms.model.Products;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class ProductsDto {
    private static final int CSV_FIELD_COUNT = 3;
    private final ProductsData productsData = new ProductsData();

    public List<Products> getAllProducts() {
        List<String> lines = productsData.readAll();
        List<Products> products = new ArrayList<>();
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            try {
                products.add(fromCsvLine(line));
            } catch (RuntimeException ignored) {
                // Skip invalid lines.
            }
        }
        return products;
    }

    public Products findByName(String productName) {
        if (productName == null || productName.isBlank()) {
            return null;
        }
        for (Products product : getAllProducts()) {
            if (productName.equals(product.getName())) {
                return product;
            }
        }
        return null;
    }

    public boolean appendProduct(Products product) {
        if (product == null) {
            return false;
        }
        return productsData.appendLine(toCsvLine(product));
    }

    public boolean saveAll(List<Products> products) {
        if (products == null) {
            return false;
        }
        List<String> lines = new ArrayList<>();
        for (Products product : products) {
            if (product != null) {
                lines.add(toCsvLine(product));
            }
        }
        return productsData.overwrite(lines);
    }

    public String toCsvLine(Products product) {
        String price = product.getPrice() == null ? "0" : product.getPrice().toPlainString();
        int count = product.getCount() == null ? 0 : product.getCount();
        return String.join(",", escapeCsv(product.getName()), escapeCsv(price), String.valueOf(count));
    }

    public Products fromCsvLine(String line) {
        List<String> values = parseCsvLine(line);
        if (values.size() != CSV_FIELD_COUNT) {
            throw new IllegalArgumentException("Invalid products csv line: " + line);
        }

        Products product = new Products();
        product.setName(values.get(0));
        product.setPrice(new BigDecimal(values.get(1).isEmpty() ? "0" : values.get(1)));
        product.setCount(Integer.parseInt(values.get(2).isEmpty() ? "0" : values.get(2)));
        return product;
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needQuote = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needQuote ? "\"" + escaped + "\"" : escaped;
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        result.add(current.toString());
        return result;
    }
}

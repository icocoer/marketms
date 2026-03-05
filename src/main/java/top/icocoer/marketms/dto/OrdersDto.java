package top.icocoer.marketms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import top.icocoer.marketms.data.OrdersData;
import top.icocoer.marketms.model.Orders;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class OrdersDto {
    private static final int CSV_FIELD_COUNT = 7;
    private final OrdersData ordersData = new OrdersData();

    public List<Orders> getAllOrders() {
        List<String> lines = ordersData.readAll();
        List<Orders> orders = new ArrayList<>();
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            try {
                orders.add(fromCsvLine(line));
            } catch (RuntimeException ignored) {
                // Skip invalid lines.
            }
        }
        return orders;
    }

    public List<Orders> findByUserId(String userId) {
        List<Orders> result = new ArrayList<>();
        if (userId == null || userId.isBlank()) {
            return result;
        }
        for (Orders order : getAllOrders()) {
            if (userId.equals(order.getUserId())) {
                result.add(order);
            }
        }
        return result;
    }

    public boolean appendOrder(Orders order) {
        if (order == null) {
            return false;
        }
        return ordersData.appendLine(toCsvLine(order));
    }

    public String toCsvLine(Orders order) {
        String amount = order.getAmount() == null ? "0" : order.getAmount().toPlainString();
        String count = order.getCount() == null ? "0" : String.valueOf(order.getCount());
        long orderTime = order.getOrderTime() == null ? 0L : order.getOrderTime().getTime();

        return String.join(",",
                escapeCsv(order.getId()),
                escapeCsv(order.getUserId()),
                escapeCsv(order.getProductName()),
                count,
                escapeCsv(amount),
                String.valueOf(orderTime),
                escapeCsv(order.getOrderType()));
    }

    public Orders fromCsvLine(String line) {
        List<String> values = parseCsvLine(line);
        if (values.size() != CSV_FIELD_COUNT) {
            throw new IllegalArgumentException("Invalid orders csv line: " + line);
        }

        Orders order = new Orders();
        order.setId(values.get(0));
        order.setUserId(values.get(1));
        order.setProductName(values.get(2));
        order.setCount(Integer.parseInt(values.get(3).isEmpty() ? "0" : values.get(3)));
        order.setAmount(new BigDecimal(values.get(4).isEmpty() ? "0" : values.get(4)));
        long epoch = values.get(5).isEmpty() ? 0L : Long.parseLong(values.get(5));
        order.setOrderTime(new Date(epoch));
        order.setOrderType(values.get(6));
        return order;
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

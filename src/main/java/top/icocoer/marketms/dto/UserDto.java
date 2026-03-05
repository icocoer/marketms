package top.icocoer.marketms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import top.icocoer.marketms.data.UserData;
import top.icocoer.marketms.model.User;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class UserDto {
    private static final int CSV_FIELD_COUNT = 6;
    private final UserData userData = new UserData();

    public List<User> getAllUsers() {
        List<String> lines = userData.readAll();
        List<User> users = new ArrayList<>();

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            try {
                users.add(fromCsvLine(line));
            } catch (RuntimeException ignored) {
                // Skip invalid rows to avoid breaking the whole read flow.
            }
        }
        return users;
    }

    public User findByCardId(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return null;
        }
        for (User user : getAllUsers()) {
            if (cardId.equals(user.getId())) {
                return user;
            }
        }
        return null;
    }

    public boolean appendUser(User user) {
        if (user == null) {
            return false;
        }
        return userData.appendLine(toCsvLine(user));
    }

    public boolean updateUser(User updatedUser) {
        if (updatedUser == null || updatedUser.getId() == null) {
            return false;
        }

        List<User> users = getAllUsers();
        boolean updated = false;
        for (int i = 0; i < users.size(); i++) {
            if (updatedUser.getId().equals(users.get(i).getId())) {
                users.set(i, updatedUser);
                updated = true;
                break;
            }
        }

        return updated && saveAll(users);
    }

    public boolean saveAll(List<User> users) {
        if (users == null) {
            return false;
        }
        List<String> lines = new ArrayList<>();
        for (User user : users) {
            if (user != null) {
                lines.add(toCsvLine(user));
            }
        }
        return userData.overwrite(lines);
    }

    public String toCsvLine(User user) {
        long registerTimeEpoch = user.getRegisterTime() == null ? 0L : user.getRegisterTime().getTime();
        String balance = user.getBalance() == null ? "0" : user.getBalance().toPlainString();
        int credits = user.getCredits() == null ? 0 : user.getCredits();

        return String.join(",",
                escapeCsv(user.getName()),
                escapeCsv(user.getId()),
                escapeCsv(user.getPasswordHash()),
                String.valueOf(credits),
                String.valueOf(registerTimeEpoch),
                escapeCsv(balance));
    }

    public User fromCsvLine(String line) {
        List<String> values = parseCsvLine(line);
        if (values.size() != CSV_FIELD_COUNT) {
            throw new IllegalArgumentException("Invalid user csv line: " + line);
        }

        User user = new User();
        user.setName(values.get(0));
        user.setId(values.get(1));
        user.setPasswordHash(values.get(2));

        String creditsText = values.get(3).isEmpty() ? "0" : values.get(3);
        user.setCredits(Integer.parseInt(creditsText));

        long registerTimeEpoch = values.get(4).isEmpty() ? 0L : Long.parseLong(values.get(4));
        user.setRegisterTime(new Date(registerTimeEpoch));

        String balanceText = values.get(5).isEmpty() ? "0" : values.get(5);
        user.setBalance(new BigDecimal(balanceText));
        return user;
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

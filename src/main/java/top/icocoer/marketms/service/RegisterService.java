package top.icocoer.marketms.service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import top.icocoer.marketms.dto.UserDto;
import top.icocoer.marketms.model.User;

public class RegisterService {
    // 名字匹配：2-20个汉字，密码匹配：6-8位字母数字下划线
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5]{2,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^[A-Za-z0-9_]{6,8}$");
    private static final int INITIAL_CREDITS = 500;

    private final UserDto userDto = new UserDto();
    private final Random random = new Random();

    public String enCryptPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        final int key = 21;
        final int start = 32;
        final int end = 126;
        final int range = end - start + 1;

        StringBuilder encrypted = new StringBuilder(password.length());
        for (char ch : password.toCharArray()) {
            if (ch < start || ch > end) {
                throw new IllegalArgumentException("Password contains unsupported characters");
            }
            int shifted = start + ((ch - start + key) % range);
            encrypted.append((char) shifted);
        }
        return encrypted.toString();
    }

    public boolean register(String name, String password) {
        return registerAndGetUser(name, password) != null;
    }

    public User registerAndGetUser(String name, String password) {
        if (!isValidName(name) || !isValidPassword(password)) {
            return null;
        }

        try {
            User user = new User();
            user.setName(name);
            user.setId(generateUniqueCardId());
            user.setPasswordHash(enCryptPassword(password));
            user.setCredits(INITIAL_CREDITS);
            user.setRegisterTime(new Date());
            user.setBalance(BigDecimal.ZERO);

            if (!userDto.appendUser(user)) {
                return null;
            }
            return user;
        } catch (RuntimeException e) {
            return null;
        }
    }

    public boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name).matches();
    }

    public boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    private String generateUniqueCardId() {
        Set<String> used = new HashSet<>();
        for (User u : userDto.getAllUsers()) {
            if (u != null && u.getId() != null) {
                used.add(u.getId());
            }
        }

        for (int i = 0; i < 10000; i++) {
            String candidate = String.format("%08d", random.nextInt(100_000_000));
            if (!used.contains(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate unique card id");
    }
}


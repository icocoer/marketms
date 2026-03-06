package top.icocoer.marketms.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import top.icocoer.marketms.dto.UserDto;
import top.icocoer.marketms.model.User;

public class AuthService {

    private static final int MAX_FAILED_COUNT = 3;

    private final Map<String, Integer> failedCountMap = new ConcurrentHashMap<>();
    private final Map<String, Boolean> lockedMap = new ConcurrentHashMap<>();
    private final UserDto userDto = new UserDto();
    private final RegisterService registerService = new RegisterService();

    public boolean login(String cardId, String password) {
        return loginUser(cardId, password) != null;
    }

    public User loginUser(String cardId, String password) {
        if (cardId == null || cardId.isBlank() || password == null || password.isEmpty()) {
            return null;
        }

        if (isLocked(cardId)) {
            return null;
        }

        String encryptedInput;
        try {
            encryptedInput = registerService.enCryptPassword(password);
        } catch (IllegalArgumentException e) {
            recordFailure(cardId);
            return null;
        }

        User user = userDto.findByCardId(cardId);
        if (user != null && encryptedInput.equals(user.getPasswordHash())) {
            resetFailure(cardId);
            return user;
        }

        recordFailure(cardId);
        return null;
    }

    public boolean isLocked(String cardId) {
        return Boolean.TRUE.equals(lockedMap.get(cardId));
    }

    public int getRemainingAttempts(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return MAX_FAILED_COUNT;
        }
        int failed = failedCountMap.getOrDefault(cardId, 0);
        return Math.max(0, MAX_FAILED_COUNT - failed);
    }

    public boolean isLocked(int failedCount) {
        return failedCount >= MAX_FAILED_COUNT;
    }

    public boolean changePassword(User loginUser, String newPassword) {
        if (loginUser == null || loginUser.getId() == null || loginUser.getId().isBlank()) {
            return false;
        }
        if (!registerService.isValidPassword(newPassword)) {
            return false;
        }

        User persistedUser = userDto.findByCardId(loginUser.getId());
        if (persistedUser == null) {
            return false;
        }

        String encryptedPassword;
        try {
            encryptedPassword = registerService.enCryptPassword(newPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }

        persistedUser.setPasswordHash(encryptedPassword);
        boolean updated = userDto.updateUser(persistedUser);
        if (updated) {
            loginUser.setPasswordHash(encryptedPassword);
        }
        return updated;
    }

    private void recordFailure(String cardId) {
        int count = failedCountMap.getOrDefault(cardId, 0) + 1;
        failedCountMap.put(cardId, count);
        if (isLocked(count)) {
            lockedMap.put(cardId, true);
        }
    }

    private void resetFailure(String cardId) {
        failedCountMap.remove(cardId);
        lockedMap.remove(cardId);
    }
}
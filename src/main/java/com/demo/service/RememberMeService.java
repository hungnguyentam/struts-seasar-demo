package com.demo.service;

import com.demo.dao.RememberTokenDao;
import com.demo.model.RememberToken;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;

public class RememberMeService {

    private static final long FOURTEEN_DAYS =
            14L * 24L * 60L * 60L * 1000L;

    private final RememberTokenDao tokenDao;
    private final SecureRandom random = new SecureRandom();

    public RememberMeService() {
        this(new RememberTokenDao());
    }

    RememberMeService(RememberTokenDao tokenDao) {
        this.tokenDao = tokenDao;
    }

    public String issue(long userId) {
        String selector = randomToken();
        String validator = randomToken();
        Date now = new Date();

        RememberToken token = new RememberToken();
        token.setUserId(userId);
        token.setSelector(selector);
        token.setValidatorHash(hash(validator));
        token.setExpiresAt(new Date(now.getTime() + FOURTEEN_DAYS));
        token.setCreatedAt(now);
        tokenDao.insert(token);
        return selector + ":" + validator;
    }

    public AuthResult authenticate(String cookieValue) {
        if (cookieValue == null) {
            return null;
        }
        String[] parts = cookieValue.split(":", 2);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            return null;
        }

        RememberToken token = tokenDao.findBySelector(parts[0]);
        if (token == null || token.getExpiresAt() == null
                || token.getExpiresAt().getTime() <= System.currentTimeMillis()) {
            if (token != null) {
                tokenDao.deleteBySelector(parts[0]);
            }
            return null;
        }

        byte[] storedHash = fromHex(token.getValidatorHash());
        byte[] candidateHash = hashBytes(parts[1]);
        if (!MessageDigest.isEqual(storedHash, candidateHash)) {
            tokenDao.deleteBySelector(parts[0]);
            return null;
        }

        String newValidator = randomToken();
        tokenDao.updateValidatorHash(parts[0], hash(newValidator));
        return new AuthResult(token.getUserId(),
                parts[0] + ":" + newValidator,
                token.getExpiresAt());
    }

    public void revoke(String cookieValue) {
        if (cookieValue == null) {
            return;
        }
        int separator = cookieValue.indexOf(':');
        if (separator > 0) {
            tokenDao.deleteBySelector(cookieValue.substring(0, separator));
        }
    }

    public void revokeAllForUser(long userId) {
        tokenDao.deleteByUserId(userId);
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String value) {
        return toHex(hashBytes(value));
    }

    private byte[] hashBytes(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Unable to hash remember token", e);
        }
    }

    private byte[] fromHex(String hex) {
        if (hex == null || hex.length() % 2 != 0) {
            return new byte[0];
        }
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                return new byte[0];
            }
            bytes[i] = (byte) ((high << 4) + low);
        }
        return bytes;
    }

    private String toHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            hex.append(String.format("%02x", value & 0xff));
        }
        return hex.toString();
    }

    public static class AuthResult {
        private final long userId;
        private final String cookieValue;
        private final Date expiresAt;

        public AuthResult(long userId, String cookieValue) {
            this(userId, cookieValue,
                    new Date(System.currentTimeMillis() + FOURTEEN_DAYS));
        }

        public AuthResult(long userId, String cookieValue, Date expiresAt) {
            this.userId = userId;
            this.cookieValue = cookieValue;
            this.expiresAt = expiresAt;
        }

        public long getUserId() {
            return userId;
        }

        public String getCookieValue() {
            return cookieValue;
        }

        public Date getExpiresAt() {
            return expiresAt;
        }
    }
}

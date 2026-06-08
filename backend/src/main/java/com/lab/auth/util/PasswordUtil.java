package com.lab.auth.util;

import org.apache.shiro.crypto.hash.Sha256Hash;
import org.apache.shiro.crypto.SecureRandomNumberGenerator;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {

    private static final int HASH_ITERATIONS = 1024;

    /**
     * 生成随机盐值
     */
    public static String generateSalt() {
        SecureRandomNumberGenerator generator = new SecureRandomNumberGenerator();
        return generator.nextBytes().toHex();
    }

    /**
     * 使用SHA-256加密密码
     */
    public static String encryptPassword(String password, String salt) {
        return new Sha256Hash(password, salt, HASH_ITERATIONS).toHex();
    }

    /**
     * 验证密码
     */
    public static boolean verifyPassword(String inputPassword, String salt, String storedPassword) {
        String encryptedInput = encryptPassword(inputPassword, salt);
        return encryptedInput.equals(storedPassword);
    }
}

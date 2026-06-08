package com.jinkang.blogservice.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码工具类，使用BCrypt加密
 * 兼容旧版MD5密码，登录时自动迁移
 */
public class PasswordUtil {

    /**
     * 使用BCrypt加密密码
     */
    public static String encrypt(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    /**
     * 校验密码
     * 支持BCrypt和旧版MD5两种格式，MD5密码校验通过后自动升级为BCrypt
     *
     * @param plainPassword  明文密码
     * @param storedPassword 存储的密码（BCrypt哈希或MD5哈希）
     * @return 校验结果
     */
    public static boolean checkPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) {
            return false;
        }

        // BCrypt哈希以$2a$或$2b$开头
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) {
            return BCrypt.checkpw(plainPassword, storedPassword);
        }

        // 兼容旧版MD5密码（32位十六进制字符串）
        if (storedPassword.length() == 32) {
            String md5Hash = MD5Util.MD5(plainPassword);
            return md5Hash != null && md5Hash.equalsIgnoreCase(storedPassword);
        }

        return false;
    }

    /**
     * 判断密码是否为BCrypt格式（需要迁移）
     */
    public static boolean isBCrypt(String storedPassword) {
        return storedPassword != null &&
                (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$"));
    }

    /**
     * 判断密码是否为旧版MD5格式（需要迁移）
     */
    public static boolean isLegacyMD5(String storedPassword) {
        return storedPassword != null && storedPassword.length() == 32
                && !storedPassword.startsWith("$2a$") && !storedPassword.startsWith("$2b$");
    }
}

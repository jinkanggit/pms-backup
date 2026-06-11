package com.jinkang.blogservice.util;

import cn.hutool.core.util.StrUtil;

import java.security.MessageDigest;

/**
 * MD5工具类
 * 提供字符串MD5加密功能
 * author: Jinking
 */
public class MD5Util {

    /**
     * 对字符串进行MD5加密
     *
     * @param s 待加密字符串
     * @return MD5加密后的32位十六进制字符串，失败返回null
     */
    public static String MD5(String s) {
        if (StrUtil.isEmpty(s) || StrUtil.isBlank(s)) {
            return null;
        }
        // 十六进制字符数组
        char hexDigits[] = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
        try {
            // 将字符串转换为字节数组
            byte[] btInput = s.getBytes();
            // 获取MD5消息摘要实例
            MessageDigest mdInst = MessageDigest.getInstance("MD5");
            // 更新摘要
            mdInst.update(btInput);
            // 完成哈希计算
            byte[] md = mdInst.digest();
            // 将字节数组转换为十六进制字符串
            int j = md.length;
            char str[] = new char[j * 2];
            int k = 0;
            for (int i = 0; i < j; i++) {
                byte byte0 = md[i];
                str[k++] = hexDigits[byte0 >>> 4 & 0xf];
                str[k++] = hexDigits[byte0 & 0xf];
            }
            return new String(str);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 主方法，用于测试MD5加密
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        String str = "123789";
        System.out.println(MD5(str));
    }
}
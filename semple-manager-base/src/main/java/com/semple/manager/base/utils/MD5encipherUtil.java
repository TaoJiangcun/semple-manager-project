package com.semple.manager.base.utils;

import java.security.MessageDigest;

/**
 * MD5加密
 */
public class MD5encipherUtil {

    /**
     * @param plainString 明文
     * @return
     */
    public static String md5Encode(String plainString) {
        String cipherString = null;
        try {
            // 获取实例
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            // 计算摘要
            byte[] cipherBytes = messageDigest.digest(plainString.getBytes("utf-8"));
            // 输出为16进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : cipherBytes) {
                sb.append(String.format("%02x", b));
            }
            cipherString = sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cipherString;
    }
}

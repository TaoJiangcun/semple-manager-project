package com.semple.manager.utils.util;

import org.springframework.util.StringUtils;

/**
 * packageName com.semple.manager.utils.util
 *
 * @author feilong
 * @version JDK 8
 * @className DataMaskingUtil
 * @date 2024/8/14
 * @description 数据脱敏工具
 */

public class DataMaskingUtil {
    public static String hidePhoneNumber(String phoneNumber) {
        if (!StringUtils.hasLength(phoneNumber)) {
            return phoneNumber;
        }
        return phoneNumber.replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2");
    }

    public static String hideEmail(String email) {
        if (!StringUtils.hasLength(email)) {
            return email;
        }
        return email.replaceAll("(\\w?)(\\w+)(\\w)(@\\w+\\.[a-z]+(\\.[a-z]+)?)", "$1****$3$4");
    }

    public static String hideBankCard(String bankCard){
        if (!StringUtils.hasLength(bankCard)) {
            return bankCard;
        }
        return bankCard.replaceAll("(?<=\\d{4})\\d+(?=\\d{4})", "****");
    }

    public static String hideName(String name){
        if (!StringUtils.hasLength(name) || name.length() <= 1) {
            return name;
        }
        return desValue(name,1,1,"*");
    }

    public static String hideIdCard(String idCard){
        if (!StringUtils.hasLength(idCard)) {
            return idCard;
        }
        return idCard.replaceAll("(\\d{4})\\d{10}(\\d{4})", "$1******$2");
    }

    public static String hidePassword(String password){
        if (!StringUtils.hasLength(password)) {
            return password;
        }
        if (password.length() <= 8){
            return desValue(password,1,1,"*");
        }
        return desValue(password,3,3,"*");
    }

    /**
     * 字符串脱敏操作 - 保留前后指定位数，中间用指定字符替换
     * 
     * @param origin 原字符串
     * @param prefixNoMaskLen 左侧保留明文位数
     * @param suffixNoMaskLen 右侧保留明文位数
     * @param maskStr 替换字符（如 "*"）
     * @return 脱敏后的字符串
     * @author feilong
     * @date 2024/8/14
     */
    public static String desValue(String origin, int prefixNoMaskLen, int suffixNoMaskLen, String maskStr) {
        if (origin == null) {
            return null;
        }
        
        int length = origin.length();
        
        // 如果字符串长度小于等于保留长度之和，返回原字符串
        if (length <= prefixNoMaskLen + suffixNoMaskLen) {
            return origin;
        }
        
        // 计算中间需要脱敏的字符数量
        int maskLen = length - prefixNoMaskLen - suffixNoMaskLen;
        
        StringBuilder sb = new StringBuilder();
        // 保留前缀
        sb.append(origin, 0, prefixNoMaskLen);
        // 添加脱敏字符
        for (int i = 0; i < maskLen; i++) {
            sb.append(maskStr);
        }
        // 保留后缀
        sb.append(origin.substring(length - suffixNoMaskLen));
        
        return sb.toString();
    }
    
    /**
     * 字符串脱敏操作 - 默认使用 "*" 作为替换字符
     * 
     * @param origin 原字符串
     * @param prefixNoMaskLen 左侧保留明文位数
     * @param suffixNoMaskLen 右侧保留明文位数
     * @return 脱敏后的字符串
     */
    public static String mask(String origin, int prefixNoMaskLen, int suffixNoMaskLen) {
        return desValue(origin, prefixNoMaskLen, suffixNoMaskLen, "*");
    }
    
    /**
     * 字符串脱敏操作 - 指定脱敏字符总数（中间固定显示指定数量的脱敏字符）
     * 
     * @param origin 原字符串
     * @param prefixNoMaskLen 左侧保留明文位数
     * @param suffixNoMaskLen 右侧保留明文位数
     * @param maskCount 脱敏字符数量（固定显示的*号数量）
     * @param maskStr 替换字符
     * @return 脱敏后的字符串
     */
    public static String maskWithFixedLength(String origin, int prefixNoMaskLen, int suffixNoMaskLen, int maskCount, String maskStr) {
        if (origin == null) {
            return null;
        }
        
        int length = origin.length();
        
        // 如果字符串长度小于等于保留长度之和，返回原字符串
        if (length <= prefixNoMaskLen + suffixNoMaskLen) {
            return origin;
        }
        
        StringBuilder sb = new StringBuilder();
        // 保留前缀
        sb.append(origin, 0, prefixNoMaskLen);
        // 添加固定数量的脱敏字符
        for (int i = 0; i < maskCount; i++) {
            sb.append(maskStr);
        }
        // 保留后缀
        sb.append(origin.substring(length - suffixNoMaskLen));
        
        return sb.toString();
    }
    
    /**
     * 字符串脱敏操作 - 指定脱敏字符总数，默认使用 "*"
     * 
     * @param origin 原字符串
     * @param prefixNoMaskLen 左侧保留明文位数
     * @param suffixNoMaskLen 右侧保留明文位数
     * @param maskCount 脱敏字符数量
     * @return 脱敏后的字符串
     */
    public static String maskWithFixedLength(String origin, int prefixNoMaskLen, int suffixNoMaskLen, int maskCount) {
        return maskWithFixedLength(origin, prefixNoMaskLen, suffixNoMaskLen, maskCount, "*");
    }
}

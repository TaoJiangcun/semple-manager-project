package com.semple.manager.base.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @author zengzhewen
 * @date 2025/7/25 13:39
 * @description: 字符串长度对齐
 */
public class TextFixedTextUtils {

    /**
     * 对齐字符串，使其与固定字符串"复算总额:"长度一致（不考虑符号宽度）
     * @param fixedLength 最大长度
     * @param text 需要对齐的文本
     * @return 对齐后的字符串
     */
    public static String alignWithFixedText(int fixedLength, String text) {

        // 计算文本的视觉长度（中文算2，英文算1）
        int visualLength = calculateVisualLength(text);

        // 计算需要补充的视觉空格数量
        int visualSpacesToAdd = fixedLength * 2 - visualLength;

        // 如果已经足够或更长，直接返回原文本
        if (visualSpacesToAdd <= 0) {
            return text;
        }

        // 生成全角空格（视觉宽度为2）
        return text + StringUtils.repeat("　", visualSpacesToAdd / 2)
                + (visualSpacesToAdd % 2 == 1 ? " " : "");
    }

    /**
     * 计算字符串的视觉长度（中文算2，英文算1）
     */
    private static int calculateVisualLength(String text) {
        int length = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            // 判断是否为中文字符
            if (c >= '\u4e00' && c <= '\u9fa5') {
                length += 2;
            } else {
                length += 1;
            }
        }
        return length;
    }
}

package com.semple.manager.base.utils;

/**
 * @author feilong
 * @date 2026年01月30日 14:18
 * @description 字符串转换工具类
 */
public class StringConverterUtil {

    /**
     * 判断并转换开票抬头中的括号类型
     * @param param
     * @return 中英文括号互转
     */
    public static String convertBracketType(String param) {
        if (param == null || param.isEmpty()) {
            return param;
        }

        // 检查是否包含全角括号
        if (param.contains("（") && param.contains("）")) {
            // 将全角括号转换为半角括号
            return param.replace("（", "(").replace("）", ")");
        } else if (param.contains("(") && param.contains(")")) {
            // 将半角括号转换为全角括号
            return param.replace("(", "（").replace(")", "）");
        }

        // 如果没有括号，直接返回原字符串
        return param;
    }
}

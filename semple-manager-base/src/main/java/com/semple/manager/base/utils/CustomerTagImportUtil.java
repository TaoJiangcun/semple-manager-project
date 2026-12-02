package com.semple.manager.base.utils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 将Excel客户标签统一转换为数据库使用的字符串编码。 */
public final class CustomerTagImportUtil {
    private CustomerTagImportUtil() { }

    public static List<String> parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("客户标签不能为空");
        }
        Set<String> tags = new LinkedHashSet<>();
        for (String token : value.split("[,，]", -1)) {
            switch (token.trim()) {
                case "1": case "巨量": tags.add("1"); break;
                case "2": case "小红书": tags.add("2"); break;
                case "3": case "快手": tags.add("3"); break;
                case "4": case "腾讯": case "腾讯广告": tags.add("4"); break;
                default: throw new IllegalArgumentException("客户标签输入有误：" + token);
            }
        }
        return new ArrayList<>(tags);
    }
}

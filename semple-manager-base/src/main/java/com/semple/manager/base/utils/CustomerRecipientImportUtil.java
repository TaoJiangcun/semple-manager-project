package com.semple.manager.base.utils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 客户导入收款账户校验；返回可直接写入 recipient_ids 的数字 JSON 数组。 */
public final class CustomerRecipientImportUtil {
    private CustomerRecipientImportUtil() { }

    public static String validateAndSerialize(String value, Map<String, List<Long>> recipientIdsByBankCardNum) {
        // 新列可选，兼容未包含该列的历史模板。
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String input = value.trim();
        if (input.startsWith("[") && input.endsWith("]")) {
            input = input.substring(1, input.length() - 1).trim();
        }
        Set<Long> ids = new LinkedHashSet<>();
        List<String> errors = new ArrayList<>();
        if (!input.isEmpty()) {
            for (String part : input.split("[,，;；]", -1)) {
                String token = part.trim();
                if (token.isEmpty()) {
                    throw new IllegalArgumentException("收款账号不能为空，多个账号用逗号或分号分隔");
                }
                // 账号按文本精确匹配，保留前导0及长账号，不转换成Long或Double。
                List<Long> matches = recipientIdsByBankCardNum.get(token);
                if (matches == null || matches.isEmpty()) {
                    errors.add("收款账号不存在、已删除或不属于当前公司：" + token);
                } else if (matches.size() != 1) {
                    errors.add("收款账号匹配到多个收款账户，请联系管理员处理：" + token);
                } else {
                    ids.add(matches.get(0));
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("；", errors));
        }
        String json = new ArrayList<>(ids).toString();
        if (json.length() > 100) {
            throw new IllegalArgumentException("收款账号关联的账户数量过多，存储内容超过100个字符");
        }
        return json;
    }
}

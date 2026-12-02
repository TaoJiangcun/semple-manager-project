package com.semple.manager.common.util;

import com.semple.manager.common.entity.RemitterCapitalDetail;
import org.json.JSONArray;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 钱包专属业务线优先，AD_ALL 兜底；校验与明细生成使用同一套资金顺序。 */
public final class WalletTransferAllocator {
    private WalletTransferAllocator() { }

    public static String platform(String businessLines) {
        JSONArray lines;
        try {
            lines = new JSONArray(businessLines == null ? "" : businessLines);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("交易失败，钱包账户业务平台未设置或格式错误");
        }
        if (lines.length() > 1) {
            throw new IllegalArgumentException("交易失败，钱包账户存在多个业务平台");
        }
        String line = lines.optString(0, "");
        switch (line) {
            case "AD": return "AD";
            case "ECP": return "QIANCHUAN";
            case "LOCAL_ADS": return "BENDITUI";
            default: throw new IllegalArgumentException("交易失败，钱包账户业务平台未设置或不支持");
        }
    }

    public static long cents(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("交易失败，交易金额必须大于0");
        }
        try {
            return amount.movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("交易失败，交易金额精度或范围错误");
        }
    }

    public static List<Map<String, Object>> allocate(BigDecimal amount, String platform, boolean brand,
                                                     RemitterCapitalDetail dedicated, RemitterCapitalDetail shared) {
        if (!"AD".equals(platform) && !"QIANCHUAN".equals(platform) && !"BENDITUI".equals(platform)) {
            throw new IllegalArgumentException("交易失败，钱包账户业务平台不支持");
        }
        long requested = cents(amount);
        List<Map<String, Object>> result = new ArrayList<>();
        BigDecimal remaining = append(result, amount, platform, brand, dedicated);
        remaining = append(result, remaining, "AD_ALL", brand, shared);
        if (remaining.signum() > 0) {
            throw new IllegalArgumentException("转出账户最大可转金额不足");
        }
        long total = 0;
        for (Map<String, Object> detail : result) {
            total = Math.addExact(total, (Long) detail.get("transfer_amount"));
        }
        if (total != requested) {
            throw new IllegalArgumentException("交易失败，扣款明细金额与申请金额不一致");
        }
        return result;
    }

    private static BigDecimal append(List<Map<String, Object>> result, BigDecimal remaining, String platform,
                                     boolean brand, RemitterCapitalDetail capital) {
        // 接口未返回某业务线时，该资金池按0处理，不跨用其他专属业务线。
        if (capital == null || remaining.signum() == 0) {
            return remaining;
        }
        String[] types = brand
                ? new String[]{"CREDIT_BIDDING", "CREDIT_BRAND", "PREPAY_BIDDING", "PREPAY_BRAND"}
                : new String[]{"CREDIT_BIDDING", "CREDIT_GENERAL", "PREPAY_BIDDING", "PREPAY_GENERAL"};
        BigDecimal[] balances = {capital.getCreditBidding(), brand ? capital.getCreditBrand() : capital.getCreditGeneral(),
                capital.getPrepayBidding(), brand ? capital.getPrepayBrand() : capital.getPrepayGeneral()};
        BigDecimal limit = capital.getTotalAmountLimit();
        for (int i = 0; i < types.length && remaining.signum() > 0; i++) {
            BigDecimal balance = balances[i];
            if (balance == null || balance.signum() <= 0) {
                continue;
            }
            BigDecimal deduction = remaining.min(balance);
            if (limit != null) {
                deduction = deduction.min(limit);
            }
            if (deduction.signum() <= 0) {
                continue;
            }
            Map<String, Object> detail = new HashMap<>();
            detail.put("platform", platform);
            detail.put("capital_type", types[i]);
            detail.put("transfer_amount", cents(deduction));
            result.add(detail);
            remaining = remaining.subtract(deduction);
            if (limit != null) {
                limit = limit.subtract(deduction);
            }
        }
        return remaining;
    }
}

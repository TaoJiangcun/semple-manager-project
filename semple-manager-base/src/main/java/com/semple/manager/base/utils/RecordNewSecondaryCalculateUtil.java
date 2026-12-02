package com.semple.manager.base.utils;

import com.semple.manager.utils.enums.TransferTypeEnum;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/7/7 16:19
 * @description: 二代交易计算工具包
 */
public class RecordNewSecondaryCalculateUtil {

    /**
     * 税点
     */
    public static final BigDecimal TAX_POINT = new BigDecimal("0.94");

    /**
     * 计算转换金额
     * @param isPublic 是否对公
     * @param paymentAmount 客户前返实付
     * @param profitCoefficient 转换比例
     * @return convertAmount
     */
    public static BigDecimal calculateConvertAmount(boolean isPublic, String paymentAmount, BigDecimal profitCoefficient) {
        if (isPublic) {
            return BigDecimal.ZERO;
        }
        if (hasBlankAmount(paymentAmount) || hasNullAmount(profitCoefficient)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(paymentAmount).multiply(profitCoefficient);
    }

    /**
     * 前返利润
     * @param isPublic 是否对公
     * @param paymentAmount 客户前返实付
     * @param agentRebateAmount 代理商前返实付
     * @param convertAmount 客户转换金额
     * @return previousProfitAmount
     */
    public static BigDecimal calculatePreviousProfitAmount(boolean isPublic, String paymentAmount, BigDecimal agentRebateAmount, BigDecimal convertAmount) {
        if (hasBlankAmount(paymentAmount) || hasNullAmount(agentRebateAmount, convertAmount)) {
            return BigDecimal.ZERO;
        }
        if (isPublic) {
            return new BigDecimal(paymentAmount).subtract(agentRebateAmount);
        }
        return convertAmount.subtract(agentRebateAmount);
    }

    /**
     * 计算后返（前返-总返）
     * @param transactionAmount 交易金额
     * @param rebatePoint 前返
     * @param rebateAfterPolicy 后返
     * @param rebateTypeName 返点类型
     * @return rebateAfterAmount
     */
    public static BigDecimal calculateRebateAfterAmount(String transactionAmount, String rebatePoint, String rebateAfterPolicy, String rebateTypeName) {
        if (hasBlankAmount(transactionAmount, rebatePoint, rebateAfterPolicy) || rebateTypeName == null || rebateTypeName.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return ReturnPointUtil.getPostReturnAmount(rebateTypeName, new BigDecimal(rebatePoint), new BigDecimal(transactionAmount)).subtract(ReturnPointUtil.getPostReturnAmount(rebateTypeName, new BigDecimal(rebatePoint).add(new BigDecimal(rebateAfterPolicy)), new BigDecimal(transactionAmount)));
    }

    /**
     * 计算税后金额
     * @param custRebateAfterAmount 客户后返
     * @return afterTaxAmount
     */
    public static BigDecimal calculateAfterTaxAmount(BigDecimal custRebateAfterAmount){
        if (hasNullAmount(custRebateAfterAmount)) {
            return BigDecimal.ZERO;
        }
        return custRebateAfterAmount.multiply(TAX_POINT);
    }

    /**
     * 计算后返利润
     * @param isPublic 是否对公
     * @param agentRebateAfterAmount 代理商后返
     * @param custRebateAfterAmount 客户后返
     * @param afterTaxAmount 税后金额
     * @return afterProfitAmount
     */
    public static BigDecimal calculateAfterProfitAmount(boolean isPublic, BigDecimal agentRebateAfterAmount, BigDecimal custRebateAfterAmount, BigDecimal afterTaxAmount) {
        if (hasNullAmount(agentRebateAfterAmount, custRebateAfterAmount, afterTaxAmount)) {
            return BigDecimal.ZERO;
        }
        if (isPublic) {
            return agentRebateAfterAmount.subtract(afterTaxAmount);
        }
        return agentRebateAfterAmount.subtract(custRebateAfterAmount);
    }

    /**
     * 代理商利润（前返利润+后返利润，退款取返）
     * @param previousProfitAmount 前返利润
     * @param afterProfitAmount 后返利润
     * @param tranType 交易类型
     * @return agentProfit
     */
    public static BigDecimal calculateAgentProfit(BigDecimal previousProfitAmount, BigDecimal afterProfitAmount, Integer tranType) {
        if (hasNullAmount(previousProfitAmount, afterProfitAmount)) {
            return BigDecimal.ZERO;
        }
        BigDecimal agentProfit = previousProfitAmount.add(afterProfitAmount);
        return tranType != null && tranType == TransferTypeEnum.REFUND.getType() ? agentProfit.negate() : agentProfit;
    }

    /**
     * 选择后返政策，历史回填缺少后返字段时按 0 处理。
     * @param isPublic 是否对公
     * @param publicAfter 对公后返
     * @param privateAfter 对私后返
     * @return 选中的后返政策
     */
    public static BigDecimal selectRebateAfterPolicy(boolean isPublic, BigDecimal publicAfter, BigDecimal privateAfter) {
        BigDecimal rebateAfterPolicy = isPublic ? publicAfter : privateAfter;
        return rebateAfterPolicy == null ? BigDecimal.ZERO : rebateAfterPolicy;
    }

    /**
     * 判断字符串金额是否为空。
     * @param amounts 字符串金额列表
     * @return true 表示存在空金额
     */
    private static boolean hasBlankAmount(String... amounts) {
        for (String amount : amounts) {
            if (amount == null || amount.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断数字金额是否为空。
     * @param amounts 数字金额列表
     * @return true 表示存在空金额
     */
    private static boolean hasNullAmount(BigDecimal... amounts) {
        for (BigDecimal amount : amounts) {
            if (amount == null) {
                return true;
            }
        }
        return false;
    }
}

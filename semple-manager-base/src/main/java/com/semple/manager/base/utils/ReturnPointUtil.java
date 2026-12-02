package com.semple.manager.base.utils;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @ClassName ReturnPointUtil
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/28 11:47
 * @Version 1.0
 */
@Slf4j
public class ReturnPointUtil {


    /**
     * 根据返点类型计算返点后金额
     * @param pointType 返点类型
     * @param returnPoint 返点
     * @param amount 返点前金额
     * @return
     */
    public static BigDecimal getPostReturnAmount(String pointType, BigDecimal returnPoint, BigDecimal amount) {
        BigDecimal pointAmount = null;
        if (pointType.equals("返点-现金点")) {
            //现金点 充值账户币*(1-返点/100)
            pointAmount = amount.multiply(BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100)))).setScale(2, RoundingMode.HALF_EVEN);
        } else if (pointType.equals("返点-货点")) {
            //货点 充值账户币/(1+货点/100)
            pointAmount = amount.divide(BigDecimal.ONE.add(returnPoint.divide(new BigDecimal(100))), 2, RoundingMode.HALF_EVEN);
        } else if (pointType.equals("服务费-总金额")) {
            //现金金额 = 充值账户币/(1-返点/100)
            pointAmount = amount.divide(BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100))), 2, RoundingMode.HALF_EVEN);
        } else if (pointType.equals("服务费-充值金额")) {
            //现金金额 = 充值账户币(1+返点/100)
            pointAmount = amount.add(amount.multiply(returnPoint).divide(new BigDecimal(100), 2, RoundingMode.HALF_EVEN));
        } else {
            log.error("获取账户信息时，返点类型异常，无法获取到返点类型！");
        }
        return pointAmount;
    }


    /***
     * 根据返点类型计算返点政策
     * @author aofaming
     * @date 2024/5/28 13:50
     * @param pointType  返点类型
     * @param returnPoint  返点
     * @return BigDecimal
     */
    public static BigDecimal getPostReturnPolicy(String pointType, BigDecimal returnPoint) {
        BigDecimal rebatePolicy = null;
        if (pointType.equals("返点-现金点")) {
            //现金点 充值账户币*(1-返点/100)
            rebatePolicy = BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100))).setScale(3, RoundingMode.HALF_EVEN);
        } else if (pointType.equals("返点-货点")) {
            //货点 充值账户币/(1+货点/100)
            rebatePolicy = BigDecimal.ONE.add(returnPoint.divide(new BigDecimal(100))).setScale(3, RoundingMode.HALF_EVEN);
        } else if (pointType.equals("服务费-总金额")) {
            //现金金额 = 充值账户币/(1-返点/100)
            rebatePolicy = BigDecimal.ONE.subtract(returnPoint.divide(new BigDecimal(100))).setScale(3, RoundingMode.HALF_EVEN);
        } else if (pointType.equals("服务费-充值金额")) {
            //现金金额 = 充值账户币(1+返点/100)
            rebatePolicy = BigDecimal.ONE.add(returnPoint.divide(new BigDecimal(100))).setScale(3, RoundingMode.HALF_EVEN);
        } else {
            log.error("获取账户信息时，返点类型异常，无法获取到返点类型！");
        }
        return rebatePolicy;
    }
    /**
     * 计算利润（退款时，这个结果取相反数）
     * 客户实付-代理商实付 * 对私利润系数 - 客户后返 = 客户实付 - 代理商实付 * 对私利润系数 - (客户实付 - 客户总返) = 客户总返 - 代理商实付*对私利润系数
     * @param agentPaymentAmount 代理商实付
     * @param profitCoefficient 利润系数（对公时传1，对私需要传）
     * @param payAmount 交易金额
     * @param totalPoint 广告账户总返（前+后）
     * @param rebateTypeName 客户返点类型
     * @return
     */
    public static BigDecimal companyProfit(BigDecimal agentPaymentAmount, BigDecimal profitCoefficient, BigDecimal payAmount, BigDecimal totalPoint, String rebateTypeName) {
        return getPostReturnAmount(rebateTypeName, totalPoint, payAmount).subtract(agentPaymentAmount.multiply(profitCoefficient));
    }
}

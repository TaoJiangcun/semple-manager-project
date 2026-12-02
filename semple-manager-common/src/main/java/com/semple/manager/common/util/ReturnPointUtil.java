package com.semple.manager.common.util;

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


    /***
     * 根据返点类型计算返点后金额
     * @author aofaming
     * @date 2024/5/28 13:50
       * @param pointType  返点类型
 * @param returnPoint  返点
 * @param amount  返点前金额
       * @return BigDecimal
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
}

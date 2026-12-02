package com.semple.manager.utils.util;

import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

public class BuildMsgUtil {

    public static String buildRechargeFailMsg(List<Long> advIds, String msg) {
        if (advIds.size() > 1) {
            return StringUtils.isBlank(msg) ? "充值失败，请联系销售处理！" : msg;
        } else if (advIds.size() == 1) {
            String rechargeFailMsg = StringUtils.isBlank(msg) ? "充值失败，请联系销售处理！" : msg;
            rechargeFailMsg += "\n";
            return  rechargeFailMsg+ "账户ID：  " + advIds.get(0) + "";
        } else {
            return StringUtils.isBlank(msg) ? "充值失败，请联系销售处理！" : msg;
        }
    }


    public static String buildXhsRechargeFailMsg(List<Map<String, String>> advIds, String msg) {
        if (advIds.size() > 1) {
            return StringUtils.isBlank(msg) ? "充值失败，请联系销售处理！" : msg;
        } else if (advIds.size() == 1) {
            String rechargeFailMsg = StringUtils.isBlank(msg) ? "充值失败，请联系销售处理！" : msg;
            rechargeFailMsg += "\n";
            return  rechargeFailMsg+ "子账户ID：  " + advIds.get(0).get("subAdvertiserId") + "\n子账户名称："+advIds.get(0).get("subAdvertiserName");
        } else {
            return StringUtils.isBlank(msg) ? "充值失败，请联系销售处理！" : msg;
        }
    }


    public static String buildRefundFailMsg(List<Long> advIds, String msg) {
        if (advIds.size() > 1) {
            return StringUtils.isBlank(msg) ? "退款失败，请联系销售处理！" : msg;
        } else if (advIds.size() == 1) {
            String refundFailMsg = StringUtils.isBlank(msg) ? "退款失败，请联系销售处理！" : msg;
            refundFailMsg += "\n";
            return  refundFailMsg+ "账户ID：  " + advIds.get(0) + "";
        } else {
            return StringUtils.isBlank(msg) ? "退款失败，请联系销售处理！" : msg;
        }
    }


    public static String buildXhsRefundFailMsg(List<Map<String, String>> advIds, String msg) {
        if (advIds.size() > 1) {
            return StringUtils.isBlank(msg) ? "退款失败，请联系销售处理！" : msg;
        } else if (advIds.size() == 1) {
            String refundFailMsg = StringUtils.isBlank(msg) ? "退款失败，请联系销售处理！" : msg;
            refundFailMsg += "\n";
            return  refundFailMsg+ "子账户ID：  " + advIds.get(0).get("subAdvertiserId") + "\n子账户名称："+advIds.get(0).get("subAdvertiserName");
        } else {
            return StringUtils.isBlank(msg) ? "退款失败，请联系销售处理！" : msg;
        }
    }


    public static String buildTransferFailMsg(List<Long> advIds, String msg) {
        if (advIds.size() > 1) {
            return StringUtils.isBlank(msg) ? "转账失败，请联系销售处理！" : msg;
        } else if (advIds.size() == 1) {
            String transferFailMsg = StringUtils.isBlank(msg) ? "转账失败，请联系销售处理！" : msg;
            transferFailMsg += "\n";
            return  transferFailMsg+ "账户ID： " + advIds.get(0) + "";
        } else {
            return StringUtils.isBlank(msg) ? "转账失败，请联系销售处理！" : msg;
        }
    }
}

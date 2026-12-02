package com.semple.manager.common.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @ClassName MsgMatcherUtil
 * @Description 消息匹配
 * @Author aofaming
 * @Date 2024/1/6 16:58
 * @Version 1.0
 */
public class MsgMatcherUtil {


    //充值格式




    /***
     *
     * @author 充值消息匹配
     * @date 2024/1/6 17:03
       * @param source
     * @param clientName
       * @return boolean
     */
    public static boolean wxRechargeMsgMatch(String source) {
        if (isPendingAccountRechargeOrder(source)) {
            return true;
        }
//        String regx = "【账户充值】账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+充值金额(\\：|\\:){1}(\\d|\\.)*\\@".concat(clientName).concat("(\\ |)*");
//        Pattern pattern = Pattern.compile(regx);
//        Matcher matcher = pattern.matcher(source.trim());
//        if (matcher.matches()) {
//            return true;
//        } else {
//            return false;
//        }

//        if(source.contains("【账户充值】")&&source.contains("账户ID")&&source.contains("充值金额")&&source.contains("@"+clientName)){
        if(source.contains("【账户充值】")&&source.contains("账户ID")&&source.contains("充值金额")){
            return true;
        }else {
            return false;
        }

    }

    private static boolean isPendingAccountRechargeOrder(String source) {
        if (source == null) {
            return false;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        // 普通账户分支排在小红书前，必须避免将子账户/投放账户消息误识别。
        return compact.contains("【你有一个待处理订单】")
                && Pattern.compile("交易类型[:：]【充值】").matcher(compact).find()
                && !compact.contains("子账户ID") && !compact.contains("子账号ID")
                && !compact.contains("投放账户ID") && !compact.contains("投放账号ID")
                && Pattern.compile("账户ID[:：]").matcher(compact).find()
                && compact.contains("充值金额");
    }

    /** 只提取普通账户ID与充值金额，后续沿用原有充值处理。 */
    public static String normalizeAccountRechargeOrder(String source) {
        if (!isPendingAccountRechargeOrder(source)) {
            return source;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        Matcher matcher = Pattern.compile("账户ID[:：](\\d+)充值金额[:：](\\d+(?:\\.\\d+)?)(?=应付金额[:：]|$)").matcher(compact);
        if (!matcher.find()) {
            return ""; // 禁止原解析器从畸形金额中提取部分数字，交由原格式错误提示处理。
        }
        return "【账户充值】账户ID:" + matcher.group(1) + "充值金额:" + matcher.group(2);
    }

    /**
     * 小红书充值消息匹配
     * @param source
     * @param clientName
     * @return
     */
    public static boolean wxXhsRechargeMsgMatch(String source) {
        if (isXhsPendingRechargeOrder(source)) {
            return true;
        }
        if ((source.contains("【账户充值】") && source.contains("投放账号ID") && source.contains("金额")) ||
                (source.contains("【账户充值】") && source.contains("子账号ID") && source.contains("金额"))){
            return true;
        } else {
            return false;
        }
    }

    private static boolean isXhsPendingRechargeOrder(String source) {
        if (source == null) {
            return false;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        return compact.contains("【你有一个待处理订单】")
                && Pattern.compile("交易类型[:：]【充值】").matcher(compact).find()
                && compact.contains("子账户ID") && compact.contains("充值金额");
    }

    /** 将待处理订单转换为已有子账号充值格式，不使用投放账户ID或应付金额。 */
    public static String normalizeXhsRechargeOrder(String source) {
        if (!isXhsPendingRechargeOrder(source)) {
            return source;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        Matcher matcher = Pattern.compile("子账户ID[:：]([a-zA-Z0-9]+).*?充值金额[:：](\\d+(?:\\.\\d+)?)(?=应付金额[:：]|$)").matcher(compact);
        if (!matcher.find()) {
            return source; // 保留原文，交由原有解析失败提示处理。
        }
        return "【账户充值】子账号ID:" + matcher.group(1) + "金额:" + matcher.group(2);
    }


    /****
     * 钱包充值 消息匹配
     * @param source
     * @param clientName
     * @return
     */
    public static boolean wxWalletRechargeMsgMatch(String source) {
        if(source.contains("【钱包充值】")&&source.contains("钱包ID")&&source.contains("充值金额")){
            return true;
        }else {
            return false;
        }
    }

    /****
     * 钱包退款 消息匹配
     * @param source
     * @param clientName
     * @return
     */
    public static boolean wxWalletRefundMsgMatch(String source) {
        if(source.contains("【钱包退款】")&&source.contains("钱包ID")&&source.contains("退款金额")){
            return true;
        }else {
            return false;
        }
    }


    /***
     * 腾讯钱包充值消息匹配
     * @param source
     * @return
     */
    public static boolean txWalletRechargeMsgMatch(String source) {
        if(source.contains("【钱包充值】")&&source.contains("钱包ID")&&source.contains("充值金额")){
            return true;
        }else {
            return false;
        }
    }

    /***
     * 腾讯钱包退款消息匹配
     * @param source
     * @return
     */
    public static boolean txWalletRefundMsgMatch(String source) {
        if(source.contains("【钱包退款】")&&source.contains("钱包ID")&&source.contains("退款金额")){
            return true;
        }else {
            return false;
        }
    }



    public static boolean wxWalletQueryAccountBalanceMsgMatch(String source) {
        if(source.contains("【钱包账户余额查询】")&&source.contains("钱包ID")){
            return true;
        }else {
            return false;
        }
    }

    public static void main(String[] args) {

        String message = "【主体开票余额查询】\n查询时间:2025-04-02\n主体名称:广州国科智联医药科技有限公司\n主体名称:爱乐汇文化艺术(北京)有限公司";

        String queryTime = null;
        List<String> subjectNames = new ArrayList<>();

        // 提取查询时间
        Pattern timePattern = Pattern.compile("查询时间(\\：|\\:)([^\n]+)");
        Matcher timeMatcher = timePattern.matcher(message);
        if (timeMatcher.find()) {
            queryTime = timeMatcher.group(2).trim();
        }

        // 提取所有主体名称
        Pattern namePattern = Pattern.compile("主体名称(\\：|\\:)([^\n]+)");
        Matcher nameMatcher = namePattern.matcher(message);
        while (nameMatcher.find()) {
            subjectNames.add(nameMatcher.group(2).trim());
        }




        // 输出结果
        System.out.println("查询时间: " + queryTime);
        System.out.println("主体名称: " + subjectNames);

        System.out.printf("判断查询时间是否为2025年3月及以后的月份："+isValidTime(queryTime));
    }

    /**
     * 判断查询时间是否在 2025年3月及以后
     * @param time 格式为 "yyyy-M" 或 "yyyy-MM"，例如 "2026-1"
     * @return true 如果时间 >= 2025年3月
     */
    private static boolean isValidTime(String time) {
        try {
            // 分割年份和月份
            String[] parts = time.split("-");
            int year = Integer.parseInt(parts[0].trim());
            int month = Integer.parseInt(parts[1].trim());

            // 判断年份和月份
            if (year > 2025) {
                return true;
            } else if (year == 2025) {
                return month >= 3;
            } else {
                return false;
            }
        } catch (NumberFormatException e) {
            // 格式解析失败，视为无效
            return false;
        }
    }

    /***
     * 账户退款 消息匹配
     * @author aofaming
     * @date 2024/1/8 17:06
       * @param source
     * @param clientName
       * @return boolean
     */
    public static boolean wxRefundMsgMatch(String source){
        if (isPendingAccountRefundOrder(source)) {
            return true;
        }
        if(source.contains("【账户退款】")&&source.contains("账户ID")&&source.contains("退款金额")&&!source.contains("退款返点")&&!source.contains("退款返点类型")){
            return true;
        }else {
            return false;
        }
    }

    private static boolean isPendingAccountRefundOrder(String source) {
        if (source == null) {
            return false;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        return compact.contains("【你有一个待处理订单】")
                && Pattern.compile("交易类型[:：]【退款】").matcher(compact).find()
                && !compact.contains("子账户ID") && !compact.contains("子账号ID")
                && !compact.contains("投放账户ID") && !compact.contains("投放账号ID")
                && !compact.contains("退款返点")
                && Pattern.compile("账户ID[:：]").matcher(compact).find()
                && compact.contains("退款金额");
    }

    /** 普通账户待处理退款订单只取退款金额，不使用实退金额。 */
    public static String normalizeAccountRefundOrder(String source) {
        if (!isPendingAccountRefundOrder(source)) {
            return source;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        Matcher matcher = Pattern.compile("账户ID[:：](\\d+)退款金额[:：](\\d+(?:\\.\\d+)?)(?=实退金额[:：]|$)").matcher(compact);
        if (!matcher.find()) {
            return ""; // 交由原格式错误提示处理，不能从错误金额中截取部分数字。
        }
        return "【账户退款】账户ID:" + matcher.group(1) + "退款金额:" + matcher.group(2);
    }

    /**
     * 小红书账户退款
     * @param source
     * @param clientName
     * @return
     */
    public static boolean wxXhsRefundMsgMatch(String source){
        if (isXhsPendingRefundOrder(source)) {
            return true;
        }
        if((source.contains("【账户退款】")&&source.contains("投放账号ID")&&source.contains("金额"))||
                (source.contains("【账户退款】")&&source.contains("子账号ID")&&source.contains("金额"))){
            return true;
        }else {
            return false;
        }
    }

    private static boolean isXhsPendingRefundOrder(String source) {
        if (source == null) {
            return false;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        return compact.contains("【你有一个待处理订单】")
                && Pattern.compile("交易类型[:：]【退款】").matcher(compact).find()
                && compact.contains("子账户ID") && compact.contains("退款金额");
    }

    /** 将待处理退款订单转换为已有子账号退款格式，不使用投放账户ID或应退金额。 */
    public static String normalizeXhsRefundOrder(String source) {
        if (!isXhsPendingRefundOrder(source)) {
            return source;
        }
        String compact = source.replaceAll("[\\s\\p{Z}]", "");
        Matcher matcher = Pattern.compile("子账户ID[:：]([a-zA-Z0-9]+).*?退款金额[:：](\\d+(?:\\.\\d+)?)(?=应退金额[:：]|$)").matcher(compact);
        if (!matcher.find()) {
            return source; // 保留原文，交由原有解析失败提示处理。
        }
        return "【账户退款】子账号ID:" + matcher.group(1) + "金额:" + matcher.group(2);
    }

    /***
     * 退备款 有返点消息匹配
     * @author aofaming
     * @date 2024/1/17 16:18
       * @param source 
 * @param clientName 
       * @return boolean 
     */
    public static boolean wxRefundAndReturnPMsgMatch(String source,String clientName){
//        String regx = "【账户退款】账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+退款金额(\\：|\\:){1}(\\d|\\.)*退款返点(\\：|\\:){1}(\\d|\\.)*退款返点类型(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\-)*\\@".concat(clientName).concat("(\\ |)*");
//        Pattern pattern = Pattern.compile(regx);
//        Matcher matcher = pattern.matcher(source.trim());
//        if (matcher.matches()) {
//            return true;
//        } else {
//            return false;
//        }
//        if(source.contains("【账户退款】")&&source.contains("账户ID")&&source.contains("退款金额")
//                &&source.contains("退款返点")&&source.contains("退款返点类型")&&source.contains("@"+clientName)){
            if(source.contains("【账户退款】")&&source.contains("账户ID")&&source.contains("退款金额")
                    &&source.contains("退款返点")&&source.contains("退款返点类型")){
            return true;
        }else {
            return false;
        }
    }


    /***
     * 账户退款&退现金 消息匹配
     * @author aofaming
     * @date 2024/1/8 17:13
       * @param source 
 * @param clientName 
       * @return boolean 
     */
    public static boolean wxRefundAndCashMsgMatch(String source,String clientName){
        String regx = "【账户退款&退现金】账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+退款金额(\\：|\\:){1}(\\d|\\.)*退款银行卡名称(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\（|\\）){0,}退款银行卡卡号(\\：|\\:){1}\\d+退款银行卡开户行(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}\\@".concat(clientName).concat("(\\ |)*");
        Pattern pattern = Pattern.compile(regx);
        Matcher matcher = pattern.matcher(source.trim());
        if (matcher.matches()) {
            return true;
        } else {
            return false;
        }
    }

    /***
     * 退现金消息匹配
     * @author aofaming
     * @date 2024/1/8 17:14
       * @param source 
 * @param clientName 
       * @return boolean 
     */
    public static boolean wxCashMsgMatch(String source,String clientName){
        String regx = "【退现金】退款金额(\\：|\\:){1}(\\d|\\.)*退款银行卡名称(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\（|\\）){0,}退款银行卡卡号(\\：|\\:){1}\\d+退款银行卡开户行(\\：|\\:){1}([\\u4e00-\\u9fa5]|\\（|\\）|\\-){0,}\\@".concat(clientName).concat("(\\ |)*");
        Pattern pattern = Pattern.compile(regx);
        Matcher matcher = pattern.matcher(source.trim());
        if (matcher.matches()) {
            return true;
        } else {
            return false;
        }
    }

    /****
     * 绑定客户消息匹配
     * @author aofaming
     * @date 2024/1/29 11:18
       * @param source 
 * @param clientName 
       * @return boolean 
     */
    public static boolean userBindingMsgMatch(String source){
//        String regx = "【绑定客户】客户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+\\@".concat(clientName).concat("(\\ |)*");
//        Pattern pattern = Pattern.compile(regx);
//        Matcher matcher = pattern.matcher(source.trim());
//        if (matcher.matches()) {
//            return true;
//        } else {
//            return false;
//        }
//        if(source.contains("【绑定客户】")&&source.contains("客户ID")&&source.contains("@"+clientName)){
        if(source.contains("【绑定客户】")&&source.contains("客户ID")){
            return true;
        }else {
            return false;
        }
    }



    /****
     * 绑定代理商消息匹配
     * @author aofaming
     * @date 2024/1/29 11:18
     * @param source
     * @param clientName
     * @return boolean
     */
    public static boolean agentBindingMsgMatch(String source){
        if(source.contains("【绑定代理商】")&&(source.contains("代理商ID")||source.contains("代理商Id")||source.contains("代理商id"))){
            return true;
        }else {
            return false;
        }
    }

    /**
     * 绑定小红书客户
     * @param source
     * @param clientName
     * @return
     */
    public static boolean userBindingXhsMsgMatch(String source,String clientName){
       if(source.contains("【绑定小红书客户】")&&source.contains("客户ID")){
            return true;
        }else {
            return false;
        }
    }


    private static final String ANNUAL_VIOLATION_SCORE_TITLE = "【年度违规积分查询】";
    private static final Pattern ANNUAL_VIOLATION_SCORE = Pattern.compile(
            ANNUAL_VIOLATION_SCORE_TITLE + "\\s*(?:账户\\h*ID\\h*[:：]\\h*([0-9]+)\\s*年度\\h*[:：]\\h*([1-9][0-9]{3})"
                    + "|年度\\h*[:：]\\h*([1-9][0-9]{3})\\s*账户\\h*ID\\h*[:：]\\h*([0-9]+))\\s*");

    public static boolean annualViolationScoreMsgMatch(String source) {
        return source.contains(ANNUAL_VIOLATION_SCORE_TITLE);
    }

    public static Matcher annualViolationScoreFields(String source) {
        return ANNUAL_VIOLATION_SCORE.matcher(source.strip());
    }

    public static boolean queryAccountBalanceMsgMatch(String source) {
        if (source.contains("【广告账户余额查询】") && source.contains("账户ID") && source.indexOf("投放") == -1) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean queryXhsAccountBalanceMsgMatch(String source) {
        if (source.contains("【广告账户余额查询】") && (source.contains("投放账号ID") || source.contains("子账号ID"))) {
            return true;
        } else {
            return false;
        }
    }



    /****
     * 转账消息匹配
     * @author aofaming
     * @date 2024/5/13 16:06
       * @param source 
 * @param clientName 
       * @return boolean 
     */
    public static boolean transferTransationMsgMatch(String source){
        if(source.contains("【账户转账】")&&source.contains("转出账户ID")&&source.contains("转入账户ID")&&source.contains("转入金额")){
            return true;
        }else {
            return false;
        }
    }


    /***
     * 资金账户余额查询消息匹配
     * @param source
     * @param clientName
     * @return
     */
    public static boolean reserverFundSelectMsgMatch(String source) {
        if (source.contains("【备款账户余额查询】")) {
            return true;
        } else {
            return false;
        }
    }


    /***
     * 查询主体发票金额消息匹配
     * @author aofaming
     * @date 2024/5/13 16:06
     * @param source
     * @param clientName
     * @return boolean
     */
    public static boolean querySubjectInvoiceAmountMsgMatch(String source) {
        if (source.contains("【主体开票余额查询】")&&source.contains("查询时间")&&source.contains("主体名称")) {
            return true;
        } else {
            return false;
        }
    }


    /***
     * 查询客户主体开票余额消息匹配
     * @author aofaming
     * @date 2024/5/13 16:06
     * @param source
     * @param clientName
     * @return boolean
     */
    public static boolean queryCustSubjectInvoiceAmountMsgMatch(String source) {
        if (source.contains("【开票余额查询】")&&source.contains("查询时间")) {
            return true;
        } else {
            return false;
        }
    }


    /****
     * 转账消息匹配
     * @author aofaming
     * @date 2024/5/13 16:06
     * @param source
     * @param clientName
     * @return boolean
     */
    public static boolean resverFundSelectMsgMatch(String source,String clientName){
        if(source.contains("【备款账户选择】")&&source.contains("收款账户ID")
                &&(source.contains("备款1（对公）")||source.contains("备款2（对私）")||source.contains("备款1(对公)")||source.contains("备款2(对私)"))){
            return true;
        }else {
            return false;
        }
    }



    /***
     * 获取匹配内容
     * @author aofaming
     * @date 2023/12/29 9:46
     * @param regex
     * @param source
     * @return String
     */
    public static String getMatcher(String regex, String source) {
        String result = "";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(source);
        while (matcher.find()) {
            result = matcher.group();
        }
        return result;
    }


    /***
     * 获取多个匹配内容
     * @author aofaming
     * @date 2023/12/29 9:46
     * @param regex
     * @param source
     * @return String
     */
    public static List<String> getMatchers(String regex, String source) {
        String result = "";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(source);
        List<String> tagetList = new ArrayList();
        while (matcher.find()) {
            result = matcher.group();
            tagetList.add(result);
        }
        return tagetList;
    }






}

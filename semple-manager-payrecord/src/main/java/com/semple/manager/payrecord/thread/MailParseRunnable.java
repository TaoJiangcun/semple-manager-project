package com.semple.manager.payrecord.thread;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.semple.common.core.constants.BaseConstant;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.payrecord.bean.CustomerPayAcct;
import com.semple.manager.payrecord.bean.RecipientInfo;
import com.semple.manager.payrecord.bean.SysUser;
import com.semple.manager.payrecord.mapper.CustomerPayAcctMapper;
import com.semple.manager.payrecord.mapper.RecipientInfoMapper;
import com.semple.manager.payrecord.mapper.SysUserMapper;
import com.semple.manager.payrecord.service.CustomerPayRecordService;
import com.semple.manager.payrecord.util.FeishuMsgTemplateUtil;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @ClassName MailParseRunnable
 * @Description 邮件解析线程
 * @Author aofaming
 * @Date 2024/11/13 16:55
 * @Version 1.0
 */
@Slf4j
public class MailParseRunnable implements Runnable {


    private RecipientInfoMapper recipientInfoMapper;


    private CustomerPayAcctMapper customerPayAcctMapper;


    private SysUserMapper sysUserMapper;

    private CustomerPayRecordService customerPayRecordService;


    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    Map<String, Object> resultMap;


    private RedisUtils redisUtils;


    private String messageId;

    private String mailAcct;


    public MailParseRunnable(Map<String, Object> resultMap, RecipientInfoMapper recipientInfoMapper,
                             CustomerPayRecordService customerPayRecordService, RedisUtils redisUtils, CustomerPayAcctMapper customerPayAcctMapper,
                             SysUserMapper sysUserMapper, FeishuMsgTemplateUtil feishuMsgTemplateUtil,String messageId,String mailAcct) {
        this.resultMap = resultMap;
        this.recipientInfoMapper = recipientInfoMapper;
        this.customerPayRecordService = customerPayRecordService;
        this.redisUtils = redisUtils;
        this.customerPayAcctMapper = customerPayAcctMapper;
        this.sysUserMapper = sysUserMapper;
        this.feishuMsgTemplateUtil = feishuMsgTemplateUtil;
        this.messageId = messageId;
        this.mailAcct = mailAcct;
    }

    @Override
    public void run() {
        try {
            String collectAcctNo = String.valueOf(resultMap.get("collectAccount"));
            String collectAcctName = String.valueOf(resultMap.get("collectName"));
            String payAcctNo = String.valueOf(resultMap.get("payAccount"));
            String payAcctName = String.valueOf(resultMap.get("payAccountName"));
            BigDecimal amount = (BigDecimal) resultMap.get("amount");
            String receiptTime = String.valueOf(resultMap.get("receiptTime"));
            BigDecimal balance = (BigDecimal) resultMap.get("balance");
            String serialNum = null;
            if (resultMap.containsKey("serialNum") && resultMap.get("serialNum") != null) {
                serialNum = String.valueOf(resultMap.get("serialNum"));
            }
            if (collectAcctNo.length() == 4) {
                List<RecipientInfo> recipientList = recipientInfoMapper.getByNameAndNum(collectAcctName, collectAcctNo);
                if (!CollectionUtils.isEmpty(recipientList)) {
                    collectAcctNo = recipientList.get(0).getBankCardNum();
                }
            }
            if (StringUtils.isEmpty(collectAcctName) && !StringUtils.isEmpty(collectAcctNo)) {
                QueryWrapper recipientQuery = new QueryWrapper();
                recipientQuery.eq("account_type_code", BaseConstant.BUSINESS_TYPE_BUSINESS);
                recipientQuery.eq("bank_card_num", collectAcctNo);
                recipientQuery.eq("deleted", BaseConstant.ENABLE);
                List<RecipientInfo> recipientList = recipientInfoMapper.selectList(recipientQuery);
                if (CollectionUtils.isEmpty(recipientList)) {
                    log.error("未查到收款账户，收款账号 {}", collectAcctNo);
                    return;
                } else {
                    collectAcctName = recipientList.get(0).getReceiptName();
                }
            }
            if (payAcctNo.length() == 4) {
                payAcctName = payAcctName.replaceAll("\\（", "\\(").replaceAll("\\）", "\\)");
                List<CustomerPayAcct> customerPayAcctList = customerPayAcctMapper.getByNameAndNum(payAcctName, payAcctNo);
                if (CollectionUtils.isEmpty(customerPayAcctList)) {
                    if (!redisUtils.exists("cust:pay:sendMsgFlag:" + payAcctNo + ":" + receiptTime)) {
                        //未匹配到打款账户则发送飞书消息
                        QueryWrapper recipientQuery = new QueryWrapper();
                        recipientQuery.eq("account_type_code", BaseConstant.BUSINESS_TYPE_BUSINESS);
                        recipientQuery.eq("bank_card_num", collectAcctNo);
                        recipientQuery.eq("deleted", BaseConstant.ENABLE);
                        List<RecipientInfo> recipientList = recipientInfoMapper.selectList(recipientQuery);
                        if (CollectionUtils.isEmpty(recipientList)) {
                            log.error("未查到收款账户，收款账号 {}", collectAcctNo);
                            return;
                        }
                        //发送飞书消息
                        List<String> headIdList = recipientList.stream()
                                .map(RecipientInfo::getHeadId)
                                .filter(org.apache.commons.lang3.StringUtils::isNotEmpty)
                                .flatMap(orderSource -> Arrays.stream(orderSource.split(",")))
                                .map(String::trim)
                                .distinct()
                                .collect(Collectors.toList());
                        List<SysUser> recipientHeadUsers = sysUserMapper.selectBatchIds(headIdList);
                        if (!CollectionUtils.isEmpty(recipientHeadUsers)) {
                            for (SysUser recipientHeadUser : recipientHeadUsers) {
                                feishuMsgTemplateUtil.custPayNotMatchPayAcctMsg(recipientHeadUser.getCorporateId(), payAcctName, payAcctNo, collectAcctName, collectAcctNo, amount, receiptTime, recipientHeadUser.getOpenUserId());
                            }
                            log.info("发送未匹配到打款消息成功!,payAcctNo:{},payAcctName:{},receiptTime:{}", payAcctNo, payAcctName, receiptTime);
                            redisUtils.set("cust:pay:sendMsgFlag:" + payAcctNo + ":" + receiptTime, "1", 2 * 60 * 60 * 24);
                        }
                        return;
                    } else {
                        //已发送飞书消息不予处理
                        return;
                    }
                } else if (customerPayAcctList.size() > 1) {
                    if (!redisUtils.exists("cust:pay:sendMsgFlag:" + payAcctNo + ":" + receiptTime)) {
                        //匹配到多个打款账户则发送飞书消息
                        QueryWrapper recipientQuery = new QueryWrapper();
                        recipientQuery.eq("account_type_code", BaseConstant.BUSINESS_TYPE_BUSINESS);
                        recipientQuery.eq("bank_card_num", collectAcctNo);
                        recipientQuery.eq("deleted", BaseConstant.ENABLE);
                        List<RecipientInfo> recipientList = recipientInfoMapper.selectList(recipientQuery);
                        if (CollectionUtils.isEmpty(recipientList)) {
                            log.error("未查到收款账户，收款账号 {}", collectAcctNo);
                            return;
                        }
                        //发送飞书消息
                        List<String> headIdList = recipientList.stream()
                                .map(RecipientInfo::getHeadId)
                                .filter(org.apache.commons.lang3.StringUtils::isNotEmpty)
                                .flatMap(orderSource -> Arrays.stream(orderSource.split(",")))
                                .map(String::trim)
                                .distinct()
                                .collect(Collectors.toList());
                        List<SysUser> recipientHeadUsers = sysUserMapper.selectBatchIds(headIdList);
                        if (!CollectionUtils.isEmpty(recipientHeadUsers)) {
                            for (SysUser recipientHeadUser : recipientHeadUsers) {
                                feishuMsgTemplateUtil.custPayMatchManyPayAcctMsg(recipientHeadUser.getCorporateId(), customerPayAcctList, payAcctName, collectAcctName, collectAcctNo, amount, receiptTime, recipientHeadUser.getOpenUserId());
                            }
                            log.info("发送匹配到多个打款消息成功!,payAcctNo:{},payAcctName:{},receiptTime:{}", payAcctNo, payAcctName, receiptTime);
                            redisUtils.set("cust:pay:sendMsgFlag:" + payAcctNo + ":" + receiptTime, "1", 2 * 60 * 60 * 24);
                        }
                        return;
                    } else {
                        //已发送飞书消息不予处理
                        return;
                    }
                } else {
                    CustomerPayAcct  customerPayAcct =customerPayAcctList.get(0);
                    payAcctNo =  customerPayAcct.getBankNo();
                }
            }
            customerPayRecordService.addCustPayRecord(payAcctName, payAcctNo, collectAcctName, collectAcctNo, amount, receiptTime, serialNum, balance,messageId,mailAcct);
        } catch (Exception e) {
            log.error("解析邮件内容异常，异常信息：{}", ExceptionUtils.getStackTrace(e));
        }
    }


    /***
     * 获取招商银行邮件内容
     * @author aofaming
     * @date 2023/12/29 9:51
     * @param mailText
     * @return Map<Object>
     */
    public Map<String, Object> getCmbcContent(String mailText) {
        String collectRegex = "贵公司的账户\\d*\\D*，";

        String sendDatetRegex = "于\\d{8}\\-\\d{6}";
        String amountRegex = "收到人民币((\\d|\\,)*\\.\\d|\\d)*，";
        String payRegex = "付方账户为\\d*\\D*，";

        Map<String, Object> resultMap = new HashMap<String, Object>();

        String reAccount = getMatcher(collectRegex, mailText).replace("贵公司的账户", "").replace("，", "");
        String collectAccountNameRegex = "\\(([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}\\)";
        String collectAccountRegex = "\\d+";
        String collectAccountName = getMatcher(collectAccountNameRegex, reAccount).replace("(", "").replace(")", "");
        String collectAccount = getMatcher(collectAccountRegex, reAccount);
        resultMap.put("collectName", collectAccountName);
        resultMap.put("collectAccount", collectAccount);

        String senddate = getMatcher(sendDatetRegex, mailText).replace("于", "");

        String receiptTime = "";
        if (!StringUtils.isEmpty(senddate)) {
            receiptTime = DateUtils.strDateFormat(senddate, DateUtils.DATETIME_FORMAT_YANDT, DateUtils.DATETIME_FORMAT);
        }
        resultMap.put("receiptTime", receiptTime);

        String amount = getMatcher(amountRegex, mailText).replace("收到人民币", "").replace("，", "");

        BigDecimal amt = new BigDecimal(amount.replaceAll(",", ""));
        resultMap.put("amount", amt);

        String payAccountStr = getMatcher(payRegex, mailText).replace("付方账户为", "").replace("，", "");

        String payAccountNameRegex = "\\(([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}\\)";
        String payAccountRegex = "\\d+";
        String payAccountName = getMatcher(payAccountNameRegex, payAccountStr).replace("(", "").replace(")", "");
        String payAccount = getMatcher(payAccountRegex, payAccountStr);
        resultMap.put("payAccountName", payAccountName);
        resultMap.put("payAccount", payAccount);
        return resultMap;
    }


    /***
     * 获取工商银行邮件内容
     * @author aofaming
     * @date 2023/12/29 9:52
     * @param mailText
     * @return Map<Object>
     */
    public Map<String, Object> getCnbcContent(String mailText) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String businessTypeRegx = "【(收款|付款)】";
        String businessTypeStr = getMatcher(businessTypeRegx, mailText);
        String businessType = businessTypeStr.replace("【", "").replace("】", "");

        if (businessType.equals("付款")) {
            log.info("邮件为付款邮件，不予处理!");
            return null;
        }

        String collectRegex = "【收款】【([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}】";
        String collectNameRegex = "【\\D*】";
        String collectNameStr = getMatcher(collectRegex, mailText);
        String collectName = getMatcher(collectNameRegex, collectNameStr).replace("【", "").replace("】", "").replace("收款", "");


        resultMap.put("collectName", collectName);
        String tranTimeStrRegex = "交易时间：([0-9]|年|月|日|时|分)*";
        String tranTimeRegex = "([0-9]|年|月|日|时|分)+";
        String tranTimeStr = getMatcher(tranTimeStrRegex, mailText);
        String tranTime = getMatcher(tranTimeRegex, tranTimeStr);
        String receiptTime = "";
        if (!StringUtils.isEmpty(tranTime)) {
            receiptTime = DateUtils.strDateFormat(tranTime, DateUtils.DATETIME_FORMAT_CHINESE, DateUtils.DATETIME_FORMAT_ZEROS);
        }
        resultMap.put("receiptTime", receiptTime);
        String collectAccountStrRegex = "账号后四位：\\d*";
        String collectAccountRegex = "\\d+";
        String collectAccountStr = getMatcher(collectAccountStrRegex, mailText);
        String collectAccount = getMatcher(collectAccountRegex, collectAccountStr);
        resultMap.put("collectAccount", collectAccount);
        String serialNumStrRegex = "流水号：\\d*";
        String serialNumStr = getMatcher(serialNumStrRegex, mailText);
        String serialNum = getMatcher(collectAccountRegex, serialNumStr);

        resultMap.put("serialNum", serialNum);
        String amountStrRegex = "金额：【CNY】(\\d|\\,)*\\.\\d*";
        String amountRegex = "(\\d|\\,)*\\.\\d*";
        String amountStr = getMatcher(amountStrRegex, mailText);
        String amount = getMatcher(amountRegex, amountStr);
//        Double amt = Double.parseDouble(amount.replaceAll(",", ""));
        BigDecimal amt = new BigDecimal(amount.replaceAll(",", ""));
        resultMap.put("amount", amt);

        String payNameStrRegex = "付款人名称：([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}";
        String payNameStr = getMatcher(payNameStrRegex, mailText);
        String payName = payNameStr.replace("付款人名称：", "").replaceAll("\\s|\\n", "");
        payName = payName.trim();

        resultMap.put("payAccountName", payName);
        String payAccountStrRegex = "付款人账号：\\d*";
        String payAccountStr = getMatcher(payAccountStrRegex, mailText);
        log.info("payAccountStr:{}", payAccountStr);
        String payAccount = payAccountStr.replace("付款人账号：", "").trim();

        resultMap.put("payAccount", payAccount);
        return resultMap;
    }


    /***
     * 获取招商银行邮件内容
     * @author aofaming
     * @date 2023/12/29 9:51
     * @param mailText
     * @return Map<Object>
     */
    public Map<String, Object> getCmbcUpdateContent(String mailText) {


        String businessTypeRegx = "业务类型：(收款|付款)";
        String businessTypeStr = getMatcher(businessTypeRegx, mailText);
        String businessType = businessTypeStr.replace("业务类型：", "");
        if (businessType.equals("付款")) {
            log.info("邮件为付款邮件，不予处理!");
            return null;
        }

        String collectNameRegex = "收方名称：([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}交易时间：";

        String payRegex = "付方账号：\\d+";

        Map<String, Object> resultMap = new HashMap<String, Object>();

        String reAccount = getMatcher(collectNameRegex, mailText).replace("收方名称：", "").replace("交易时间：", "");

        String payAccountStr = getMatcher(payRegex, mailText);

        String payAccount = getMatcher("\\d+", payAccountStr);

        String payNameRegx = "付方名称：([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}收方账号：";

        String payName = getMatcher(payNameRegx, mailText).replace("付方名称：", "").replace("收方账号：", "");


        String collectAccountStrRegex = "收方账号：\\d+";
        String collectAccountStr = getMatcher(collectAccountStrRegex, mailText);
        String collectAccount = getMatcher("\\d+", collectAccountStr);

        String sendtimeStrRegx = "交易时间：([0-9]|\\:|\\-)*";
        String sendTime = getMatcher(sendtimeStrRegx, mailText).replace("交易时间：", "");

        String receiptTime = "";
        if (!StringUtils.isEmpty(sendTime)) {
            receiptTime = DateUtils.strDateFormat(sendTime, DateUtils.DATETIME_FORMAT_NOBLANK, DateUtils.DATETIME_FORMAT);
        }
        String amountStrRegx = "交易金额：\\￥(\\d|\\,)*\\.\\d*";
        String amount = getMatcher(amountStrRegx, mailText).replace("交易金额：￥", "");

        BigDecimal amt = new BigDecimal(amount.replaceAll(",", ""));
        String balanceRegx = "余额：人民币(\\d|\\,)*\\.\\d+";
        String balance = getMatcher(balanceRegx, mailText).replace("余额：人民币", "");

        BigDecimal bal = new BigDecimal(balance.replaceAll(",", ""));
        resultMap.put("collectName", reAccount);
        resultMap.put("payAccount", payAccount);
        resultMap.put("payAccountName", payName);
        resultMap.put("collectAccount", collectAccount);
        resultMap.put("receiptTime", receiptTime);
        resultMap.put("amount", amt);
        resultMap.put("balance", bal);
        resultMap.put("businessType", businessType);
        return resultMap;
    }


    /***
     * 获取匹配内容
     * @author aofaming
     * @date 2023/12/29 9:46
     * @param regex
     * @param source
     * @return String
     */
    public String getMatcher(String regex, String source) {
        String result = "";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(source);
        while (matcher.find()) {
            result = matcher.group();
        }
        return result;
    }

    /**
     * 功能描述 获取邮件内容
     *
     * @param message
     * @return void
     * @author justin
     * @date 2023/5/11 14:19
     */
    private StringBuffer getMailContent(Part message, StringBuffer bodyText) {
        try {
            Object content = message.getContent();
            //获取文本内容
            if ((message.isMimeType("text/html"))) {
                bodyText.append(content);
            }
            if (message.isMimeType("multipart/*")) {//内容是否含有附件
                Multipart multipart = (Multipart) content;
                int counts = multipart.getCount();
                for (int i = 0; i < counts; i++) {
                    getMailContent(multipart.getBodyPart(i), bodyText);
                }
            }
            if (message.isMimeType("message/rfc822")) {//内容是否有嵌套消息
                getMailContent((Part) content, bodyText);
            }
        } catch (Exception e) {
            log.error("获取邮件内容异常{}", ExceptionUtils.getStackTrace(e));
        }
        return bodyText;
    }


    /**
     * 获得邮件发件人
     *
     * @param msg 邮件内容
     * @return 姓名 <Email地址>
     * @throws MessagingException
     * @throws UnsupportedEncodingException
     */
    public String getFrom(MimeMessage msg) throws MessagingException, UnsupportedEncodingException {


        String from = "";
        Address[] froms = msg.getFrom();
        if (froms.length < 1)
            throw new MessagingException("没有发件人!");
        InternetAddress address = (InternetAddress) froms[0];
        String person = address.getPersonal();
        if (person != null) {
            person = MimeUtility.decodeText(person) + " ";
        } else {
            person = "";
        }
        from = person + "<" + address.getAddress() + ">";

        return from;
    }


    /***
     * 获取收件人
     * @author aofaming
     * @date 2023/12/28 14:16
     * @param msg
     * @param type
     * @return String
     */
    public String getReceiveAddress(MimeMessage msg, Message.RecipientType type) throws MessagingException {
        StringBuilder receiveAddress = new StringBuilder();
        Address[] addresss;
        if (type == null) {
            addresss = msg.getAllRecipients();
        } else {
            addresss = msg.getRecipients(type);
        }

        if (addresss == null || addresss.length < 1)
            throw new MessagingException("没有收件人!");
        for (Address address : addresss) {
            InternetAddress internetAddress = (InternetAddress) address;
            receiveAddress.append(internetAddress.toUnicodeString()).append(",");
        }
        receiveAddress.deleteCharAt(receiveAddress.length() - 1); //删除最后一个逗号
        return receiveAddress.toString();
    }

    /**
     * 获得邮件发送时间
     *
     * @param msg 邮件内容
     * @return yyyy年mm月dd日 星期X HH:mm
     * @throws MessagingException
     */
    public static String getSentDate(MimeMessage msg, String pattern) throws MessagingException {
        Date receivedDate = msg.getSentDate();
        if (receivedDate == null)
            return "";

        if (pattern == null || "".equals(pattern))
            pattern = "yyyy年MM月dd日 E HH:mm ";

        return new SimpleDateFormat(pattern).format(receivedDate);
    }
}

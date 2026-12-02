package com.semple.manager.payrecord.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.GetPayMailReqVo;
import com.semple.manager.payrecord.mapper.CustomerPayAcctMapper;
import com.semple.manager.payrecord.mapper.RecipientInfoMapper;
import com.semple.manager.payrecord.mapper.SysUserMapper;
import com.semple.manager.payrecord.service.CustomerPayRecordService;
import com.semple.manager.payrecord.service.MailService;
import com.semple.manager.payrecord.thread.MailParseRunnable;
import com.semple.manager.payrecord.util.FeishuMsgTemplateUtil;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import com.sun.mail.imap.IMAPFolder;
import com.sun.mail.imap.IMAPStore;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.mail.Address;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Part;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;
import javax.mail.search.ComparisonTerm;
import javax.mail.search.ReceivedDateTerm;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @ClassName MailUtil
 * @Description 邮箱内容监听及解析
 * @Author aofaming
 * @Date 2023/12/27 14:47
 * @Version 1.0
 */
@Service
@Slf4j
public class MailServiceImpl implements MailService {


    @Autowired
    private CustomerPayRecordService customerPayRecordService;

    @Autowired
    private RecipientInfoMapper recipientInfoMapper;


    @Autowired
    private CustomerPayAcctMapper customerPayAcctMapper;


    @Autowired
    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;


    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private RedisUtils redisUtils;


    @Override
    public void getPayMail(GetPayMailReqVo getPayMailReqVo) {
        Properties prop = System.getProperties();
        prop.setProperty("mail.store.protocol", getPayMailReqVo.getProtocol());
        prop.setProperty("mail.imap.auth", getPayMailReqVo.getAuth());
        prop.setProperty("mail.imap.host", getPayMailReqVo.getHost());

        prop.put("mail.imap.timeout", "30000"); // 读取超时 30秒
        if (getPayMailReqVo.getHost().equals("imap.qq.com")){
            prop.setProperty("mail.imap.ssl.enable", "true");
            prop.setProperty("mail.imap.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            prop.setProperty("mail.imap.port", "993");
            prop.setProperty("mail.imap.socketFactory.port", "993");
        }
        IMAPFolder folder = null;
        IMAPStore store = null;
        try {
            Session session = Session.getInstance(prop);
            store = (IMAPStore) session.getStore("imap"); // 使用imap会话机制，连接服务器
            if (store.isConnected()) {
                return;
            }
            store.connect(getPayMailReqVo.getMailAcct(), getPayMailReqVo.getMailPassWord());
            if (getPayMailReqVo.getHost().equals("imap.163.com")) {
                HashMap IAM = new HashMap();
                IAM.put("name", "myname");
                IAM.put("version", "1.0.0");
                IAM.put("vendor", "myclient");
                IAM.put("support-email", "testmail@test.com");
                store.id(IAM);
            }
            folder = (IMAPFolder) store.getFolder("INBOX"); // 收件箱
            //如果需要在取得邮件数后将邮件置为已读则这里需要使用READ_WRITE,否则READ_ONLY就可以
            folder.open(Folder.READ_ONLY);
            // 搜索今天凌晨到目前的所有邮件，根据时间筛选邮件
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 50);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            calendar.add(Calendar.DAY_OF_MONTH, -1); // 昨天
            ReceivedDateTerm term = new ReceivedDateTerm(ComparisonTerm.GE, new Date(calendar.getTimeInMillis()));

            Message[] messages = folder.search(term);
            for (Message message : messages) {
                String subject = message.getSubject();
                if (StringUtils.isEmpty(subject)) {
                    continue;
                }
                //获取邮件内容
                StringBuffer bodyText = new StringBuffer();
                getMailContent(message, bodyText);
                Document doc = Jsoup.parse(bodyText.toString());
                String mailText = doc.text();
                mailText = mailText.replaceAll("\\s|\\r|\\n", "");
                MimeMessage mimemsg = (MimeMessage) message;
                String messageId = mimemsg.getMessageID();
                if(redisUtils.exists(String.format(RedisKeyConstant.CUST_PAY_RECORD_MAIL_ACCOUNT,getPayMailReqVo.getMailAcct(),messageId))){
                    log.info("邮件已处理:{}",messageId);
                    continue;
                }
                String from = getFrom(mimemsg).replaceAll("\\s|\\r|\\n", "");
                String to = getReceiveAddress(mimemsg, null);
                String sentDate = getSentDate(mimemsg, DateUtils.DATETIME_FORMAT);
                log.info("邮件主题:{},from:{},to:{},收件时间:{},消息id:{}", subject, from, to, sentDate, messageId);
                Map<String, Object> resultMap = null;
                try {
                    if ((from.equals("95555 <95555@message.cmbchina.com>") || from.equals("<95555@message.cmbchina.com>") || from.equals("95555<95555@message.cmbchina.com>")) && subject.equals("到账通知")) {
                        resultMap = getCmbcContent(mailText);
                    } else if ((from.equals("中国工商银行 <webmaster@icbc.com.cn>") || (from.equals("中国工商银行<webmaster@icbc.com.cn>"))) && subject.equals("资金变动通知")) {
                        resultMap = getCnbcContent(mailText, messageId, getPayMailReqVo.getMailAcct());
                    } else if ((from.equals("95555 <95555@message.cmbchina.com>") || from.equals("<95555@message.cmbchina.com>") || from.equals("95555<95555@message.cmbchina.com>")) && subject.equals("【招商银行】动账通知")) {
                        resultMap = getCmbcUpdateContent(mailText, messageId, getPayMailReqVo.getMailAcct());
                    }else if((from.equals("上海浦东发展银行 <ebank@eb.spdb.com.cn>") || (from.equals("上海浦东发展银行<ebank@eb.spdb.com.cn>"))) && subject.equals("上海浦东发展银行业务邮件")){
                        resultMap = getPFContent(mailText,sentDate,messageId,getPayMailReqVo.getMailAcct());
                    } else {
                        log.info("邮件主题:{},from:{},to:{},收件时间:{}", subject, from, to, sentDate);
                        continue;
                    }
                }catch (Exception e){
                    log.error("解析邮件异常{},mailText:{}", ExceptionUtils.getStackTrace(e), mailText);
                    continue;
                }
                if (!CollectionUtils.isEmpty(resultMap)) {
                    ThreadPoolExecutor executor = ThreadPoolUtil.getPool(30,60);
                    executor.execute(new MailParseRunnable(resultMap, recipientInfoMapper, customerPayRecordService,redisUtils,
                            customerPayAcctMapper,sysUserMapper,feishuMsgTemplateUtil,messageId,getPayMailReqVo.getMailAcct()));
                } else {
                    log.error("解析邮件失败，内容为空.mailText:{}",mailText);
                }
            }


        } catch (Exception e) {
            log.error("获取邮箱内容异常{}", ExceptionUtils.getStackTrace(e));
        } finally {
            if (store != null && store.isConnected()) {
                try {
                    store.close();
                } catch (MessagingException e) {
                    log.error("关闭流异常{}", ExceptionUtils.getStackTrace(e));
                }
            }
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
        String acctAmountRegex = "余额为((\\d|\\,)*\\.\\d|\\d)*，";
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
        String acctAmount = getMatcher(acctAmountRegex, mailText).replace("余额为", "").replace("，", "");

        BigDecimal amt = new BigDecimal(amount.replaceAll(",", ""));
        BigDecimal acctAmountbd = BigDecimal.ZERO;
        if(org.apache.commons.lang3.StringUtils.isNotBlank(acctAmount)) {
            acctAmountbd = new BigDecimal(acctAmount.replaceAll(",", ""));
        }
        resultMap.put("amount", amt);
        resultMap.put("balance", acctAmountbd);

        String payAccountStr = getMatcher(payRegex, mailText).replace("付方账户为", "").replace("，", "");

        String payAccountNameRegex = "\\(([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)|\\/|\\-|\\,|\\.){0,}\\)";
        String payAccountRegex = "\\d+";
        String payAccountName = getMatcher(payAccountNameRegex, payAccountStr);
        payAccountName = payAccountName.replaceAll("^\\(|\\)$", "").trim();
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
    public Map<String, Object> getCnbcContent(String mailText,String messageId,String mailAcct) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String businessTypeRegx = "【(收款|付款)】";
        String businessTypeStr = getMatcher(businessTypeRegx, mailText);
        String businessType = businessTypeStr.replace("【", "").replace("】", "");

        if (businessType.equals("付款")) {
            log.info("邮件为付款邮件，不予处理!");
            if(!org.apache.commons.lang3.StringUtils.isBlank(messageId)){
                redisUtils.set(String.format(RedisKeyConstant.CUST_PAY_RECORD_MAIL_ACCOUNT,mailAcct,messageId), messageId, 172800);
            }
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

        //resultMap.put("serialNum", serialNum);
        String amountStrRegex = "金额：【CNY】(\\d|\\,)*\\.\\d*";
        String amountRegex = "(\\d|\\,)*\\.\\d*";
        String amountStr = getMatcher(amountStrRegex, mailText);
        String amount = getMatcher(amountRegex, amountStr);
//        Double amt = Double.parseDouble(amount.replaceAll(",", ""));
        BigDecimal amt = new BigDecimal(amount.replaceAll(",", ""));
        resultMap.put("amount", amt);

        String payNameStrRegex = "付款人名称：([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)|\\/|\\-|\\,|\\.){0,}";
        String payNameStr = getMatcher(payNameStrRegex, mailText);
        String payName = payNameStr.replace("付款人名称：", "").replaceAll("\\s|\\n", "");
        payName = payName.trim();


        String acctAmountStrRegex = "当前余额：CNY(\\d|\\,)*\\.\\d*，";
        String acctAmountStr = getMatcher(acctAmountStrRegex, mailText);
        String acctAmount = getMatcher(amountRegex, acctAmountStr);

        BigDecimal acctAmountbd = new BigDecimal(acctAmount.replaceAll(",", ""));
        resultMap.put("payAccountName", payName);
        resultMap.put("balance", acctAmountbd);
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
    public Map<String, Object> getCmbcUpdateContent(String mailText,String messageId,String mailAcct) {


        String businessTypeRegx = "业务类型：(收款|付款)";
        String businessTypeStr = getMatcher(businessTypeRegx, mailText);
        String businessType = businessTypeStr.replace("业务类型：", "");
        if (businessType.equals("付款")) {
            log.info("邮件为付款邮件，不予处理!");
            if(!org.apache.commons.lang3.StringUtils.isBlank(messageId)){
                redisUtils.set(String.format(RedisKeyConstant.CUST_PAY_RECORD_MAIL_ACCOUNT,mailAcct,messageId), messageId, 172800);
            }
            return null;
        }

        String collectNameRegex = "收方名称：([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)){0,}交易时间：";

        String payRegex = "付方账号：\\d+";

        Map<String, Object> resultMap = new HashMap<String, Object>();

        String reAccount = getMatcher(collectNameRegex, mailText).replace("收方名称：", "").replace("交易时间：", "");

        String payAccountStr = getMatcher(payRegex, mailText);

        String payAccount = getMatcher("\\d+", payAccountStr);

        String payNameRegx = "付方名称：([\\u4e00-\\u9fa5]|[a-zA-Z0-9]|\\（|\\）|\\(|\\)|\\/|\\-|\\,|\\.){0,}收方账号：";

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
     * 获取浦发银行邮件内容
     * @author aofaming
     * @date 2023/12/29 9:51
     * 2026年03月03日,贵公司帐户(98280078801700006459)存入人民币5,000,000.00余额7,467,896.23,尾号4176,武汉星裴科技有限公司。无[汇入外LZ26030300461839]
     * @param content
     * @return Map<Object>
     */
    public Map<String, Object> getPFContent(String content,String sentDate,String messageId,String mailAcct) {
        if (content == null || content.trim().isEmpty()) {
            return null;
        }
        Pattern transactionPattern = Pattern.compile("(存入|取出)人民币");
        Matcher transactionMatcher = transactionPattern.matcher(content);
        if (transactionMatcher.find()) {
            String transationType = transactionMatcher.group(1);
            if (transationType.equals("取出")){
                log.info("邮件为取款邮件，不予处理!");
                if(!org.apache.commons.lang3.StringUtils.isBlank(messageId)){
                    redisUtils.set(String.format(RedisKeyConstant.CUST_PAY_RECORD_MAIL_ACCOUNT,mailAcct,messageId), messageId, 172800);
                }
                return null;
            }
        }
        Map<String,Object> map = new HashMap<String,Object>();

        // 1. 提取到账时间 (例如: 2026年03月03日)
//        Pattern datePattern = Pattern.compile("(\\d{4}年\\d{2}月\\d{2}日)");
//        Matcher dateMatcher = datePattern.matcher(content);
//        if (dateMatcher.find()) {
//            String sendTime = dateMatcher.group(1);
//            String receiptTime ="";
//            if (!org.apache.commons.lang3.StringUtils.isEmpty(sendTime)) {
//                receiptTime = DateUtils.strDateFormat(sendTime, DateUtils.DATETIME_FORMAT_CHINESE_SEMPLE, DateUtils.DATETIME_FORMAT);
//            }
//            map.put("receiptTime", receiptTime);
//        }
        //1. 到账时间没有时分秒，暂用邮件的发送时间
        map.put("receiptTime", sentDate);

        // 2. 提取收款账号 (例如: 帐户(9828...) 中的数字)
        Pattern accountPattern = Pattern.compile("帐户\\((\\d+)\\)");
        Matcher accountMatcher = accountPattern.matcher(content);
        if (accountMatcher.find()) {
            map.put("collectAccount", accountMatcher.group(1));
        }

        // 3. 提取金额 (例如: 存入人民币5,000,000.00)
        // 匹配数字、逗号和点
        Pattern amountPattern = Pattern.compile("存入人民币([\\d,\\.]+)");
        Matcher amountMatcher = amountPattern.matcher(content);
        if (amountMatcher.find()) {
            BigDecimal amt = new BigDecimal(amountMatcher.group(1).replaceAll(",", ""));
            map.put("amount", amt);
        }

        // 4. 提取余额 (例如: 余额7,467,896.23)
        Pattern balancePattern = Pattern.compile("余额([\\d,\\.]+),");
        Matcher balanceMatcher = balancePattern.matcher(content);
        if (balanceMatcher.find()) {
            BigDecimal balance = new BigDecimal(balanceMatcher.group(1).replaceAll(",", ""));
            map.put("balance", balance);
        }

        // 5. 提取打款账户 (根据你的需求，提取尾号后面的数字，即 4176)
        Pattern senderPattern = Pattern.compile("尾号(\\d+)");
        Matcher senderMatcher = senderPattern.matcher(content);
        if (senderMatcher.find()) {
            map.put("payAccount", senderMatcher.group(1));
        }

        // 6. 提取打款账户名称
        // 逻辑：在 "尾号xxxx," 之后，且在 "。" 之前的内容
        // 使用非贪婪匹配 (.*?)
        Pattern namePattern = Pattern.compile("尾号\\d+,(.*?)。");
        Matcher nameMatcher = namePattern.matcher(content);
        if (nameMatcher.find()) {
            map.put("payAccountName", nameMatcher.group(1).replace("（","(").replace("）",")"));
        }
        map.put("collectName", "");
        return map;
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

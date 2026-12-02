package com.semple.manager.payrecord.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.semple.common.core.constants.BaseConstant;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.core.constants.enums.ReserveTranType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.BatchInsertPayRecordReqVo;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.payrecord.bean.*;
import com.semple.manager.payrecord.exception.PayRecordServiceException;
import com.semple.manager.payrecord.mapper.*;
import com.semple.manager.payrecord.service.CustomerGroupInfoService;
import com.semple.manager.payrecord.service.CustomerPayRecordService;
import com.semple.manager.payrecord.util.FeishuMsgTemplateUtil;
import com.semple.manager.payrecord.util.RSAUtils;
import com.semple.manager.payrecord.util.WechatMsgTemplateUtil;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName CustomerPayRecordServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/2 16:10
 * @Version 1.0
 */
@Service
@Slf4j
public class CustomerPayRecordServiceImpl implements CustomerPayRecordService {


    @Autowired
    private CustomerPayRecordMapper customerPayRecordMapper;


    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;


    @Autowired
    private RecipientInfoMapper recipientInfoMapper;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private RecipientReceivedNotificationMapper recipientReceivedNotificationMapper;
    @Autowired
    private RecipientContentTypeMapper recipientContentTypeMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private CustomerGroupInfoService customerGroupInfoService;

    @Autowired
    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    @Autowired
    private WechatMsgTemplateUtil wechatMsgTemplateUtil;

    @Autowired
    private RedissonClientTemplate redissonClientTemplate;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;


    @Autowired
    private CustomerBillMapper customerBillMapper;

    /**
     * 旭溪智融（旭银通接口参数）
     */
    @Value("${xxzr.appId}")
    public String appId;

    @Value("${xxzr.appSecret}")
    public String appSecret;

    @Value("${xxzr.rsaPrivateKey}")
    public String rsaPrivateKey;

    @Value("${xxzr.bankInfo}")
    public String bankInfo;

    /**
     * 域名
     */
    @Value("${xxzr.domain}")
    public String domain;


    @Override
    public void batchInsert(List<BatchInsertPayRecordReqVo> list) {
        if (CollectionUtils.isEmpty(list)) {
            throw new PayRecordServiceException(ExceptionEnum.PARAM_ERROR);
        }
        for (BatchInsertPayRecordReqVo reqVo : list) {
            String serialNumber = reqVo.getSerialNumber().replaceAll("\\s|\\r|\\n", "");

            String transactionAmount = reqVo.getTransactionAmount().replaceAll("\\s|\\r|\\n", "");
            transactionAmount = transactionAmount.replaceAll("\\+¥", "");
            transactionAmount = transactionAmount.replaceAll("\\,", "");
            //打款账户账户
            String counterpartyAccount = reqVo.getCounterpartyAccount();
            //打款账户名称
            String accountName = reqVo.getAccountName();
            //收款账户Id
            String receivablesAccount = reqVo.getReceivablesAccount();
            //收款账户名称
            String collectionAccount = reqVo.getCollectionAccount();

            BigDecimal amount = new BigDecimal(transactionAmount);

            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            Date endDate = calendar.getTime();

            calendar.add(Calendar.DAY_OF_MONTH, -2);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            Date startDate = calendar.getTime();
            Date jzDate = DateUtils.strToDateTime("2024-10-31 00:00:00", DateUtils.DATETIME_FORMAT);
            Date receivedDate = DateUtils.strToDateTime(reqVo.getTrading_hours(), DateUtils.DATETIME_FORMAT);
            if (receivedDate.after(jzDate) && receivedDate.after(startDate) && receivedDate.before(endDate)) {
                addCustPayRecord(accountName, counterpartyAccount, collectionAccount, receivablesAccount
                        , amount, reqVo.getTrading_hours(), serialNumber, null, null,null);
            }
        }
    }

    @Override
    //@Transactional(rollbackFor = Exception.class)
    public void addCustPayRecord(String payAcctName, String payAcctNo, String collectAcctName,
                                 String collectAcctNo, BigDecimal amount, String receiptTime, String serialNum, BigDecimal collectBankBalance,String messageId,String mailAcct) {
        payAcctName = payAcctName.replaceAll("\\（", "\\(").replaceAll("\\）", "\\)");
        String lockKey = null;
        if (StringUtils.isNotEmpty(serialNum)) {
            lockKey = String.format(RedisKeyConstant.CUST_PAY_RECORD_KEY, serialNum);
        } else {
            lockKey = String.format(RedisKeyConstant.CUST_PAY_RECORD_KEY,
                    payAcctNo.concat(":").concat(payAcctName).concat(":").concat(collectAcctNo).concat(":").concat(collectAcctName).concat(":").concat(amount + "").concat(":").concat(receiptTime));
        }
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                List<CustomerPayRecord> payRecordList = null;
                if (StringUtils.isNotBlank(serialNum)) {
                    Map<String, Object> serialParamMap = new HashMap<>();
                    serialParamMap.put("serialNum", serialNum);
                    payRecordList = customerPayRecordMapper.queryPayRecord(serialParamMap);
                } else {
                    Map<String, Object> paramMap = new HashMap<>();
                    paramMap.put("payAcctNo", payAcctNo);
                    paramMap.put("payAcctName", payAcctName);
                    paramMap.put("collectAcctName", collectAcctName);
                    paramMap.put("collectAcctNo", collectAcctNo);
                    paramMap.put("payAmount", amount);
                    paramMap.put("receivedTime", receiptTime);
                    if (collectBankBalance != null && collectBankBalance.compareTo(BigDecimal.ZERO) != 0) {
                        paramMap.put("balance", collectBankBalance);
                    }
                    payRecordList = customerPayRecordMapper.queryPayRecord(paramMap);
                }

                //1.判断是否重复打款记录
                if (!CollectionUtils.isEmpty(payRecordList)) {
                    log.info("重复打款记录不予处理！");
                    return;
                }
                QueryWrapper recipientQuery = new QueryWrapper();
                recipientQuery.eq("account_type_code", BaseConstant.BUSINESS_TYPE_BUSINESS);
                recipientQuery.eq("bank_card_num", collectAcctNo);
                recipientQuery.eq("deleted", BaseConstant.ENABLE);
                List<RecipientInfo> recipientList = recipientInfoMapper.selectList(recipientQuery);
                if (CollectionUtils.isEmpty(recipientList)) {
                    log.error("未查到收款账户，收款账号 {}", collectAcctNo);
                    return;
                }
                //2.添加未认领，待审批 打款记录
                CustomerPayRecord customerPayRecord = new CustomerPayRecord();
                customerPayRecord.setCollectAcctNo(collectAcctNo);
                customerPayRecord.setCollectAcctName(collectAcctName);
                customerPayRecord.setPayAcctNo(payAcctNo);
                customerPayRecord.setPayAcctName(payAcctName);
                customerPayRecord.setApprovalStatus(BaseConstant.PAYRECORD_APPROVE_STATUS_PENDING);
                customerPayRecord.setClaimStatus(BaseConstant.PAYRECORD_CLAIM_STATUS_UNCLAIM);
                customerPayRecord.setPayAmount(amount);
                customerPayRecord.setRecordType(BaseConstant.PAYRECORD_TYPE_MAIL);
                customerPayRecord.setReceivedTime(DateUtils.strToDateTime(receiptTime, DateUtils.DATETIME_FORMAT));
                customerPayRecord.setSerialNum(serialNum);
                customerPayRecord.setCollectBankBalance(collectBankBalance);
                customerPayRecordMapper.insert(customerPayRecord);

                if(!StringUtils.isBlank(messageId)){
                    redisUtils.set(String.format(RedisKeyConstant.CUST_PAY_RECORD_MAIL_ACCOUNT,mailAcct,messageId), messageId, 172800);
                }
                // 根据收款账户信息获取,关联的消息接收人
                List<RecipientReceivedNotification> recipientReceivedNotifications = recipientReceivedNotificationMapper.selectList(new LambdaQueryWrapper<>(RecipientReceivedNotification.class).eq(RecipientReceivedNotification::getDeleted, 1).eq(RecipientReceivedNotification::getRecipientInfoId, recipientList.get(0).getId()));
                if (!CollectionUtils.isEmpty(recipientReceivedNotifications)){
                    for (RecipientReceivedNotification recipientReceivedNotification : recipientReceivedNotifications) {
                        List<String> messageRecipientList = Arrays.asList(recipientReceivedNotification.getMessageRecipient().split(","));
                        List<SysUser> recipientUsers = sysUserMapper.selectBatchIds(messageRecipientList);
                        // 获取发送消息的内容
                        List<RecipientContentType> recipientContentTypes = recipientContentTypeMapper.selectBatchIds(Arrays.asList(recipientReceivedNotification.getMessageRecipientContentType().split(",")));
                        List<Integer> contentTypeIdList;
                        if (CollectionUtils.isEmpty(recipientContentTypes)){
                            contentTypeIdList = Collections.emptyList();
                        } else {
                            contentTypeIdList = recipientContentTypes.stream().map(RecipientContentType::getId).collect(Collectors.toList());
                        }
                        if (CollectionUtils.isEmpty(recipientUsers)) {
                           continue;
                        }
                        for (SysUser recipientHeadUser : recipientUsers) {
                            feishuMsgTemplateUtil.custPayMsg(contentTypeIdList,recipientHeadUser.getCorporateId(), payAcctName, payAcctNo, collectAcctName, collectAcctNo, amount,collectBankBalance,receiptTime, recipientHeadUser.getOpenUserId());
                        }
                    }
                }
                //发送飞书消息
                List<String> headIdList = recipientList.stream()
                        .map(RecipientInfo::getHeadId)
                        .filter(StringUtils::isNotEmpty)
                        .flatMap(orderSource -> Arrays.stream(orderSource.split(",")))
                        .map(String::trim)
                        .distinct()
                        .collect(Collectors.toList());
                List<SysUser> recipientHeadUsers = sysUserMapper.selectBatchIds(headIdList);
                List<String> acctList = redisUtils.lrange(RedisKeyConstant.PAY_ACCT_LIST, 0, -1);
                if ((!CollectionUtils.isEmpty(acctList) && acctList.contains(payAcctNo) && collectAcctNo.equals("12791649399110003"))
                        || (CollectionUtils.isEmpty(acctList) || (!CollectionUtils.isEmpty(acctList) && !acctList.contains(payAcctNo)))) {
                    Map<String, Object> queryBingdCustMap = new HashMap<>();
                    queryBingdCustMap.put("payAcctNo", payAcctNo);
                    //queryBingdCustMap.put("corporateId", recipientHeadUsers.get(0).getCorporateId());
                    queryBingdCustMap.put("collectAcctNo", collectAcctNo);
                    //客户有绑定收款账户且收款账户和当前打款记录的收款账户相同，客户打款账户列表存在当前打款账户
                    log.info("payAcctNo:{},collectAcctNo:{}",payAcctNo,collectAcctNo);
                    List<CustomerInfo> bindCustList = customerInfoMapper.queryBindCust(queryBingdCustMap);
                    if (!CollectionUtils.isEmpty(bindCustList) && bindCustList.size() == 1) {
                        log.info("查询绑定客户单个客户");
                        //认领打款记录
                        claimPayRecord(bindCustList.get(0).getId(), customerPayRecord.getId(), amount, payAcctNo, payAcctName, collectAcctName, collectAcctNo
                                , receiptTime, bindCustList.get(0).getCustName(), bindCustList.get(0).getResponsId());

                    } else if (!CollectionUtils.isEmpty(bindCustList) && bindCustList.size() > 1) {
                        log.info("查询绑定客户 多个客户");
                        if (!CollectionUtils.isEmpty(recipientHeadUsers)) {

                            //企业数量
                            long corporateIdCount = bindCustList.stream().map(CustomerInfo::getCorporateId).distinct().count();

                            if (corporateIdCount == 1) {
                                //打款记录匹配到多用户，发送飞书消息（单企业多客户）
                                feishuMsgTemplateUtil.payRecordMatchManyCustMsg(recipientHeadUsers.get(0).getCorporateId(), bindCustList, customerPayRecord.getId());
                            } else {
                                //打款记录匹配到多用户，发送飞书消息（多企业多客户）
                                feishuMsgTemplateUtil.payRecordMatchManyCustManyCompanyMsg(bindCustList, customerPayRecord.getId());
                            }
                        }
                    }
                } else {
                    log.info("打款账户不走自动认领逻辑，打款账户：{}，s收款账户：{}", payAcctNo, collectAcctNo);
                }
            }
        } catch (Exception e) {
            log.error("添加对公打款记录,匹配客户时异常,异常信息：{}", ExceptionUtils.getStackTrace(e));
            //throw new PayRecordServiceException(ExceptionEnum.SYSTEM_ERROR);
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    /***
     * 认领打款记录
     * @param custId
     * @param payRecordId
     * @param amount
     * @param payAcctNo
     * @param payAcctName
     * @param collectAcctName
     * @param collectAcctNo
     * @param receiptTime
     * @param custName
     * @param responsId
     */
    public void claimPayRecord(String custId, String payRecordId, BigDecimal amount, String payAcctNo, String payAcctName, String collectAcctName, String collectAcctNo
            , String receiptTime, String custName, String responsId) {
        List<GetCustReserveAcctRespVo> reserveAcctList = customerReserveAcctMapper.queryByCustId(custId, BaseConstant.BUSINESS_TYPE_BUSINESS);
        if (!CollectionUtils.isEmpty(reserveAcctList)) {
            GetCustReserveAcctRespVo reserverAcct = reserveAcctList.get(0);
            try {
                //更新打款记录为已认领，认领时间，所属备款账户，所属客户
                CustomerPayRecord record = new CustomerPayRecord();
                record.setCustId(custId);
                record.setClaimStatus(BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED);
                record.setClaimBy("1");
                record.setClaimTime(new Date());
                record.setId(payRecordId);
                record.setReserveFundId(reserverAcct.getId());
                customerPayRecordMapper.updateById(record);

                //更新备款金额
                //执行资金账户加款逻辑
                Result<BigDecimal> totalAmountResult = customerReserveFeignService.incrTotalAmount(reserverAcct.getId(), amount, payRecordId, ReserveTranType.CUST_PAY.getCode());
                if (!totalAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("执行资金账户加款逻辑失败,code:{},msg:{}", totalAmountResult.getCode(), totalAmountResult.getMsg());
                    return;
                }else{
                    //增加对账单记录
                    CustomerBill customerBill = new CustomerBill();
                    customerBill.setCustId(custId);
                    customerBill.setTranInId(collectAcctNo);
                    customerBill.setTranInName(collectAcctName);
                    customerBill.setTranOutId(payAcctNo);
                    customerBill.setTranOutName(payAcctName);
                    customerBill.setTranAmount(amount);
                    customerBill.setTruthAmount(amount);
                    customerBill.setTranId(payRecordId);
                    customerBill.setReserveFundId(reserverAcct.getId());
                    customerBill.setTranContent(BillType.CUST_PAY.getDesc());
                    customerBill.setTranCode(ReserveTranType.CUST_PAY.getCode());
                    customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                    customerBill.setTranTime(DateUtils.strToDateTime(receiptTime, DateUtils.DATETIME_FORMAT));
                    customerBillMapper.insert(customerBill);
                }

                SysUser responsUser = sysUserMapper.selectById(responsId);
                if (responsUser != null) {
                    feishuMsgTemplateUtil.custPayRecordMsg(responsUser.getCorporateId(), responsUser.getOpenUserId(), payAcctName
                            , collectAcctName, reserverAcct.getName(), amount, receiptTime, custName, totalAmountResult.getData());
                } else {
                    log.info("对公打款监听发送飞书消息 客户负责人为空，发送飞书消息失败，responsId:{}", responsId);
                }
                List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(custId, "WECHAT_MESSAGE");
                log.info("对公打款监听发送微信消息 客户群为空，发送微信消息失败，groupId:{}", groupList);
                if (!CollectionUtils.isEmpty(groupList)) {
                    wechatMsgTemplateUtil.custPayRecordMsg(groupList.get(0).getGroupId(), groupList.get(0).getWechatUserId(), groupList.get(0).getGuid()
                            , payAcctName, payAcctNo, collectAcctName, collectAcctNo, amount, receiptTime, totalAmountResult.getData());
                }else{
                    log.info("对公打款监听发送微信消息 客户群为空，发送微信消息失败，groupId:{}", groupList);
                }

            } catch (Exception e) {
                log.error("匹配到单客户，更新资金账户时异常,异常信息：{}", ExceptionUtils.getStackTrace(e));
            }
        }
    }

    @Override
    public Boolean syncPayRecordByXYT() {

        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        // 获取当前日期
        LocalDate today = LocalDate.now();
        // 获取昨日日期
        LocalDate yesterday = today.minusDays(1);
        String startTime = yesterday.format(formatter);
        String endTime = today.format(formatter);

        List<String> bankInfoList = Arrays.asList(bankInfo.split(","));
        if (CollectionUtil.isEmpty(bankInfoList)) {
            return false;
        }

        //循环处理
        for (String bank : bankInfoList) {
            String[] info = bank.split("_");

            String json = this.sendByXYT(1, startTime, endTime, info[0], info[1]);
            if (StringUtils.isBlank(json)) {
                continue;
            }

            JSONObject page = JSONUtil.parseObj(json);
            JSONArray arr = page.getJSONArray("list");
            Integer pageNum = page.getInt("pageNum");
            if (CollectionUtil.isEmpty(arr) || pageNum == 0) {
                log.info("旭银通查询数据为空：{}", json);
                continue;
            }

            if (pageNum > 1) {
                for (int i = 2; i <= pageNum; i++) {
                    json = this.sendByXYT(i, startTime, endTime, info[0], info[1]);
                    arr.addAll(JSONUtil.parseObj(json).getJSONArray("list"));
                }
            }

            List<BatchInsertPayRecordReqVo> list = new ArrayList<>();
            BatchInsertPayRecordReqVo batchInsertPayRecordReqVo = null;

            JSONObject record = null;
            for (int i = 0; i < arr.size(); i++) {
                record = arr.getJSONObject(i);
                if (!ObjectUtil.equals(record.getStr("dcFlag"), "1")) {
                    continue;
                }

                batchInsertPayRecordReqVo = new BatchInsertPayRecordReqVo();
                //金额
                batchInsertPayRecordReqVo.setTransactionAmount(record.getStr("transAmt"));
                //流水号
                batchInsertPayRecordReqVo.setSerialNumber(record.getStr("tellerSeqno"));
                //打款账户名称
                batchInsertPayRecordReqVo.setAccountName(record.getStr("cnterName"));
                //打款账号
                batchInsertPayRecordReqVo.setCounterpartyAccount(record.getStr("counterAcctNo"));
                //到账时间
                batchInsertPayRecordReqVo.setTrading_hours(record.getStr("transTimeStr"));
                //收款账户
                batchInsertPayRecordReqVo.setReceivablesAccount(record.getStr("acctNo"));
                //收款账户名称
                batchInsertPayRecordReqVo.setCollectionAccount("武汉星裴科技有限公司");
                list.add(batchInsertPayRecordReqVo);
            }

            if (CollectionUtil.isNotEmpty(list)) {
                this.batchInsert(list);
            }
        }
        return true;
    }

    /**
     * 发送请求获取旭银通数据
     *
     * @param pageIndex
     * @param startTime
     * @param endTime
     * @return
     */
    public String sendByXYT(int pageIndex, String startTime, String endTime, String bankType, String bankNo) {
        Map<String, String> map = new TreeMap<>();
        map.put("appId", appId);
        map.put("version", "1.0.0");
        map.put("randomStr", RandomStringUtils.randomAlphanumeric(32));
        map.put("reqSeq", getReqSeq());
        map.put("bankType", bankType);
        map.put("bankNo", bankNo);
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        map.put("page", String.valueOf(pageIndex));
        map.put("size", "20");
        map.put("sign", getSign(map, appSecret));

        // 发送 POST 请求
        JSONObject jsonObject = JSONUtil.parseObj(map);
        log.info("发送请求查询旭银通交易流水，查询参数：{}", JSONUtil.toJsonStr(jsonObject));
        String response = HttpUtil.createRequest(Method.POST, domain + "/api/open/accounte/getTradeDetail")
                .body(jsonObject.toString())
                .execute()
                .body();

        log.info("旭银通交易流水查询结果：{}", response);
        JSONObject respObj = JSONUtil.parseObj(response);
        if (!ObjectUtil.equals(respObj.getStr("respCode"), "200")) {
            return null;
        }

        String str = null;
        try {
            String objStr = respObj.getStr("data");
            byte[] data = RSAUtils.decryptByPrivateKey(Base64.decodeBase64(objStr), rsaPrivateKey);
            str = new String(data);
        } catch (Exception e) {
            log.info("旭银通交易流水查询结果解密失败：", ExceptionUtils.getThrowables(e));
            e.printStackTrace();
        }
        return str;
    }

    /**
     * 请求流水号，需保证全局唯一 (32位)
     *
     * @return
     */
    public static String getReqSeq() {
        return System.currentTimeMillis() + RandomStringUtils.randomAlphanumeric(19);
    }


    /**
     * 获取签名
     *
     * @param map
     * @param appSecret
     * @return
     */
    public static String getSign(Map<String, String> map, String appSecret) {
        String str = map.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));

        str = str.concat("&appSecret=").concat(appSecret);

        // 使用 Hutool 的 MD5 类进行加密
        return MD5.create().digestHex(str).toUpperCase();
    }
}

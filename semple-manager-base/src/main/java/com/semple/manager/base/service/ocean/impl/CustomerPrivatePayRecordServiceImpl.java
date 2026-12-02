package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Validator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.LogExecution;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ModifyTypeEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustPrivatePayRecordReqVo;
import com.semple.manager.base.vo.req.BatchApprovePrivatePayRecordReqVo;
import com.semple.manager.base.vo.req.QueryCustPrivPayRecordReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.ExportCustomerPrivatePayFailRecordVo;
import com.semple.manager.base.vo.resp.xhs.ImportCustomerPrivatePayRecordVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName CustomerPrivatePayRecordServiceImpl
 * @Description 客户对私打款
 * @Author aofaming
 * @Date 2024/10/25 9:34
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CustomerPrivatePayRecordServiceImpl extends ServiceImpl<CustomerPrivatePayRecordMapper, CustomerPrivatePayRecord> implements CustomerPrivatePayRecordService {

    private final CustomerPayAcctService customerPayAcctService;

    private final RecipientInfoService recipientInfoService;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerReserveAcctService customerReserveAcctService;

    private final FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    private final FeiShuImFeignService feiShuImFeignService;

    private final WechatMsgTemplateUtil wechatMsgTemplateUtil;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final CustomerGroupInfoService customerGroupInfoService;

    private final SysDeptMapper sysDeptMapper;

    private final RedisUtils redisUtils;

    private final CustomerReserveAcctUpdateRecordMapper customerReserveAcctUpdateRecordMapper;

    @Autowired(required = false)
    private HttpServletRequest request;

    private final MessageGroupInfoService messageGroupInfoService;

    private final CorporateConfigService corporateConfigService;

    private final BaseConfig baseConfig;

    private final CustomerBillMapper customerBillMapper;

//    private ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = null;

    @Override
    public int add(AddCustPrivatePayRecordReqVo reqVo) {
        if (reqVo.getReceivedTime().length() == 10) {
            //yyyy-MM-dd
            reqVo.setReceivedTime(reqVo.getReceivedTime().concat(" 00:00:00"));
        } else if (reqVo.getReceivedTime().length() == 13) {
            //yyyy-MM-dd HH
            reqVo.setReceivedTime(reqVo.getReceivedTime().concat(":00:00"));
        } else if (reqVo.getReceivedTime().length() == 16) {
            //yyyy-MM-dd HH:mm
            reqVo.setReceivedTime(reqVo.getReceivedTime().concat(":00"));
        }
        CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());
        if (customerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款人id有误");
        }
        RecipientInfo recipientNoInfo = recipientInfoService.getById(reqVo.getReceiptId());
        if (recipientNoInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
        }

        if (CollectionUtils.isEmpty(reqVo.getPayScreenshot())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款截图必传");
        }
        if (reqVo.getExtraAmount()!=null && StringUtils.isBlank(reqVo.getReason().trim())){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "补充原因必填");
        }
        if(reqVo.getExtraAmount() !=null && reqVo.getExtraAmount().compareTo(new BigDecimal(5))>0){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "补充金额不能大于5");
        }
        QueryWrapper  queryReserveAcct =  new QueryWrapper();
        queryReserveAcct.eq("cust_id",reqVo.getCustId());
        queryReserveAcct.eq("business_type",BaseConstant.BUSINESS_TYPE_CONSUMER);
        List<CustomerReserveAcct> reserveAcctList = customerReserveAcctMapper.selectList(queryReserveAcct);
        if (CollectionUtils.isEmpty(reserveAcctList)) {
            throw new BaseServiceException(ExceptionEnum.CUST_RESERVEACCT_NOT_EXIST);
        }

        try {
            Long corporateId = Long.parseLong(request.getHeader("corporateId"));
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("payAcctNo", customerPayAcct.getBankNo());
            paramMap.put("payAcctName", customerPayAcct.getName());
            paramMap.put("collectAcctNo", recipientNoInfo.getBankCardNum());
            paramMap.put("collectAcctName", recipientNoInfo.getReceiptName());
            paramMap.put("payAmount", reqVo.getAmount());
            paramMap.put("receivedTime", reqVo.getReceivedTime());
            List<CustomerPrivatePayRecord> payRecordList = baseMapper.queryPayRecord(paramMap);
            if (!CollectionUtils.isEmpty(payRecordList)) {
                throw new BaseServiceException(ExceptionEnum.PAYRECORD_EXIST);
            }
            CustomerReserveAcct customerReserveAcct = reserveAcctList.get(0);
            CustomerPrivatePayRecord custPayRecord = new CustomerPrivatePayRecord();
            custPayRecord.setPayAcctId(reqVo.getPayAcctId());
            custPayRecord.setPayAcctName(customerPayAcct.getName());
            custPayRecord.setPayAcctNo(customerPayAcct.getBankNo());
            custPayRecord.setReceiptId(reqVo.getReceiptId());
            custPayRecord.setCollectAcctName(recipientNoInfo.getReceiptName());
            custPayRecord.setCollectAcctNo(recipientNoInfo.getBankCardNum());
            custPayRecord.setCustId(reqVo.getCustId());
            custPayRecord.setPayAmount(reqVo.getAmount());
            custPayRecord.setReserveFundId(customerReserveAcct.getId());
            custPayRecord.setExtraAmount(reqVo.getExtraAmount());
            custPayRecord.setReason(reqVo.getReason());
            custPayRecord.setReceivedTime(DateUtils.strToDateTime(reqVo.getReceivedTime(), DateUtils.DATETIME_FORMAT));
            custPayRecord.setPayScreenshot(JsonUtils.toJson(reqVo.getPayScreenshot()));
            custPayRecord.setClaimTime(new Date());
            custPayRecord.setClaimBy(request.getHeader("userId"));
            custPayRecord.setApprovalStatus(1);
            custPayRecord.setCreateBy(request.getHeader("userId"));
            baseMapper.insert(custPayRecord);
            if(reqVo.getExtraAmount()!=null) {
                CustomerReserveAcctUpdateRecord customerReserveAcctUpdateRecord = new CustomerReserveAcctUpdateRecord();
                customerReserveAcctUpdateRecord.setCustId(reqVo.getCustId());
                customerReserveAcctUpdateRecord.setReserveFundId(customerReserveAcct.getId());
                customerReserveAcctUpdateRecord.setAmount(reqVo.getExtraAmount());
                customerReserveAcctUpdateRecord.setOptType(1);
                customerReserveAcctUpdateRecord.setApprovalStatus(1);
                customerReserveAcctUpdateRecord.setReason(reqVo.getReason());
                customerReserveAcctUpdateRecord.setRebateAmount(reqVo.getExtraAmount());
                customerReserveAcctUpdateRecord.setCreateBy(request.getHeader("userId"));
                customerReserveAcctUpdateRecordMapper.insert(customerReserveAcctUpdateRecord);
                if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                    String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                    String title = "你有一条资金调整数据待审批";
                    SysUser sysUser =sysUserMapper.selectById(request.getHeader("userId"));
                    CustomerInfo customerInfo =customerInfoMapper.selectById(reqVo.getCustId());
                    StringBuilder sbMsg = new StringBuilder();
                    sbMsg.append("申请人：").append(sysUser != null ? sysUser.getUserName() : "").append("\n");
                    sbMsg.append("所属客户：").append(customerInfo!=null? customerInfo.getCustName() : "").append("\n");
                    sbMsg.append("资金账户：").append(customerReserveAcct.getName()==null?"":customerReserveAcct.getName()).append("\n");
                    sbMsg.append("操作金额：").append(reqVo.getExtraAmount()==null?"":reqVo.getExtraAmount()).append("\n");
                    sbMsg.append("操作原因：").append(reqVo.getReason()==null?"":reqVo.getReason()).append("\n");
                    sbMsg.append("广告账户：").append("\n");
                    sbMsg.append("账户ID：").append("\n");
                    sbMsg.append("返点类型：").append("\n");
                    sbMsg.append("返点政策：").append("\n");
                    sbMsg.append("实际金额：").append(reqVo.getExtraAmount()).append("\n");
                    MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "资金调整审批提醒");
                    if (messageGroupInfoRespVo != null) {
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        if(corporateConfig != null) {
                            Result<Boolean> r =feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), title, sbMsg.toString(), "去审批", corporateConfig.getConfig() + "/#/layout/reserveChange", true);
                            log.info("发送飞书消息结果{}", JsonUtils.toJson(r));
                        }
                    }
                }else{
                    log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
                }
            }
            //添加资金账户余额
            BigDecimal totalAmount =customerReserveAcctService.updateIncrTotalAmount(customerReserveAcct.getId(),reqVo.getAmount(),custPayRecord.getId(),ReserveTranType.CUST_PAY.getCode());
            CustomerInfo cust = customerInfoMapper.selectById(reqVo.getCustId());
            if (cust != null) {
                QueryWrapper userQueryWrapper = new QueryWrapper();
                userQueryWrapper.eq("id", cust.getResponsId());
                SysUser sysUser = sysUserMapper.selectOne(userQueryWrapper);
                feishuMsgTemplateUtil.custPayRecordMsg(sysUser.getCorporateId(), sysUser.getOpenUserId(), customerPayAcct.getName()
                        , recipientNoInfo.getReceiptName(), customerReserveAcct.getName(), reqVo.getAmount(), reqVo.getReceivedTime(), cust.getCustName(), totalAmount);
                //发送企微消息
                List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(cust.getId(), "WECHAT_MESSAGE");
                if (!CollectionUtils.isEmpty(groupList)) {
                    wechatMsgTemplateUtil.custPayRecordMsg(groupList.get(0).getGroupId(), groupList.get(0).getWechatUserId(),groupList.get(0).getGuid()
                            , customerPayAcct.getName(), customerPayAcct.getBankNo(),  recipientNoInfo.getReceiptName(), recipientNoInfo.getBankCardNum(), reqVo.getAmount(), reqVo.getReceivedTime(), totalAmount);
                }
            }
            return 1;
        } catch (BaseServiceException e){
            throw e;
        }catch (Exception e) {
            log.error("认领对私打款异常:{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Page<QueryCustPriPayRecordRespVo> queryList(QueryCustPrivPayRecordReqVo reqVo) {

        boolean b = this.buildParam(reqVo);
        if (!b) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        Page<QueryCustPrivPayRecordReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<QueryCustPriPayRecordRespVo> resultPage = baseMapper.queryList(page, reqVo);
        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            return resultPage;
        }

        //负责人、负责人部门、认领人
        List<String> userIds = resultPage.getRecords().stream()
                .flatMap(respVo -> Stream.of(respVo.getResponsId(), respVo.getClaimById()))
                .distinct().collect(Collectors.toList());
        List<SysUser> userList = sysUserMapper.selectBatchIds(userIds);
        Map<String, String> userNameMap = userList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        //查询部门名称
        Map<String, String> userDeptMap = userList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));
        List<String> deptIds = userDeptMap.values().stream().filter(x -> org.apache.commons.lang3.StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        Map<String, String> deptNameMap = CollectionUtil.isNotEmpty(deptIds) ? sysDeptMapper.selectBatchIds(deptIds).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        List<String> reserveFundIds = resultPage.getRecords().stream().map(QueryCustPriPayRecordRespVo::getReserveFundId).distinct().collect(Collectors.toList());
        Map<String, CustomerReserveAcct> reserveAcctMap = customerReserveAcctMapper.queryByIds(reserveFundIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

        List<String> list = null;
        CustomerReserveAcct customerReserveAcct = null;
        for (QueryCustPriPayRecordRespVo respVo : resultPage.getRecords()) {
            //负责人
            respVo.setResponsName(userNameMap.get(respVo.getResponsId()));
            //负责人部门
            respVo.setResponsDept(deptNameMap.get(userDeptMap.get(respVo.getResponsId())));
            //认领人
            respVo.setClaimBy(userNameMap.get(respVo.getClaimById()));

            //资金账户名称
            if (reserveAcctMap.containsKey(respVo.getReserveFundId())) {
                customerReserveAcct = reserveAcctMap.get(respVo.getReserveFundId());
                respVo.setReserveFundName(customerReserveAcct.getDeleted() == 1 ? customerReserveAcct.getName() : customerReserveAcct.getName() + "（已删除）");
            }

            list = JsonUtils.fromJson(respVo.getScreenshot(), List.class);
            respVo.setScreenshotList(list);
        }
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogExecution(typeEnum = ModifyTypeEnum.PRIVATE_MODIFY)
    public Boolean updateRecord(AddCustPrivatePayRecordReqVo reqVo) {

        CustomerPrivatePayRecord customerPrivatePayRecord = baseMapper.selectById(reqVo.getId());
        if (customerPrivatePayRecord == null || customerPrivatePayRecord.getApprovalStatus() == 2) {
            return false;
        }

        CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());
        if (customerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款人id有误");
        }
        RecipientInfo recipientNoInfo = recipientInfoService.getById(reqVo.getReceiptId());
        if (recipientNoInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
        }

        if (CollectionUtils.isEmpty(reqVo.getPayScreenshot())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款截图必传");
        }

        List<CustomerReserveAcct> reserveAcctList = customerReserveAcctMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcct>()
                .eq(CustomerReserveAcct::getCustId, customerPayAcct.getCustId())
                .eq(CustomerReserveAcct::getBusinessType, BaseConstant.BUSINESS_TYPE_CONSUMER));
        if (CollectionUtils.isEmpty(reserveAcctList)) {
            throw new BaseServiceException(ExceptionEnum.CUST_RESERVEACCT_NOT_EXIST);
        }

        BigDecimal beforeAmount = customerPrivatePayRecord.getPayAmount();

        customerPrivatePayRecord = new CustomerPrivatePayRecord();
        customerPrivatePayRecord.setId(reqVo.getId());
        customerPrivatePayRecord.setPayAcctName(customerPayAcct.getName());
        customerPrivatePayRecord.setPayAcctNo(customerPayAcct.getBankNo());
        customerPrivatePayRecord.setCollectAcctName(recipientNoInfo.getReceiptName());
        customerPrivatePayRecord.setCollectAcctNo(recipientNoInfo.getBankCardNum());
        customerPrivatePayRecord.setPayAmount(reqVo.getAmount());
        customerPrivatePayRecord.setReceivedTime(DateUtils.strToDateTime(reqVo.getReceivedTime(), DateUtils.DATETIME_FORMAT));
        customerPrivatePayRecord.setPayScreenshot(JsonUtils.toJson(reqVo.getPayScreenshot()));
//        customerPrivatePayRecord.setClaimTime(new Date());
//        customerPrivatePayRecord.setClaimBy(request.getHeader("userId"));
        customerPrivatePayRecord.setApprovalStatus(1);
        baseMapper.updateById(customerPrivatePayRecord);

        int compareTo = beforeAmount.compareTo(reqVo.getAmount());
        if (compareTo == 0) {
            //价格没变动
            return true;
        } else if (compareTo > 0) {
            //对私减款
            BigDecimal subtract = beforeAmount.subtract(reqVo.getAmount());
            customerReserveAcctService.updateReduceTotalAmount(reserveAcctList.get(0).getId(), subtract, reqVo.getId(), ReserveTranType.PRIVATE_REDUCE.getCode(), true);
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerPayAcct.getCustId());
            customerBill.setTranAmount(subtract);
            customerBill.setTruthAmount(subtract.negate());
            customerBill.setTranId(reqVo.getId());
            customerBill.setReserveFundId(reserveAcctList.get(0).getId());
            customerBill.setTranContent(BillType.PRIVATE_CUST_PAY_CLAIM_REDUCE.getDesc());
            customerBill.setTranCode(BillType.PRIVATE_CUST_PAY_CLAIM_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //对私加款
            BigDecimal subtract = reqVo.getAmount().subtract(beforeAmount);
            //添加资金账户余额
            customerReserveAcctService.updateIncrTotalAmount(reserveAcctList.get(0).getId(), subtract, reqVo.getId(), ReserveTranType.PRIVATE_INCRE.getCode());
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerPayAcct.getCustId());
            customerBill.setTranAmount(subtract);
            customerBill.setTruthAmount(subtract.negate());
            customerBill.setTranId(reqVo.getId());
            customerBill.setReserveFundId(reserveAcctList.get(0).getId());
            customerBill.setTranContent(BillType.PRIVATE_CUST_PAY_CLAIM_INCRE.getDesc());
            customerBill.setTranCode(BillType.PRIVATE_CUST_PAY_CLAIM_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }


        return null;
    }

    /**
     * 校验参数
     * @param reqVo
     */
    public boolean buildParam(QueryCustPrivPayRecordReqVo reqVo){
        if (reqVo.getReceiptId() != null) {
            RecipientInfo recipientInfo = recipientInfoService.getById(reqVo.getReceiptId());
            if (recipientInfo == null) {
                return false;
            }
            reqVo.setCollectAcctNo(recipientInfo.getBankCardNum());
        }

        if (reqVo.getPayAcctId() != null) {
            CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());
            if (customerPayAcct == null) {
                return false;
            }
            reqVo.setPayAcctNo(customerPayAcct.getBankNo());
            reqVo.setPayAcctName(customerPayAcct.getName());
        }
        reqVo.setStartTime(StringUtils.isNotBlank(reqVo.getStartTime()) ? reqVo.getStartTime() + " 00:00:00" : null);
        reqVo.setEndTime(StringUtils.isNotBlank(reqVo.getEndTime()) ? reqVo.getEndTime() + " 23:59:59" : null);
        return true;
    }

    @Override
    public PrivatePayRecordStatisticsRespVo amountStatistics(QueryCustPrivPayRecordReqVo reqVo) {

        boolean b = this.buildParam(reqVo);
        if (!b) {
            return new PrivatePayRecordStatisticsRespVo(BigDecimal.ZERO.toPlainString(), BigDecimal.ZERO.toPlainString());
        }

        PrivatePayRecordStatisticsRespVo returnVo = baseMapper.amountStatistics(reqVo);
        if (returnVo == null) {
            return returnVo;
        }

        //格式化，千分位分隔符
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.CHINA);

        returnVo.setPayAmountStr(returnVo.getPayAmount() != null ? numberFormat.format(returnVo.getPayAmount()) : null);
        returnVo.setExtraAmountStr(returnVo.getExtraAmount() != null ? numberFormat.format(returnVo.getExtraAmount()) : null);

        return returnVo;
    }

    @Override
    public void importExcel(String userId, Long corporateId, String fileUrl) {
        try {
            String path = baseConfig.customerDownloadPath + "file/uploadfile/xhsAdImportRecord/" + fileUrl;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportCustomerPrivatePayRecordVo> importCustomerPrivatePayRecordVoList = ExcelUtils.readExcel(inputStream, ImportCustomerPrivatePayRecordVo.class, 1);
            if (CollectionUtils.isEmpty(importCustomerPrivatePayRecordVoList)) {
                return;
            }
            if (importCustomerPrivatePayRecordVoList.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }

            //去空格
            importCustomerPrivatePayRecordVoList.forEach(x -> TrimFieldsUtil.trimStringFields(x));

            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getCustName, Function.identity(), (x1, x2) -> x1));

            //公司下的收款账户id
            List<Long> recipientIdList = recipientInfoService.list(new LambdaQueryWrapper<RecipientInfo>().in(RecipientInfo::getCorporateId, corporateId)).stream().map(RecipientInfo::getId).collect(Collectors.toList());

            //对私收款信息
            Map<String, RecipientInfo> recipientInfoMap = recipientInfoService.list(new LambdaQueryWrapper<RecipientInfo>()
                            .eq(RecipientInfo::getAccountTypeCode, BaseConstant.BUSINESS_TYPE_CONSUMER)
                            .in(RecipientInfo::getId, recipientIdList))
                    .stream().collect(Collectors.toMap(x -> x.getBankCardNum() + "_" + x.getReceiptName(), Function.identity()));


            //失败记录
            List<ExportCustomerPrivatePayFailRecordVo> failRecordVoList = new ArrayList<>();

            AddCustPrivatePayRecordReqVo addCustPrivatePayRecordReqVo = null;
            for (ImportCustomerPrivatePayRecordVo infoRecordVo : importCustomerPrivatePayRecordVoList) {
                if (StringUtils.isAnyBlank(infoRecordVo.getCustName(), infoRecordVo.getPayUserName(), infoRecordVo.getPayAmount(), infoRecordVo.getCollectAcctName(), infoRecordVo.getCollectAcctNo(),
                        infoRecordVo.getPayTime())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "存在字段为空"));
                    continue;
                }
                if (!customerInfoMap.containsKey(infoRecordVo.getCustName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户不存在重复"));
                    continue;
                }
                if (!Validator.isNumber(infoRecordVo.getPayAmount()) || new BigDecimal(infoRecordVo.getPayAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "打款金额异常"));
                    continue;
                }
                if (!recipientInfoMap.containsKey(infoRecordVo.getCollectAcctNo() + "_" + infoRecordVo.getCollectAcctName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "收款信息未找到"));
                    continue;
                }
                if (!this.isPayTimeValid(infoRecordVo.getPayTime())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "打款时间输入异常"));
                    continue;
                }

                try {
                    addCustPrivatePayRecordReqVo = this.buildPrivatePayRecord(infoRecordVo, customerInfoMap, recipientInfoMap);
                    CustomerPrivatePayRecordService proxy = (CustomerPrivatePayRecordService) AopContext.currentProxy();
                    proxy.add(addCustPrivatePayRecordReqVo);
                } catch (Exception e) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileUrl.substring(0, fileUrl.lastIndexOf(".")) + System.currentTimeMillis() + fileUrl.substring(fileUrl.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {
                String savePath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/";
                File saveFile = new File(savePath + saveFileName);
                FileOutputStream outputStream = new FileOutputStream(saveFile);
                ExcelUtils.writeExcel(failRecordVoList, ExportCustomerPrivatePayFailRecordVo.class, outputStream);
                // 上传到oss
                String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                String endpoint = baseConfig.tosEndpoint;
                String region = baseConfig.tosRegion;
                String bucketName = baseConfig.tosBucketName;
                String objectKey = "custPayRecord".concat("/").concat(saveFileName);
                String allPath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/" + saveFileName;
                FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
                uploadUrl = tosVideoBucketDomain.concat(objectKey);
            }
            // 发送飞书消息
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (!org.springframework.util.StringUtils.hasLength(tenantAccessToken)) {
                log.error("获取租户token失败{}", tenantAccessToken);
                return;
            }
            // 获取飞书消息接收人
            SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getId, userId));
            if (sysUser == null) {
                log.error("获取用户信息失败,用户id：{}", userId);
                return;
            }
            StringBuilder content = new StringBuilder();
            content.append("文件名称: ").append(saveFileName).append("\n");
            content.append("文件总数量: ").append(importCustomerPrivatePayRecordVoList.size()).append("\n");
            content.append("上传成功: ").append(importCustomerPrivatePayRecordVoList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "对私打款记录导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("对私打款记录导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        } catch (IOException e) {
            log.error("导入文件异常:", e);
        }
    }

    /**
     * 构建失败记录
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportCustomerPrivatePayFailRecordVo buildFailRecord(ImportCustomerPrivatePayRecordVo recordVo, String failReason) {
        ExportCustomerPrivatePayFailRecordVo exportCustomerPrivatePayFailRecordVo = BeanUtil.copyProperties(recordVo, ExportCustomerPrivatePayFailRecordVo.class);
        exportCustomerPrivatePayFailRecordVo.setFailReason(failReason);
        return exportCustomerPrivatePayFailRecordVo;
    }

    /**
     * 构建对私打款记录
     * @param infoRecordVo
     * @param customerInfoMap
     * @param recipientInfoMap
     * @return
     */
    private AddCustPrivatePayRecordReqVo buildPrivatePayRecord(ImportCustomerPrivatePayRecordVo infoRecordVo, Map<String, CustomerInfo> customerInfoMap, Map<String, RecipientInfo> recipientInfoMap) {
        AddCustPrivatePayRecordReqVo addCustPrivatePayRecordReqVo = new AddCustPrivatePayRecordReqVo();
        addCustPrivatePayRecordReqVo.setCustId(customerInfoMap.get(infoRecordVo.getCustName()).getId());
        addCustPrivatePayRecordReqVo.setPayUserName(infoRecordVo.getPayUserName());
        addCustPrivatePayRecordReqVo.setAmount(new BigDecimal(infoRecordVo.getPayAmount()));
        addCustPrivatePayRecordReqVo.setReceiptId(recipientInfoMap.get(infoRecordVo.getCollectAcctNo() + "_" + infoRecordVo.getCollectAcctName()).getId());
        addCustPrivatePayRecordReqVo.setPayScreenshot(StringUtils.isNotBlank(infoRecordVo.getPayScreenshot()) ? Arrays.asList(infoRecordVo.getPayScreenshot()) : null);
        addCustPrivatePayRecordReqVo.setReceivedTime(infoRecordVo.getPayTime());
        addCustPrivatePayRecordReqVo.setType(2);
        return addCustPrivatePayRecordReqVo;
    }


    /**
     * 验证 payTime 是否符合 yyyy-MM-dd 格式
     * @return true 如果符合格式，否则 false
     */
    public boolean isPayTimeValid(String payTime) {
        String dateRegex = "^\\d{4}-\\d{2}-\\d{2}$";
        Pattern pattern = Pattern.compile(dateRegex);
        return pattern.matcher(payTime).matches();
    }


    @Override
    public Page<CustPriPayRecordPageRespVo> pageList(QueryCustPrivPayRecordReqVo reqVo) {
        boolean b = this.buildParam(reqVo);
        if (!b) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        Page<CustPriPayRecordPageRespVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<CustPriPayRecordPageRespVo> resultPage = baseMapper.pageList(page, reqVo);
        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            return resultPage;
        }

        List<String> claimByIds = resultPage.getRecords().stream().map(CustPriPayRecordPageRespVo::getClaimById).distinct().collect(Collectors.toList());
        Map<String, String> userNameMap = sysUserMapper.selectBatchIds(claimByIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //认领人
        resultPage.getRecords().forEach(x -> {
            x.setClaimBy(userNameMap.get(x.getClaimById()));
            if (StringUtils.isNotBlank(x.getScreenshot())) {
                List<String> list = JsonUtils.fromJson(x.getScreenshot(), List.class);
                x.setScreenshotList(list);
            }
        });

        return resultPage;
    }

    @Override
    public String amountStatisticsTwo(QueryCustPrivPayRecordReqVo reqVo) {
        boolean b = this.buildParam(reqVo);
        if (!b) {
            return BigDecimal.ZERO.toString();
        }

        BigDecimal bigDecimal = baseMapper.amountStatisticsTwo(reqVo);
        if (bigDecimal == null) {
            return BigDecimal.ZERO.toPlainString();
        }

        //格式化，千分位分隔符
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.CHINA);

        return numberFormat.format(bigDecimal);
    }

    @Override
    public boolean batchApprove(BatchApprovePrivatePayRecordReqVo param) {

        LambdaUpdateWrapper<CustomerPrivatePayRecord> updateWrapper = new LambdaUpdateWrapper<CustomerPrivatePayRecord>()
                .in(CustomerPrivatePayRecord::getId, param.getIds())
                .eq(CustomerPrivatePayRecord::getApprovalStatus, 1)
                .set(CustomerPrivatePayRecord::getApprovalStatus, param.getApprovalStatus())
                .set(StringUtils.isNotBlank(param.getRejectReason()), CustomerPrivatePayRecord::getRejectReason, param.getRejectReason());

        boolean update = this.update(updateWrapper);

        //驳回时发送飞书消息通知
        if (param.getApprovalStatus() == 3) {
            CompletableFuture.runAsync(() -> sendRejectMsg(param));
        }

        return update;
    }

    /**
     * 发送驳回消息
     */
    public void sendRejectMsg(BatchApprovePrivatePayRecordReqVo param) {
        List<String> idList = param.getIds();
        List<CustomerPrivatePayRecord> recordList = baseMapper.selectBatchIds(idList);
        if (CollectionUtil.isEmpty(recordList)) {
            return;
        }
        List<String> custIdList = recordList.stream().map(CustomerPrivatePayRecord::getCustId).distinct().collect(Collectors.toList());

        //客户信息
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIdList);
        Map<String, CustomerInfo> customerInfoMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, Function.identity()));

//        //代理商信息
//        List<Long> agentIds = customerInfoList.stream().map(CustomerInfo::getAgentId).distinct().collect(Collectors.toList());
//        Map<Long, AgentInfo> agentInfoMap = agentInfoMapper.selectBatchIds(agentIds).stream().collect(Collectors.toMap(AgentInfo::getId, Function.identity()));

        //认领人+客户负责人信息
        List<String> userIds = recordList.stream().map(CustomerPrivatePayRecord::getClaimBy).distinct().collect(Collectors.toList());
        userIds.addAll(customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList()));
        userIds = userIds.stream().distinct().collect(Collectors.toList());
        ;
        Map<String, SysUser> userMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));

        Map<Long, CorporateConfigRespVo> corporateConfigMap = new HashMap<>();
        CorporateConfigRespVo corporateConfig = null;
        CustomerInfo customerInfo = null;
        //AgentInfo agentInfo = null;

        for (CustomerPrivatePayRecord privatePayRecord : recordList) {
            if (!customerInfoMap.containsKey(privatePayRecord.getCustId())) {
                continue;
            }
            customerInfo = customerInfoMap.get(privatePayRecord.getCustId());
            //agentInfo = agentInfoMap.get(customerInfo.getAgentId());

            //获取代理商域名配置
            if (corporateConfigMap.containsKey(customerInfo.getCorporateId())) {
                corporateConfig = corporateConfigMap.get(customerInfo.getCorporateId());
            } else {
                //List<AgentConfigInfoRespVo> agentConfigInfoList = agentConfigInfoService.findList(agentInfo.getId(), "MANAGERDOMAIN");
                corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                if (corporateConfig == null) {
                    continue;
                }
                corporateConfigMap.put(customerInfo.getCorporateId(), corporateConfig);
            }

            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("记录ID：").append(privatePayRecord.getId()).append("\n");
            sbMsg.append("所属客户：").append(customerInfo != null ? customerInfo.getCustName() : "").append("\n");
            sbMsg.append("负责人：").append(userMap.get(customerInfo.getResponsId()).getUserName()).append("\n");
            sbMsg.append("打款人：").append(privatePayRecord.getPayAcctName()).append("\n");
            sbMsg.append("打款账户：").append(privatePayRecord.getPayAcctNo()).append("\n");
            sbMsg.append("打款金额：").append(privatePayRecord.getPayAmount().toPlainString()).append("\n");
            sbMsg.append("收款账户：").append(privatePayRecord.getCollectAcctName()).append("\n");
            sbMsg.append("收款账号：").append(privatePayRecord.getCollectAcctNo()).append("\n");
            sbMsg.append("打款时间：").append(DateUtil.formatDateTime(privatePayRecord.getReceivedTime())).append("\n");
            sbMsg.append("驳回原因：").append(param.getRejectReason()).append("\n");

            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));

            log.info("飞书消息内容：{}",sbMsg.toString());
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, userMap.get(privatePayRecord.getClaimBy()).getOpenUserId(), "对私认领单驳回提醒", sbMsg.toString(), "去编辑", corporateConfig.getConfig() + "/#/layout/cliam?cliamType=2&id=" + privatePayRecord.getId(), false);
            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }
    }

//    @Override
//    public Boolean msgConfig(PrivatePayMsgConfigReqVo param) {
//
//        //关闭定时任务
//        this.shutdown(scheduledThreadPoolExecutor);
//
//        if (StringUtils.isAnyBlank(param.getTimeStr(), param.getGroupId()) || param.getDay() == null) {
//            redisUtils.delete(RedisKeyConstant.CUST_PRIVATE_PAY_NOTIFY_CONFIG);
//        } else {
//            param.setSetTingDay(LocalDate.now());
//            redisUtils.setObj(RedisKeyConstant.CUST_PRIVATE_PAY_NOTIFY_CONFIG, param);
//
//            this.executeTask(param);
//        }
//        return true;
//    }
//
//
//    /**
//     * 服务重启后检查配置
//     */
//    @PostConstruct
//    public void start() {
//        log.info("服务启动执行-检查对私打款审核消息提醒");
//        if (!redisUtils.exists(RedisKeyConstant.CUST_PRIVATE_PAY_NOTIFY_CONFIG)) {
//            return;
//        }
//        PrivatePayMsgConfigReqVo param = (PrivatePayMsgConfigReqVo) redisUtils.getObj(RedisKeyConstant.CUST_PRIVATE_PAY_NOTIFY_CONFIG);
//        if (StringUtils.isAnyBlank(param.getTimeStr(), param.getGroupId()) || param.getDay() == null || param.getSetTingDay() == null) {
//            return;
//        }
//        try {
//            Thread.sleep(30);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//        this.executeTask(param);
//    }
//
//
//    /**
//     * 执行
//     * @param param
//     */
//    public void executeTask(PrivatePayMsgConfigReqVo param) {
//        String[] timeArr = param.getTimeStr().split(":");
//        LocalDateTime startTime = LocalDateTime.of(param.getSetTingDay().plusDays(param.getDay() - 1), LocalTime.of(Integer.valueOf(timeArr[0]), Integer.valueOf(timeArr[1]), 0));
//
//        Runnable task = () -> {
//            Long corporateId = 100000L;
//            Long count = baseMapper.queryByCorporateIdAndApprovalStatus(corporateId, 1);
//            if (count > 0) {
//
//                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
//                if (!org.springframework.util.StringUtils.hasLength(tenantAccessToken)) {
//                    log.error("对私打款审核提醒定时任务-获取租户token失败,corporateId={}", corporateId);
//                }
//                feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, param.getGroupId(), "对私打款审核提醒", "对私打款存在待审核打款单，请及时处理！", true);
//            }
//        };
//
//        //执行定时任务
//        scheduleTask(task, startTime, (long) param.getDay());
//    }
//
//    /**
//     * 动态定时任务 从指定时间开始，每隔多少天执行一次
//     * @param task
//     * @param startTime
//     * @param periodDays
//     */
//    public void scheduleTask(Runnable task, LocalDateTime startTime, long periodDays) {
//        // 获取当前时间
//        LocalDateTime now = LocalDateTime.now();
//
//        // 计算初始延迟（毫秒级）
//        long initialDelay = java.time.Duration.between(now, startTime).toMillis();
//
//        // 如果初始延迟为负数，说明指定的开始时间已经过去，需要调整到下一个周期
//        if (initialDelay < 0) {
//            // 计算下一个周期的开始时间
//            LocalDateTime nextStartTime = startTime.plusDays(periodDays);
//            while (nextStartTime.isBefore(now)) {
//                nextStartTime = nextStartTime.plusDays(periodDays);
//            }
//            initialDelay = java.time.Duration.between(now, nextStartTime).toMillis();
//        }
//
//        scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(1);
//
//        // 调度任务
//        scheduledThreadPoolExecutor.scheduleAtFixedRate(task, initialDelay, periodDays * 24 * 60 * 60 * 1000, TimeUnit.MILLISECONDS);
//    }
//
//    /**
//     * 停止任务
//     */
//    public void shutdown(ScheduledThreadPoolExecutor executor) {
//        if (executor != null) {
//            executor.shutdownNow();
//            try {
//                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
//                    executor.shutdownNow();
//                }
//            } catch (InterruptedException e) {
//                executor.shutdownNow();
//            }
//        }
//    }

//    @Override
//    public PrivatePayMsgConfigReqVo getMsgConfigInfo() {
//        if (!redisUtils.exists(RedisKeyConstant.CUST_PRIVATE_PAY_NOTIFY_CONFIG)) {
//            return null;
//        }
//        return (PrivatePayMsgConfigReqVo) redisUtils.getObj(RedisKeyConstant.CUST_PRIVATE_PAY_NOTIFY_CONFIG);
//    }
}

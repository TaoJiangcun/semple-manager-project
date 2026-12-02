package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.ttl.threadpool.TtlExecutors;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.CustPayRecordVo;
import com.semple.manager.base.bean.vo.GetInvoiceAmountVo;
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
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.out.vo.req.UpdateMessageReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName CustomerPayRecordServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/2 16:10
 * @Version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CustomerPayRecordServiceImpl extends ServiceImpl<CustomerPayRecordMapper, CustomerPayRecord> implements CustomerPayRecordService {


    private final CustomerPayRecordMapper customerPayRecordMapper;

    private final CustomerPayAcctService customerPayAcctService;

    private final RecipientInfoService recipientInfoService;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final BaseConfig baseConfig;

    private final RecipientInfoMapper recipientInfoMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final CustomerGroupInfoService customerGroupInfoService;

    private final FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    private final WechatMsgTemplateUtil wechatMsgTemplateUtil;

    private final RedissonClientTemplate redissonClientTemplate;

    private final CustomerReserveAcctService customerReserveAcctService;

    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final RedisUtils redisUtils;

    private final CustomerPayAcctMapper customerPayAcctMapper;

    private final SysModifyLogMapper sysModifyLogMapper;


    @Autowired(required = false)
    private HttpServletRequest request;

    private final SysDeptMapper sysDeptMapper;

    private final CustomerBillMapper customerBillMapper;

    private final FeiShuImFeignService feiShuImFeignService;

    private static final Executor TTL_EXECUTOR = TtlExecutors.getTtlExecutor(Executors.newCachedThreadPool());


    @Override
    public QueryPayRecordRespVo queryList(QueryCustPayRecordListReqVo reqVo) {

//        //设置子线程共享
//        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
//        RequestContextHolder.setRequestAttributes(servletRequestAttributes, true);

        CompletableFuture<BigDecimal> future1 = CompletableFuture.supplyAsync(() -> {
            this.buildParam(reqVo);
            return customerPayRecordMapper.queryTotalAmount(reqVo);
        }, TTL_EXECUTOR);

        CompletableFuture<Page<QueryCustPayRecordListRespVo>> future2 = CompletableFuture.supplyAsync(() -> {
            return this.queryByPage(reqVo);
        }, TTL_EXECUTOR);

        CompletableFuture.allOf(future1, future2);

        QueryPayRecordRespVo payRecordRespVo = new QueryPayRecordRespVo();
        payRecordRespVo.setTotalAmount(future1.join());
        payRecordRespVo.setPage(future2.join());
        return payRecordRespVo;
    }

    /**
     * 构建查询参数
     *
     * @param reqVo
     */
    public void buildParam(QueryCustPayRecordListReqVo reqVo) {
        if (reqVo.getReceiptId() != null) {
            RecipientInfo recipientInfo = recipientInfoService.getById(reqVo.getReceiptId());
            if (recipientInfo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账号id有误");
            }
            reqVo.setCollectAcctName(recipientInfo.getReceiptName());
        }

        if (reqVo.getPayAcctId() != null) {
            CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());
            if (customerPayAcct == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账号id有误");
            }

            reqVo.setPayAcctName(customerPayAcct.getName());
        }

        if (reqVo.getReceiptNoId() != null) {
            RecipientInfo recipientInfoNo = recipientInfoService.getById(reqVo.getReceiptNoId());
            if (recipientInfoNo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
            }
            reqVo.setCollectAcctNo(recipientInfoNo.getBankCardNum());
        }

        if (!StringUtils.isBlank(reqVo.getPayAcctNo())) {
            reqVo.setPayAcctNo(reqVo.getPayAcctNo().replaceAll("\\s|\\r|\\n", ""));
        }
        if (!StringUtils.isBlank(reqVo.getResponsId())) {
            reqVo.setResponsId(reqVo.getResponsId().replaceAll("\\s|\\r|\\n", ""));
        }

        if (!"3".equals(reqVo.getApprovalStatus())) {
            reqVo.setApprovalStatus(reqVo.getApprovalStatus());
        } else {
            reqVo.setApprovalStatus(null);
        }
/*        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        reqVo.setCorporateId(corporateId);*/
    }

    @Override
    public Page<QueryCustPayRecordListRespVo> queryByPage(QueryCustPayRecordListReqVo reqVo) {
        //构建参数
        this.buildParam(reqVo);
        Page<QueryCustPayRecordListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<QueryCustPayRecordListRespVo> respVoPage = customerPayRecordMapper.queryList(page, reqVo);
        if (CollectionUtil.isEmpty(respVoPage.getRecords()) || ObjectUtil.equal(reqVo.getClaimStatus(), "2")) {
            return respVoPage;
        }

        //客户信息
        List<String> custIds = respVoPage.getRecords().stream().map(QueryCustPayRecordListRespVo::getCustId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custIds)) {
            return respVoPage;
        }
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIds);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = sysUserMapper.selectBatchIds(responsIds);
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        respVoPage.getRecords().forEach(x -> {
            if (StringUtils.isNotBlank(x.getCustId())) {
                x.setCustName(custMap.get(x.getCustId()));
                String responsId = custResponseMap.get(x.getCustId());
                x.setResponsName(userMap.get(responsId));
                String deptId = userDeptMap.get(responsId);
                x.setDeptName(deptMap.get(deptId));
            }
        });

        return respVoPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer add(AddCustPayRecordReqVo reqVo) {
        RecipientInfo recipientInfo = recipientInfoService.getById(reqVo.getReceiptId());
        CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());

        if (recipientInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
        }

        if (customerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户id有误");
        }

        if (customerPayAcct.getBusinessType().equals(BaseConstant.BUSINESS_TYPE_CONSUMER)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "只允许补录对公打款");
        }
        //如果是旭银通 则需要填写流水号
        if (StringUtils.isNotEmpty(recipientInfo.getOpeningBankCode()) && recipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_XYT)
                && StringUtils.isEmpty(reqVo.getSerialNum())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款记录流水号不可为空");
        } else if ((StringUtils.isBlank(recipientInfo.getOpeningBankCode()) || StringUtils.isNotEmpty(recipientInfo.getOpeningBankCode()) && !recipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_XYT))
                && reqVo.getBalance() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户余额不可为空");
        }
        //如果是工行的则时间进行处理
        if (StringUtils.isNotEmpty(recipientInfo.getOpeningBankCode()) && recipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_CNBC)
                && StringUtils.isNotEmpty(reqVo.getReceivedTime())) {
            reqVo.setReceivedTime(DateUtils.strDateFormat(reqVo.getReceivedTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS, DateUtils.DATETIME_FORMAT_ZEROS));
        }
        //验证打款记录是否存在
        List<CustomerPayRecord> payRecordList = null;
        if (StringUtils.isNotBlank(reqVo.getSerialNum())) {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("serialNum", reqVo.getSerialNum().replaceAll("\\s|\\r|\\n", ""));
            payRecordList = customerPayRecordMapper.queryPayRecord(paramMap);
        } else {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("payAcctNo", customerPayAcct.getBankNo());
            paramMap.put("payAcctName", customerPayAcct.getName());
            paramMap.put("collectAcctNo", recipientInfo.getBankCardNum());
            paramMap.put("collectAcctName", recipientInfo.getReceiptName());
            paramMap.put("payAmount", reqVo.getPayAmount());
            paramMap.put("receivedTime", reqVo.getReceivedTime());
            paramMap.put("balance", reqVo.getBalance());
            payRecordList = customerPayRecordMapper.queryPayRecord(paramMap);
        }
        if (!CollectionUtils.isEmpty(payRecordList)) {
            throw new BaseServiceException(ExceptionEnum.PAYRECORD_EXIST_CONFIRM);
        }
        try {
            CustomerPayRecord customerPayRecord = new CustomerPayRecord();
            customerPayRecord.setCustId(reqVo.getCustId());
            customerPayRecord.setCollectAcctNo(recipientInfo.getBankCardNum());
            customerPayRecord.setCollectAcctName(recipientInfo.getReceiptName());
            customerPayRecord.setPayAcctNo(customerPayAcct.getBankNo());
            customerPayRecord.setPayAcctName(customerPayAcct.getName());
            customerPayRecord.setApprovalStatus(BaseConstant.PAYRECORD_APPROVE_STATUS_PENDING);
            if (StringUtils.isNotBlank(reqVo.getSerialNum())) {
                customerPayRecord.setSerialNum(reqVo.getSerialNum().replaceAll("\\s|\\r|\\n", ""));
            }
            customerPayRecord.setClaimStatus(BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED);
            customerPayRecord.setClaimBy(request.getHeader("userId"));
            customerPayRecord.setClaimTime(new Date());
            customerPayRecord.setCreateBy(request.getHeader("userId"));
            customerPayRecord.setPayAmount(reqVo.getPayAmount());
            if (reqVo.getBalance() != null) {
                customerPayRecord.setCollectBankBalance(reqVo.getBalance());
            }
            customerPayRecord.setRecordType(BaseConstant.PAYRECORD_TYPE_MANUAL);
            customerPayRecord.setPayScreenshot(reqVo.getPayScreenshot());
            customerPayRecord.setReserveFundId(customerPayAcct.getReserveFundId());
            customerPayRecord.setReceivedTime(DateUtils.strToDateTime(reqVo.getReceivedTime(), DateUtils.DATETIME_FORMAT));
            //新增打款记录
            customerPayRecordMapper.insert(customerPayRecord);

            //添加资金账户余额
            BigDecimal totalAmount = customerReserveAcctService.updateIncrTotalAmount(customerPayAcct.getReserveFundId(), reqVo.getPayAmount(), customerPayRecord.getId(), ReserveTranType.CUST_PAY.getCode());
            CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
            SysUser responsUser = sysUserMapper.selectById(customerInfo.getResponsId());
            if (responsUser != null) {
                feishuMsgTemplateUtil.custPayRecordMsg(responsUser.getCorporateId(), responsUser.getOpenUserId(), customerPayAcct.getName()
                        , recipientInfo.getReceiptName(), customerPayAcct.getName(), reqVo.getPayAmount(), reqVo.getReceivedTime(), customerInfo.getCustName(), totalAmount);
            } else {
                log.info("对公打款监听发送飞书消息 客户负责人为空，发送飞书消息失败，responsId:{}", customerInfo.getResponsId());
            }
            if (customerInfo != null) {
                List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(customerInfo.getId(), "WECHAT_MESSAGE");
                if (!CollectionUtils.isEmpty(groupList)) {
                    wechatMsgTemplateUtil.custPayRecordMsg(groupList.get(0).getGroupId(), groupList.get(0).getWechatUserId(), groupList.get(0).getGuid()
                            , customerPayAcct.getName(), customerPayAcct.getBankNo(), recipientInfo.getReceiptName(), recipientInfo.getBankCardNum(), reqVo.getPayAmount(), reqVo.getReceivedTime(), totalAmount);
                } else {
                    log.info("补录打款记录时。未找到客户对应的群，发送微信消息失败！参数：{}", JsonUtils.toJson(reqVo));
                }
            } else {
                log.info("补录打款记录时。未找到客户，发送微信消息失败！参数：{}", JsonUtils.toJson(reqVo));
            }
        } catch (Exception e) {
            log.error("补录对公打款单异常，异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        return 0;
    }

    @Override
    public Integer submit(AddCustPayRecordReqVo reqVo) {
        RecipientInfo recipientInfo = recipientInfoService.getById(reqVo.getReceiptId());
        CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());

        if (recipientInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
        }

        if (customerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户id有误");
        }

        if (customerPayAcct.getBusinessType().equals(BaseConstant.BUSINESS_TYPE_CONSUMER)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "只允许补录对公打款");
        }
        //如果是工商银行 则需要填写流水号
        if (StringUtils.isNotEmpty(recipientInfo.getOpeningBankCode()) && (recipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_CNBC) || recipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_XYT))
                && StringUtils.isEmpty(reqVo.getSerialNum())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款记录流水号不可为空");
        }
        //验证打款记录是否存在
        List<CustomerPayRecord> payRecordList = null;
        if (StringUtils.isNotBlank(reqVo.getSerialNum())) {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("serialNum", reqVo.getSerialNum().replaceAll("\\s|\\r|\\n", ""));
            payRecordList = customerPayRecordMapper.queryPayRecord(paramMap);
        }
        if (!CollectionUtils.isEmpty(payRecordList)) {
            throw new BaseServiceException(ExceptionEnum.PAYRECORD_EXIST);
        }
        try {
            CustomerPayRecord customerPayRecord = new CustomerPayRecord();
            customerPayRecord.setCustId(reqVo.getCustId());
            customerPayRecord.setCollectAcctNo(recipientInfo.getBankCardNum());
            customerPayRecord.setCollectAcctName(recipientInfo.getReceiptName());
            customerPayRecord.setPayAcctNo(customerPayAcct.getBankNo());
            customerPayRecord.setPayAcctName(customerPayAcct.getName());
            customerPayRecord.setApprovalStatus(BaseConstant.PAYRECORD_APPROVE_STATUS_PENDING);
            if (StringUtils.isNotBlank(reqVo.getSerialNum())) {
                customerPayRecord.setSerialNum(reqVo.getSerialNum().replaceAll("\\s|\\r|\\n", ""));
            }
            customerPayRecord.setClaimStatus(BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED);
            customerPayRecord.setClaimBy(request.getHeader("userId"));
            customerPayRecord.setClaimTime(new Date());
            customerPayRecord.setCreateBy(request.getHeader("userId"));
            customerPayRecord.setPayAmount(reqVo.getPayAmount());
            customerPayRecord.setRecordType(BaseConstant.PAYRECORD_TYPE_MANUAL);
            customerPayRecord.setPayScreenshot(reqVo.getPayScreenshot());
            customerPayRecord.setReserveFundId(customerPayAcct.getReserveFundId());
            if (StringUtils.isNotEmpty(recipientInfo.getOpeningBankCode()) && recipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_CNBC)) {
                customerPayRecord.setReceivedTime(DateUtils.strToDateTime(DateUtils.strDateFormat(reqVo.getReceivedTime(), DateUtils.DATETIME_FORMAT, DateUtils.DATETIME_FORMAT_ZEROS), DateUtils.DATETIME_FORMAT_ZEROS));
            } else {
                customerPayRecord.setReceivedTime(DateUtils.strToDateTime(reqVo.getReceivedTime(), DateUtils.DATETIME_FORMAT));
            }
            //新增打款记录
            customerPayRecordMapper.insert(customerPayRecord);

            //添加资金账户余额
            BigDecimal totalAmount = customerReserveAcctService.updateIncrTotalAmount(customerPayAcct.getReserveFundId(), reqVo.getPayAmount(), customerPayRecord.getId(), ReserveTranType.CUST_PAY.getCode());
            CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
            if (customerInfo != null) {
                SysUser responsUser = sysUserMapper.selectById(customerInfo.getResponsId());
                if (responsUser != null) {
                    //发送飞书消息到账通知
                    feishuMsgTemplateUtil.custPayRecordMsg(responsUser.getCorporateId(), responsUser.getOpenUserId(), customerPayAcct.getName()
                            , recipientInfo.getReceiptName(), customerPayAcct.getName(), reqVo.getPayAmount(), reqVo.getReceivedTime(), customerInfo.getCustName(), totalAmount);
                } else {
                    log.info("对公打款监听发送飞书消息 客户负责人为空，发送飞书消息失败，responsId:{}", customerInfo.getResponsId());
                }
                List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(customerInfo.getId(), "WECHAT_MESSAGE");
                if (!CollectionUtils.isEmpty(groupList)) {
                    wechatMsgTemplateUtil.custPayRecordMsg(groupList.get(0).getGroupId(), groupList.get(0).getWechatUserId(), groupList.get(0).getGuid()
                            , customerPayAcct.getName(), customerPayAcct.getBankNo(), recipientInfo.getReceiptName(), recipientInfo.getBankCardNum(), reqVo.getPayAmount(), reqVo.getReceivedTime(), totalAmount);
                } else {
                    log.info("补录打款记录时。未找到客户对应的群，发送微信消息失败！参数：{}", JsonUtils.toJson(reqVo));
                }
            } else {
                log.info("补录打款记录时。未找到客户，发送微信消息失败！参数：{}", JsonUtils.toJson(reqVo));
            }
        } catch (Exception e) {
            log.error("补录对公打款单异常，异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        return 0;
    }

    @Override
    public Page<QueryCustPaymentInvoiceStatsRespVo> queryPaymentInvoiceStats(QueryPaymentInvoiceStatsReqVo reqVo) {
        // 判断开始时间是否为空或者早于2025-3-1日
        if (reqVo.getStartTime() != null && reqVo.getStartTime().isBefore(LocalDate.of(2025, 3, 1))) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开始时间不能早于2025年3月1日");
        }
        Page<QueryCustPaymentInvoiceStatsRespVo> queryCustPaymentInvoiceStatsRespVoPage;
        if (reqVo.getStartTime() == null) {
            // 当没有打款记录筛选时间时，按客户id降序排序
            reqVo.setStartTime(LocalDate.of(2025, 3, 1));
            reqVo.setEndTime(LocalDate.now());
            Page<CustomerInfo> customerInfoPage = customerInfoMapper.queryCustByPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo.getCorporateId(), reqVo.getCustId());
            if (CollectionUtils.isEmpty(customerInfoPage.getRecords())){
                queryCustPaymentInvoiceStatsRespVoPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize(), customerInfoPage.getTotal());
                queryCustPaymentInvoiceStatsRespVoPage.setRecords(null);
                return queryCustPaymentInvoiceStatsRespVoPage;
            }
            reqVo.setCustIds(customerInfoPage.getRecords().stream().map(CustomerInfo::getId).collect(Collectors.toList()));
            List<QueryCustPaymentInvoiceStatsRespVo> queryCustPaymentInvoiceStatsRespVos = baseMapper.queryCustPaymentStatsByCustIds(reqVo);
            queryCustPaymentInvoiceStatsRespVoPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize(), customerInfoPage.getTotal());
            queryCustPaymentInvoiceStatsRespVoPage.setRecords(queryCustPaymentInvoiceStatsRespVos);
        } else {
            // 获取打款记录有打款的客户信息，按客户id降序
            queryCustPaymentInvoiceStatsRespVoPage = baseMapper.queryCustPaymentStats(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        }
        if (!CollectionUtils.isEmpty(queryCustPaymentInvoiceStatsRespVoPage.getRecords())) {
            // 获取用户信息表
            List<SysUser> sysUsers = sysUserMapper.selectList(new LambdaQueryWrapper<>(SysUser.class).eq(SysUser::getDeleted, 1).eq(SysUser::getCorporateId, reqVo.getCorporateId()));
            Map<String, String> userInfoMap;
            Map<String, String> userDepartmentMap;
            if (!CollectionUtils.isEmpty(sysUsers)) {
                userInfoMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
                userDepartmentMap = sysUsers.stream().filter(sysUser -> StringUtils.isNotEmpty(sysUser.getDeptId())).collect(Collectors.toMap(SysUser::getId, SysUser::getDeptId));
            } else {
                userDepartmentMap = new HashMap<>();
                userInfoMap = new HashMap<>();
            }
            // 获取部门信息
            List<SysDept> sysDepts = sysDeptMapper.selectList(new LambdaQueryWrapper<>(SysDept.class).eq(SysDept::getDeleted, 1).eq(SysDept::getCorporateId, reqVo.getCorporateId()));
            Map<String, String> deptInfoMap;
            if (!CollectionUtils.isEmpty(sysDepts)) {
                deptInfoMap = sysDepts.stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));
            } else {
                deptInfoMap = new HashMap<>();
            }
            queryCustPaymentInvoiceStatsRespVoPage.getRecords().forEach(queryCustPaymentInvoiceStatsRespVo -> {
                // 计算时实际打款金额，实际开票金额，可开票金额
                queryCustPaymentInvoiceStatsRespVo.setAvailablePaymentAmount(queryCustPaymentInvoiceStatsRespVo.getTotalPaymentAmount().subtract(queryCustPaymentInvoiceStatsRespVo.getTotalRefundAmount()));
                queryCustPaymentInvoiceStatsRespVo.setAvailableInvoiceAmount(queryCustPaymentInvoiceStatsRespVo.getTotalInvoiceAmount().subtract(queryCustPaymentInvoiceStatsRespVo.getTotalRedInvoiceAmount()));
                queryCustPaymentInvoiceStatsRespVo.setRemainingInvoiceAmount(queryCustPaymentInvoiceStatsRespVo.getAvailablePaymentAmount().subtract(queryCustPaymentInvoiceStatsRespVo.getAvailableInvoiceAmount()));
                // 设置客户负责人名称和部门
                if (queryCustPaymentInvoiceStatsRespVo.getResponsId() != null && userInfoMap.containsKey(queryCustPaymentInvoiceStatsRespVo.getResponsId())) {
                    queryCustPaymentInvoiceStatsRespVo.setResponsName(userInfoMap.get(queryCustPaymentInvoiceStatsRespVo.getResponsId()));
                    if (userDepartmentMap.containsKey(queryCustPaymentInvoiceStatsRespVo.getResponsId()) && deptInfoMap.containsKey(userDepartmentMap.get(queryCustPaymentInvoiceStatsRespVo.getResponsId()))) {
                        queryCustPaymentInvoiceStatsRespVo.setDeptName(deptInfoMap.get(userDepartmentMap.get(queryCustPaymentInvoiceStatsRespVo.getResponsId())));
                    }
                }
                // 设置媒介名称
                if (queryCustPaymentInvoiceStatsRespVo.getMediumId() != null && userInfoMap.containsKey(queryCustPaymentInvoiceStatsRespVo.getMediumId())) {
                    queryCustPaymentInvoiceStatsRespVo.setMediumName(userInfoMap.get(queryCustPaymentInvoiceStatsRespVo.getMediumId()));
                }
                // 设置商务名称
                if (queryCustPaymentInvoiceStatsRespVo.getBusinessId() != null && userInfoMap.containsKey(queryCustPaymentInvoiceStatsRespVo.getBusinessId())) {
                    queryCustPaymentInvoiceStatsRespVo.setBusinessName(userInfoMap.get(queryCustPaymentInvoiceStatsRespVo.getBusinessId()));
                }
            });
        }
        return queryCustPaymentInvoiceStatsRespVoPage;
    }

    @Override
    public QueryPaymentInvoiceStatsRespVo queryPaymentInvoiceStatsTitle(QueryPaymentInvoiceStatsReqVo reqVo) {
        if (reqVo.getStartTime() != null && reqVo.getStartTime().isBefore(LocalDate.of(2025, 3, 1))) {
            return null;
        }
        QueryPaymentInvoiceStatsRespVo queryPaymentInvoiceStatsRespVo = new QueryPaymentInvoiceStatsRespVo();
        if (reqVo.getStartTime() == null) {
            // 当没有打款记录筛选时间时，按客户id降序排序
            reqVo.setStartTime(LocalDate.of(2025, 3, 1));
            reqVo.setEndTime(LocalDate.now());
            List<String> custIds = customerInfoMapper.queryCustIdByList(reqVo.getCorporateId(), reqVo.getCustId());
            if (CollectionUtils.isEmpty(custIds)) {
                return queryPaymentInvoiceStatsRespVo;
            }
            reqVo.setCustIds(custIds);
            queryPaymentInvoiceStatsRespVo = baseMapper.queryPaymentStats(reqVo, 1);
        } else {
            List<String> custIds = customerInfoMapper.queryCustIdByList(reqVo.getCorporateId(), reqVo.getCustId());
            if (!CollectionUtils.isEmpty(custIds)) {
                reqVo.setCustIds(custIds);
            }
            queryPaymentInvoiceStatsRespVo = baseMapper.queryPaymentStats(reqVo, 2);
        }
        if (queryPaymentInvoiceStatsRespVo != null) {
            queryPaymentInvoiceStatsRespVo.setAvailablePaymentAmount(queryPaymentInvoiceStatsRespVo.getTotalPaymentAmount().subtract(queryPaymentInvoiceStatsRespVo.getTotalRefundAmount()));
            queryPaymentInvoiceStatsRespVo.setAvailableInvoiceAmount(queryPaymentInvoiceStatsRespVo.getTotalInvoiceAmount().subtract(queryPaymentInvoiceStatsRespVo.getTotalRedInvoiceAmount()));
            queryPaymentInvoiceStatsRespVo.setRemainingInvoiceAmount(queryPaymentInvoiceStatsRespVo.getAvailablePaymentAmount().subtract(queryPaymentInvoiceStatsRespVo.getAvailableInvoiceAmount()));
        }
        return queryPaymentInvoiceStatsRespVo;
    }

    @Override
    public Page<QueryCustPaymentInvoiceStatsDetailRespVo> queryPaymentInvoiceStatsDetail(QueryPaymentInvoiceStatsReqVo reqVo) {
        Page<QueryCustPaymentInvoiceStatsDetailRespVo> queryCustPaymentInvoiceStatsDetailRespVoPage = baseMapper.queryPaymentInvoiceStatsDetail(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (!CollectionUtils.isEmpty(queryCustPaymentInvoiceStatsDetailRespVoPage.getRecords())) {
            queryCustPaymentInvoiceStatsDetailRespVoPage.getRecords().forEach(queryCustPaymentInvoiceStatsDetailRespVo -> {
                queryCustPaymentInvoiceStatsDetailRespVo.setAvailablePaymentAmount(queryCustPaymentInvoiceStatsDetailRespVo.getPaymentAmount().subtract(queryCustPaymentInvoiceStatsDetailRespVo.getRefundAmount()));
                queryCustPaymentInvoiceStatsDetailRespVo.setAvailableInvoiceAmount(queryCustPaymentInvoiceStatsDetailRespVo.getInvoiceAmount().subtract(queryCustPaymentInvoiceStatsDetailRespVo.getRedInvoiceAmount()));
                queryCustPaymentInvoiceStatsDetailRespVo.setRemainingInvoiceAmount(queryCustPaymentInvoiceStatsDetailRespVo.getAvailablePaymentAmount().subtract(queryCustPaymentInvoiceStatsDetailRespVo.getAvailableInvoiceAmount()));
            });
        }
        return queryCustPaymentInvoiceStatsDetailRespVoPage;
    }

    @Override
    public BigDecimal queryPaymentInvoiceStatsDetailSum(QueryPaymentInvoiceStatsReqVo reqVo) {
        return baseMapper.queryPaymentInvoiceStatsDetailSum(reqVo);
    }

    @Override
    @Deprecated
    public String exportData(String approvalStatus, Long payAcctId, String payAcctNo, Long receiptId, Long receiptNoId, BigDecimal amount, String startTime, String endTime, String claimStatus, String responsId) {
        List<CustPayRecordVo> exportList = null;
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));

        ExportPayRecordDataReqVo exportDataReq = new ExportPayRecordDataReqVo();
        if (receiptId != null) {
            RecipientInfo recipientInfo = recipientInfoService.getById(receiptId);
            if (recipientInfo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账号id有误");
            }
            exportDataReq.setCollectAcctName(recipientInfo.getReceiptName());
        }

        if (payAcctId != null) {
            CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(payAcctId);
            if (customerPayAcct == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账号id有误");
            }

            exportDataReq.setPayAcctName(customerPayAcct.getName());
        }

        if (receiptNoId != null) {
            RecipientInfo recipientInfoNo = recipientInfoService.getById(receiptNoId);
            if (recipientInfoNo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
            }
            exportDataReq.setCollectAcctNo(recipientInfoNo.getBankCardNum());
        }
        exportDataReq.setApproveStatus(approvalStatus);
        exportDataReq.setPayAcctId(payAcctId);
        exportDataReq.setReceiptId(receiptId);
        exportDataReq.setReceiptNoId(receiptNoId);
        exportDataReq.setAmount(amount);
        exportDataReq.setStartTime(startTime);
        exportDataReq.setEndTime(endTime);
        exportDataReq.setClaimStatus(claimStatus);
        exportDataReq.setCorporateId(corporateId);
        if (!StringUtils.isBlank(payAcctNo)) {
            exportDataReq.setPayAcctNo(payAcctNo.replaceAll("\\s|\\r|\\n", ""));
        }
        if (!StringUtils.isBlank(responsId)) {
            exportDataReq.setResponsId(responsId.replaceAll("\\s|\\r|\\n", ""));
        }

        if (!StringUtils.isEmpty(approvalStatus) && approvalStatus.equals("3")) {
            exportDataReq.setApproveStatus(null);
            exportList = customerPayRecordMapper.queryByStatus(exportDataReq);
        } else {
            exportList = customerPayRecordMapper.queryByStatus(exportDataReq);
        }
        try {
            String name = String.valueOf(System.currentTimeMillis()) + ".xlsx";
            String path = "file".concat(File.separator).concat("downloadfile").concat(File.separator).concat("payrecord").concat(File.separator);
            File filePath = new File(baseConfig.customerDownloadPath.concat(path));
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            String allPath = baseConfig.customerDownloadPath.concat(path).concat(name);
            FileOutputStream fileOutputStream = new FileOutputStream(new File(allPath));
            ExcelUtils.writeExcel(exportList, CustPayRecordVo.class, fileOutputStream);

            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "custPayRecord".concat("/").concat(name);
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出对公打款记录excel 异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Page<QueryClaimListRespVo> queryClaimList(QueryClaimListReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getPayAcctNo())) {
            CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(Long.parseLong(reqVo.getPayAcctNo()));
            if (customerPayAcct == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户id有误");
            }
            reqVo.setPayAcctNo(customerPayAcct.getBankNo());
        }
        if (!StringUtils.isEmpty(reqVo.getCollectAcctNo())) {
            RecipientInfo recipientNoInfo = recipientInfoService.getById(Long.parseLong(reqVo.getCollectAcctNo()));
            if (recipientNoInfo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
            }
            reqVo.setCollectAcctNo(recipientNoInfo.getBankCardNum());
        }
        Page<QueryClaimListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());

        Page<QueryClaimListRespVo> resultPage = customerPayRecordMapper.queryClaimList(page, reqVo);
        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            return resultPage;
        }

        //查询用户名称
        List<String> userIds = resultPage.getRecords().stream()
                .flatMap(respVo -> Stream.of(respVo.getResponsId(), respVo.getClaimBy()))
                .distinct().collect(Collectors.toList());
        List<SysUser> userList = sysUserMapper.selectBatchIds(userIds);
        Map<String, String> userNameMap = userList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        resultPage.getRecords().forEach(x -> {
            x.setResponsName(userNameMap.get(x.getResponsId()));
            x.setClaimBy(userNameMap.get(x.getClaimBy()));
            x.setBussinessType(ObjectUtil.equals(x.getBussinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? "对公" : ObjectUtil.equals(x.getBussinessType(), BaseConstant.BUSINESS_TYPE_CONSUMER) ? "对私" : null);
        });

        return resultPage;
    }

    @Override
    public Page<GetPayRecordRespVo> getPayRecord(GetPayRecordReqVo reqVo) {
        RecipientInfo recipientInfo = recipientInfoService.getById(reqVo.getReceiptId());
        CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(reqVo.getPayAcctId());

        RecipientInfo recipientNoInfo = recipientInfoService.getById(reqVo.getReceiptNoId());
        CustomerPayAcct customerPayAcctNoInfo = customerPayAcctService.queryById(reqVo.getPayAcctNoId());

        if (recipientInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
        }

        if (customerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户id有误");
        }

        if (recipientNoInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账号id有误");
        }

        if (customerPayAcctNoInfo == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账号id有误");
        }
        reqVo.setPayAcctName(customerPayAcct.getName());
        reqVo.setPayAcctNo(customerPayAcctNoInfo.getBankNo());
        reqVo.setCollectAcctName(recipientInfo.getReceiptName());
        reqVo.setCollectAcctNo(recipientNoInfo.getBankCardNum());
        Page<GetPayRecordReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return customerPayRecordMapper.getPayRecord(page, reqVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayRecord(String id, String custId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", id);
        queryWrapper.eq("deleted", BaseConstant.ENABLE);
        CustomerPayRecord payRecord = customerPayRecordMapper.selectOne(queryWrapper);
        if (payRecord == null) {
            //如果已经是已认领状态则不允许修改
            throw new BaseServiceException(ExceptionEnum.PAYRECORD_NOT_EXIST);
        }
        if (payRecord != null && payRecord.getClaimStatus().equals(BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED)) {
            //如果已经是已认领状态则不允许修改
            throw new BaseServiceException(ExceptionEnum.PAYRECORD_CLAIMED_ERROR);
        }
        //判断客户打款账户是否存在
        List<CustomerPayAcct> customerPayAccts = customerPayAcctMapper.selectList(new LambdaQueryWrapper<CustomerPayAcct>().eq(CustomerPayAcct::getCustId, custId)
                .eq(CustomerPayAcct::getBankNo, payRecord.getPayAcctNo()).eq(CustomerPayAcct::getDeleted, 1));
        if (CollectionUtils.isEmpty(customerPayAccts)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户不存该打款账户！");
        }
        //判断客户资金账户是否存在
        QueryWrapper reserveQueryWrapper = new QueryWrapper();
        reserveQueryWrapper.eq("cust_id", custId);
        reserveQueryWrapper.eq("business_type", BaseConstant.BUSINESS_TYPE_BUSINESS);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(reserveQueryWrapper);
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户资金账户不存在");
        }
        //判断客户是否绑定收款账户，若绑定则判断绑定的收款账户与打款记录的收款账户是否一致
        CustomerInfo customerInfo = customerInfoMapper.selectById(custId);
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        if (customerInfo != null && StringUtils.isNotEmpty(customerInfo.getRecipientIds()) && !customerInfo.getRecipientIds().trim().equals("[]")) {
            Map<String, Object> queryCountCustMap = new HashMap<>();
            queryCountCustMap.put("collectAcctNo", payRecord.getCollectAcctNo());
            queryCountCustMap.put("corporateId", corporateId);
            queryCountCustMap.put("custId", customerInfo.getId());
            int count = customerInfoMapper.queryCountByUserId(queryCountCustMap);
            if (count == 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "打款记录与客户指定收款账户不相同");
            }
        }
        try {
            //更新对公打款记录为已认领
            CustomerPayRecord customerPayRecord = new CustomerPayRecord();
            customerPayRecord.setCustId(custId);
            customerPayRecord.setClaimStatus(BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED);
            customerPayRecord.setClaimBy(request.getHeader("userId"));
            customerPayRecord.setClaimTime(new Date());
            customerPayRecord.setId(id);
            customerPayRecord.setReserveFundId(customerReserveAcct.getId());
            customerPayRecordMapper.updateById(customerPayRecord);
            //新增备款金额
            BigDecimal totalAmount = customerReserveAcctService.updateIncrTotalAmount(customerReserveAcct.getId(), payRecord.getPayAmount(), id, ReserveTranType.CUST_PAY.getCode());

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(payRecord.getPayAmount());
            customerBill.setTruthAmount(payRecord.getPayAmount());
            customerBill.setTranId(id);
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.PUBLIC_CUST_PAY_CLAIM_INCRE.getDesc());
            customerBill.setTranCode(BillType.PUBLIC_CUST_PAY_CLAIM_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
            if (customerInfo != null) {
                SysUser responsUser = sysUserMapper.selectById(customerInfo.getResponsId());
                if (responsUser != null) {
                    //发送飞书消息到账通知
                    feishuMsgTemplateUtil.custPayRecordMsg(responsUser.getCorporateId(), responsUser.getOpenUserId(), payRecord.getPayAcctName()
                            , payRecord.getCollectAcctName(), customerReserveAcct.getName(), payRecord.getPayAmount(), DateUtils.dateTimeToStr(payRecord.getReceivedTime(), DateUtils.DATETIME_FORMAT), customerInfo.getCustName(), totalAmount);
                } else {
                    log.info("对公打款监听发送飞书消息 客户负责人为空，发送飞书消息失败，responsId:{}", customerInfo.getResponsId());
                }
                List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(customerInfo.getId(), "WECHAT_MESSAGE");
                if (!CollectionUtils.isEmpty(groupList)) {
                    wechatMsgTemplateUtil.custPayRecordMsg(groupList.get(0).getGroupId(), groupList.get(0).getWechatUserId(), groupList.get(0).getGuid()
                            , payRecord.getPayAcctName(), payRecord.getPayAcctNo(), payRecord.getCollectAcctName(), payRecord.getCollectAcctNo(), payRecord.getPayAmount(), DateUtils.dateTimeToStr(payRecord.getReceivedTime(), DateUtils.DATETIME_FORMAT), totalAmount);
                } else {
                    log.info("补录打款记录时。未找到客户对应的群，发送微信消息失败！");
                }
            }

            //执行飞书回调，降按钮置灰
            String redisKeyPrefix = String.format(RedisKeyConstant.FEISHU_MESSAGE_CORPORATEID_CONTENT_KEY, id, "");
            List<String> keys = redisUtils.scan(redisKeyPrefix + "*", -1);
            if (CollectionUtil.isEmpty(keys)) {
                return;
            }
            for (String key : keys) {
                String[] keyParts = key.split(":");
                if (keyParts.length >= 7) {
                    String messageCorporateId = keyParts[6];
                    if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, Long.valueOf(messageCorporateId)))) {
                        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, Long.valueOf(messageCorporateId)));
                        Map<String, Object> contentJson = new HashMap<>();
                        contentJson.put("type", "template");
                        //更新按钮状态
                        Map<String, Object> msgMap = (Map<String, Object>) redisUtils.getObj(key);
                        log.info("飞书发送消息，msg:{}", JsonUtils.toJson(msgMap));
                        Map<String, Object> variables = JsonUtils.fromJsonMapDeserializer((String) msgMap.get("templateVariable"), Map.class);
                        String messageId = (String) msgMap.get("messageId");
                        log.info("飞书消息模版参数：{}", variables);
                        Map<String, Object> dataMap = new HashMap<>();
                        dataMap.put("template_id", msgMap.get("templateId"));
                        variables.put("main_disable", Boolean.TRUE);
                        variables.put("secondary_disable", Boolean.TRUE);
                        dataMap.put("template_variable", variables);
                        contentJson.put("data", dataMap);
                        log.info("更新按钮参数：{}", JsonUtils.toJson(contentJson));
                        UpdateMessageReqVo updateMessageReqVo = new UpdateMessageReqVo();
                        updateMessageReqVo.setContent(JsonUtils.toJson(contentJson));
                        updateMessageReqVo.setTenantAccessToken(tenantAccessToken);
                        updateMessageReqVo.setMessageId(messageId);
                        Result<Boolean> updateMessageResult = feiShuImFeignService.updateMessage(updateMessageReqVo);
                        log.info("更新按钮结果：{}", updateMessageResult);
                        redisUtils.delete(key);
                    }
                }
            }
        } catch (Exception e) {
            log.error("认领打款异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.PAYRECORD_CLAIMED_UPDATE_ERROR);
        }
    }

    @Override
    public List<GetPayRecordStatusRespVo> getStatusSum(Long payAcctId, String payAcctNo, Long receiptId, Long receiptNoId, BigDecimal amount, String startTime, String endTime, String claimStatus, String responsId, String custId) {
        GetPayRecordStatuSumReqVo reqVo = new GetPayRecordStatuSumReqVo();
        if (receiptId != null) {
            RecipientInfo recipientInfo = recipientInfoService.getById(receiptId);
            if (recipientInfo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账号id有误");
            }
            reqVo.setCollectAcctName(recipientInfo.getReceiptName());
        }

        if (payAcctId != null) {
            CustomerPayAcct customerPayAcct = customerPayAcctService.queryById(payAcctId);
            if (customerPayAcct == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账号id有误");
            }

            reqVo.setPayAcctName(customerPayAcct.getName());
        }
        if (receiptNoId != null) {
            RecipientInfo recipientInfoNo = recipientInfoService.getById(receiptNoId);
            if (recipientInfoNo == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款账户id有误");
            }
            reqVo.setCollectAcctNo(recipientInfoNo.getBankCardNum());
        }

        if (!StringUtils.isBlank(payAcctNo)) {
            reqVo.setPayAcctNo(payAcctNo.replaceAll("\\s|\\r|\\n", ""));
        }

        if (!StringUtils.isBlank(responsId)) {
            reqVo.setResponsId(responsId.replaceAll("\\s|\\r|\\n", ""));
        }

        reqVo.setAmount(amount);
        reqVo.setClaimStatus(claimStatus);
        reqVo.setStartTime(startTime);
        reqVo.setEndTime(endTime);
        reqVo.setCustId(custId);

        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        reqVo.setCorporateId(corporateId);
        reqVo.setApprovalStatus(1);
        Long pendingCount = customerPayRecordMapper.getStatusSum(reqVo);
        reqVo.setApprovalStatus(2);
        Long approvalCount = customerPayRecordMapper.getStatusSum(reqVo);
        reqVo.setApprovalStatus(null);
        Long totalCount = customerPayRecordMapper.getStatusSum(reqVo);
        List<GetPayRecordStatusRespVo> list = new ArrayList<>();
        GetPayRecordStatusRespVo getPayRecordStatus = new GetPayRecordStatusRespVo();
        getPayRecordStatus.setApprovalStatus(BaseConstant.PAYRECORD_APPROVE_STATUS_PENDING);
        getPayRecordStatus.setTotal(pendingCount);
        getPayRecordStatus.setApprovalStatusName("待审核");
        list.add(getPayRecordStatus);
        GetPayRecordStatusRespVo getPayRecord = new GetPayRecordStatusRespVo();
        getPayRecord.setApprovalStatus(BaseConstant.PAYRECORD_APPROVE_STATUS_APPROVED);
        getPayRecord.setTotal(approvalCount);
        getPayRecord.setApprovalStatusName("已审核");
        list.add(getPayRecord);
        GetPayRecordStatusRespVo g = new GetPayRecordStatusRespVo();
        g.setApprovalStatus("3");
        g.setTotal(totalCount);
        g.setApprovalStatusName("全部");
        list.add(g);
        return list;
    }

    @Override
    public void batchInsert(List<BatchInsertPayRecordReqVo> list) {
        if (CollectionUtils.isEmpty(list)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR);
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
                        , amount, reqVo.getTrading_hours(), serialNumber, null);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCustPayRecord(String payAcctName, String payAcctNo, String collectAcctName,
                                 String collectAcctNo, BigDecimal amount, String receiptTime, String serialNum, BigDecimal collectBankBalance) {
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
                //发送飞书消息
                SysUser recipientHeadUser = sysUserMapper.selectById(recipientList.get(0).getHeadId());
                if (recipientHeadUser != null) {
                    feishuMsgTemplateUtil.custPayMsg(recipientHeadUser.getCorporateId(), payAcctName, payAcctNo, collectAcctName, collectAcctNo, amount, receiptTime, recipientHeadUser.getOpenUserId());
                }
                List<String> acctList = redisUtils.lrange(RedisKeyConstant.PAY_ACCT_LIST, 0, -1);
                if ((!CollectionUtils.isEmpty(acctList) && acctList.contains(payAcctNo) && collectAcctNo.equals("12791649399110003"))
                        || (CollectionUtils.isEmpty(acctList) || (!CollectionUtils.isEmpty(acctList) && !acctList.contains(payAcctNo)))) {
                    //查询收款账户对应的代理商id
                    List<String> agentList = agentInfoMapper.queryCollectAcctAgent(collectAcctName, collectAcctNo);
                    if (CollectionUtils.isEmpty(agentList)) {
                        log.info("未匹配到收款账户代理商，收款账户名称：{}，收款账户账号：{},", collectAcctName, collectAcctNo);
                        return;
                    }
                    Map<String, Object> queryCustMap = new HashMap<>();
                    queryCustMap.put("payAcctNo", payAcctNo);
                    queryCustMap.put("corporateId", recipientHeadUser.getCorporateId());
                    //查询根据代理商id 和打款账户账号查询所属客户
                    log.info("查询根据代理商id 和打款账户账号查询所属客户 :{}", JsonUtils.toJson(queryCustMap));
                    List<CustomerInfo> custList = customerInfoMapper.queryCust(queryCustMap);
                    if (CollectionUtils.isEmpty(custList)) {
                        log.info("未匹配到客户");
                    } else if (!CollectionUtils.isEmpty(custList) && custList.size() == 1) {
                        log.info("查询到单个客户");
                        List<GetCustReserveAcctRespVo> reserveAcctList = customerReserveAcctMapper.queryByCustId(custList.get(0).getId(), BaseConstant.BUSINESS_TYPE_BUSINESS);
                        if (!CollectionUtils.isEmpty(reserveAcctList)) {
                            GetCustReserveAcctRespVo reserverAcct = reserveAcctList.get(0);
                            try {

                                //更新打款记录为已认领，认领时间，所属备款账户，所属客户
                                CustomerPayRecord record = new CustomerPayRecord();
                                record.setCustId(custList.get(0).getId());
                                record.setClaimStatus(BaseConstant.PAYRECORD_CLAIM_STATUS_CLAIMED);
                                record.setClaimBy("1");
                                record.setClaimTime(new Date());
                                record.setId(customerPayRecord.getId());
                                record.setReserveFundId(reserverAcct.getId());
                                customerPayRecordMapper.updateById(record);
                                //更新备款金额

                                //执行资金账户加款逻辑
                                CustomerReserveAcct customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(reserverAcct.getId(), amount, customerPayRecord.getId(), ReserveTranType.CUST_PAY.getCode());

                                SysUser responsUser = sysUserMapper.selectById(custList.get(0).getResponsId());
                                if (responsUser != null) {
                                    feishuMsgTemplateUtil.custPayRecordMsg(responsUser.getCorporateId(), responsUser.getOpenUserId(), payAcctName
                                            , collectAcctName, reserverAcct.getName(), amount, receiptTime, custList.get(0).getCustName(), customerReserveAcct.getActualAvailableAmount());
                                } else {
                                    log.info("对公打款监听发送飞书消息 客户负责人为空，发送飞书消息失败，responsId:{}", custList.get(0).getResponsId());
                                }
                                List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(custList.get(0).getId(), "WECHAT_MESSAGE");
                                if (!CollectionUtils.isEmpty(groupList)) {
                                    wechatMsgTemplateUtil.custPayRecordMsg(groupList.get(0).getGroupId(), groupList.get(0).getWechatUserId(), groupList.get(0).getGuid()
                                            , payAcctName, payAcctNo, collectAcctName, collectAcctNo, amount, receiptTime, customerReserveAcct.getActualAvailableAmount());
                                }
                            } catch (Exception e) {
                                log.error("匹配到单客户，更新资金账户时异常,异常信息：{}", ExceptionUtils.getThrowables(e));
                            }
                        }
                    } else if (!CollectionUtils.isEmpty(custList) && custList.size() > 1) {
                        log.info("查询到多个客户");
                        if (recipientHeadUser != null) {
                            //打款记录匹配到多用户，发送飞书消息
                            feishuMsgTemplateUtil.payRecordMatchManyCustMsg(recipientHeadUser.getCorporateId(), custList, Long.parseLong(agentList.get(0)));
                        }
                    }
                } else {
                    log.info("打款账户不走自动认领逻辑，打款账户：{}，s收款账户：{}", payAcctNo, collectAcctNo);
                }
            }
        } catch (Exception e) {
            log.error("添加对公打款记录,匹配客户时异常,异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayRecordCust(UpdatePayRecordCustReqVo reqVo, Long corporateId) {
        if (reqVo.getOptType().equals("1") && StringUtils.isBlank(reqVo.getNewCustId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "新客户必填！");
        }
        if (StringUtils.isBlank(reqVo.getId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款记录必填！");
        }
        String lockKey = String.format(RedisKeyConstant.CUST_PAY_RECORD_KEY, reqVo.getId());
        try {
            if (!redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 10)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作进行中，请勿重复点击");
            }
            CustomerPayRecord payRecord = baseMapper.selectById(reqVo.getId());
            if (payRecord == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "打款记录不存在");
            }
            if (reqVo.getOptType().equals("1")) {
                List<CustomerPayAcct> customerPayAccts = customerPayAcctMapper.selectList(new LambdaQueryWrapper<CustomerPayAcct>().eq(CustomerPayAcct::getCustId, reqVo.getNewCustId())
                        .eq(CustomerPayAcct::getBankNo, payRecord.getPayAcctNo()).eq(CustomerPayAcct::getDeleted, 1));
                if (CollectionUtils.isEmpty(customerPayAccts)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "新客户不存该打款账户！");
                }
            }

            GetReserveAmoutRespVo getReserveAmoutRespVo = reserveAcctCalculateService.getActualEffectiveAmount(payRecord.getReserveFundId());
            if (getReserveAmoutRespVo == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "新客户没有对公类型资金账户");
            }
            if (getReserveAmoutRespVo.getAvailableAmout().compareTo(payRecord.getPayAmount()) < 0) {
                if (reqVo.getOptType().equals("1")) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "原客户资金账户余额不足以抵扣该笔打款");
                } else {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户资金账户余额不足以抵扣该笔打款");
                }
            }


            //判断每笔编辑是否超过5次
            if (sysModifyLogMapper.selectList(new LambdaQueryWrapper<SysModifyLog>()
                    .eq(SysModifyLog::getRelationId, reqVo.getId()).eq(SysModifyLog::getDeleted, 1)).size() >= 5) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "每笔打款仅支持编辑5次，已达上限，无法再次编辑");
            }
            if (reqVo.getOptType().equals("1")) {
                CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(new LambdaQueryWrapper<CustomerReserveAcct>().eq(CustomerReserveAcct::getCustId, reqVo.getNewCustId())
                        .eq(CustomerReserveAcct::getBusinessType, "BUSINESS_TO_BUSINESS").eq(CustomerReserveAcct::getDeleted, 1));
                if (customerReserveAcct != null) {
                    //扣除原客户资金账户余额
                    reserveAcctCalculateService.reduceTotalAmount(payRecord.getReserveFundId(), payRecord.getPayAmount(), reqVo.getId(), ReserveTranType.PUBLIC_REDUCE.getCode(), false);

                    List<CustomerBill> customerBills = new ArrayList<>();
                    //保存账单信息
                    CustomerBill customerBill = new CustomerBill();
                    customerBill.setCustId(payRecord.getCustId());
                    customerBill.setTranAmount(payRecord.getPayAmount());
                    customerBill.setTruthAmount(payRecord.getPayAmount().negate());
                    customerBill.setTranId(reqVo.getId());
                    customerBill.setReserveFundId(payRecord.getReserveFundId());
                    customerBill.setTranContent(BillType.PUBLIC_CUST_PAY_CLAIM_REDUCE.getDesc());
                    customerBill.setTranCode(BillType.PUBLIC_CUST_PAY_CLAIM_REDUCE.getCode());
                    customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                    customerBill.setTranTime(new Date());
                    customerBills.add(customerBill);

                    //增加新客户资金账户余额
                    reserveAcctCalculateService.incrTotalAmount(customerReserveAcct.getId(), payRecord.getPayAmount(), reqVo.getId(), ReserveTranType.CUST_PAY.getCode());

                    //保存账单信息
                    CustomerBill custBill = new CustomerBill();
                    custBill.setCustId(reqVo.getNewCustId());
                    custBill.setTranAmount(payRecord.getPayAmount());
                    custBill.setTruthAmount(payRecord.getPayAmount());
                    custBill.setTranId(reqVo.getId());
                    custBill.setReserveFundId(customerReserveAcct.getId());
                    custBill.setTranContent(BillType.PUBLIC_CUST_PAY_CLAIM_INCRE.getDesc());
                    custBill.setTranCode(BillType.PUBLIC_CUST_PAY_CLAIM_INCRE.getCode());
                    custBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                    custBill.setTranTime(new Date());
                    customerBills.add(custBill);
                    customerBillMapper.insert(customerBills);
                    //更新打款记录 为新的客户
                    CustomerPayRecord updatePayRecord = new CustomerPayRecord();
                    updatePayRecord.setId(reqVo.getId());
                    updatePayRecord.setCustId(reqVo.getNewCustId());
                    updatePayRecord.setReserveFundId(customerReserveAcct.getId());
                    updatePayRecord.setClaimBy(request.getHeader("userId"));
                    updatePayRecord.setUpdateBy(request.getHeader("userId"));
                    updatePayRecord.setUpdateTime(new Date());
                    baseMapper.updateById(updatePayRecord);

                    //添加日志
                    SysModifyLog sysModifyLog = new SysModifyLog();
                    sysModifyLog.setCorporateId(corporateId);
                    sysModifyLog.setType(ModifyTypeEnum.PUBLIC_MODIFY.getType());
                    sysModifyLog.setRelationId(Long.parseLong(reqVo.getId()));
                    Map<String, String> beforeMap = new HashMap<>();
                    beforeMap.put("custId", payRecord.getCustId());
                    Map<String, String> afterMap = new HashMap<>();
                    afterMap.put("custId", reqVo.getNewCustId());
                    sysModifyLog.setBeforeData(JsonUtils.toJson(beforeMap));
                    sysModifyLog.setAfterData(JsonUtils.toJson(afterMap));
                    sysModifyLog.setPlatformId("d463e4f52522b644bbd6c744236ba575");
                    sysModifyLog.setCreateBy(request.getHeader("userId"));
                    sysModifyLogMapper.insert(sysModifyLog);
                } else {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "新客户资金账户不存在");
                }
            } else {
                //扣除原客户资金账户余额
                reserveAcctCalculateService.reduceTotalAmount(payRecord.getReserveFundId(), payRecord.getPayAmount(), reqVo.getId(), ReserveTranType.PUBLIC_REDUCE.getCode(), false);
                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(payRecord.getCustId());
                customerBill.setTranAmount(payRecord.getPayAmount());
                customerBill.setTruthAmount(payRecord.getPayAmount().negate());
                customerBill.setTranId(reqVo.getId());
                customerBill.setReserveFundId(payRecord.getReserveFundId());
                customerBill.setTranContent(BillType.PUBLIC_CUST_PAY_CLAIM_REDUCE.getDesc());
                customerBill.setTranCode(BillType.PUBLIC_CUST_PAY_CLAIM_REDUCE.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
                //更新打款记录 为未认领 认领人和认领时间 清除
                baseMapper.updatePayRecordCust(reqVo.getId(), request.getHeader("userId"));

                //添加日志
                SysModifyLog sysModifyLog = new SysModifyLog();
                sysModifyLog.setCorporateId(corporateId);
                sysModifyLog.setType(ModifyTypeEnum.PUBLIC_MODIFY.getType());
                sysModifyLog.setRelationId(Long.parseLong(reqVo.getId()));
                String beforeData = "{\"custId\":\"" + payRecord.getCustId() + "\",\"payAcctName\":\"" + payRecord.getPayAcctName() + "\",\"payAcctNo\":\"" + payRecord.getPayAcctNo()
                        + "\",\"collectAcctName\":\"" + payRecord.getCollectAcctName() + "\",\"collectAcctNo\":\"" + payRecord.getCollectAcctNo() + "\",\"payAmount\":\"" + payRecord.getPayAmount() + "\",\"receivedTime\":\"" + DateUtils.dateTimeToStr(payRecord.getReceivedTime()) + "\"}";
                Map<String, String> afterMap = new HashMap<>();
                afterMap.put("custId", "取消认领");
                sysModifyLog.setBeforeData(beforeData);
                sysModifyLog.setAfterData(JsonUtils.toJson(afterMap));
                sysModifyLog.setPlatformId("d463e4f52522b644bbd6c744236ba575");
                sysModifyLog.setCreateBy(request.getHeader("userId"));
                sysModifyLogMapper.insert(sysModifyLog);
            }
        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新客户打款记录客户信息异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        } finally {
            redissonClientTemplate.unlock(lockKey);
        }
    }

    @Override
    public List<SubjectInvoiceAmountRespVo> getSubjectInvoiceAmount(Long corporateId, List<String> companyNames,String custId, String startDate, String endDate) {
        List<GetInvoiceAmountVo> subjectPayAmountList = CollectionUtils.isEmpty(companyNames) ? Collections.EMPTY_LIST : customerPayRecordMapper.getSubPayAmount(corporateId, companyNames,custId,startDate, endDate);
        Map<String, GetInvoiceAmountVo> subjectPayAmountMap = CollectionUtils.isEmpty(subjectPayAmountList) ? Collections.EMPTY_MAP : subjectPayAmountList.stream()
                .collect(Collectors.toMap(GetInvoiceAmountVo::getCompanyName, item -> item));
        List<SubjectInvoiceAmountRespVo> subjectInvoiceAmountRespVoList = new ArrayList<>();
        for (String companyName : companyNames) {
            GetInvoiceAmountVo getInvoiceAmountVo = subjectPayAmountMap.get(companyName);
            BigDecimal invoicePayAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalPayAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalPayAmount();

            // 通过主体名称 获取 关联合同的开票金额
            BigDecimal assconInvoiceAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalInvoiceAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalInvoiceAmount();
            BigDecimal assconRedAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalRedAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalRedAmount();
            BigDecimal assconRefundAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalRefundAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalRefundAmount();

            // 已开票金额 = 开票金额 - 红票金额
            BigDecimal invoicedAmount = assconInvoiceAmount.subtract(assconRedAmount);
            // 待开票金额 = 打款金额-已退款金额 - 已开票金额（开票金额 - 红票金额）
            BigDecimal toBeInvoicedAmount = invoicePayAmount
                    .subtract(assconRefundAmount != null ? assconRefundAmount : BigDecimal.ZERO)
                    .subtract(invoicedAmount);
            SubjectInvoiceAmountRespVo subjectInvoiceAmountRespVo = new SubjectInvoiceAmountRespVo();
            subjectInvoiceAmountRespVo.setSubjectName(companyName);
            subjectInvoiceAmountRespVo.setPayAmount(getInvoiceAmountVo == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalPayAmount());
            subjectInvoiceAmountRespVo.setInvoicedAmount(invoicedAmount);
            subjectInvoiceAmountRespVo.setToBeInvoicedAmount(toBeInvoicedAmount);
            subjectInvoiceAmountRespVoList.add(subjectInvoiceAmountRespVo);
        }
        return subjectInvoiceAmountRespVoList;
    }

    @Override
    public List<SubjectInvoiceAmountRespVo> getCustSubjectPayAmount(Long corporateId, String custId, String startDate, String endDate) {
        log.info("getCustSubjectPayAmount ,getCustSubjectPayAmount: corporateId:{},custId:{},startDate:{},endDate:{}",corporateId,custId,startDate,endDate);
        List<GetInvoiceAmountVo> subjectPayAmountList =  customerPayRecordMapper.getCustSubjectPayAmount(corporateId, custId, startDate, endDate);
        List<SubjectInvoiceAmountRespVo> subjectInvoiceAmountRespVoList = new ArrayList<>();
        for (GetInvoiceAmountVo getInvoiceAmountVo : subjectPayAmountList) {
            BigDecimal invoicePayAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalPayAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalPayAmount();

            // 通过主体名称 获取 关联合同的开票金额
            BigDecimal assconInvoiceAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalInvoiceAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalInvoiceAmount();
            BigDecimal assconRedAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalRedAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalRedAmount();
            BigDecimal assconRefundAmount = getInvoiceAmountVo == null || getInvoiceAmountVo.getTotalRefundAmount() == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalRefundAmount();

            // 已开票金额 = 开票金额 - 红票金额
            BigDecimal invoicedAmount = assconInvoiceAmount.subtract(assconRedAmount);
            // 待开票金额 = 打款金额-已退款金额 - 已开票金额（开票金额 - 红票金额）
            BigDecimal toBeInvoicedAmount = invoicePayAmount
                    .subtract(assconRefundAmount != null ? assconRefundAmount : BigDecimal.ZERO)
                    .subtract(invoicedAmount);
            SubjectInvoiceAmountRespVo subjectInvoiceAmountRespVo = new SubjectInvoiceAmountRespVo();
            subjectInvoiceAmountRespVo.setSubjectName(getInvoiceAmountVo.getCompanyName());
            subjectInvoiceAmountRespVo.setPayAmount(getInvoiceAmountVo == null ? BigDecimal.ZERO : getInvoiceAmountVo.getTotalPayAmount());
            subjectInvoiceAmountRespVo.setInvoicedAmount(invoicedAmount);
            subjectInvoiceAmountRespVo.setToBeInvoicedAmount(toBeInvoicedAmount);
            subjectInvoiceAmountRespVoList.add(subjectInvoiceAmountRespVo);
        }
        log.info("getCustSubjectPayAmount result:{}",JsonUtils.toJson(subjectInvoiceAmountRespVoList));
        return subjectInvoiceAmountRespVoList;
    }

    @Override
    public void cleanMsg() {
        //执行飞书回调，降按钮置灰
        String redisKeyPrefix = RedisKeyConstant.FEISHU_MESSAGE_CORPORATEID_CONTENT_KEY.replace("%s:%s", "");
        List<String> keys = redisUtils.scan(redisKeyPrefix + "*", -1);
        if (CollectionUtil.isEmpty(keys)) {
            return;
        }

        List<String> ids = new ArrayList<>();
        for (String key : keys) {
            String[] keyParts = key.split(":");
            ids.add(keyParts[5]);
        }

        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        ids = ids.stream().distinct().collect(Collectors.toList());

        //已认领
        List<String> claimIds = baseMapper.selectBatchIds(ids).stream().filter(x -> StringUtils.isNotBlank(x.getCustId()) && ObjectUtil.equal(x.getClaimStatus(), "1")).map(CustomerPayRecord::getId).collect(Collectors.toList());

        keys = keys.stream().filter(x -> claimIds.contains(x.split(":")[5])).collect(Collectors.toList());

        for (String key : keys) {
            String[] keyParts = key.split(":");
            if (keyParts.length >= 7) {
                String messageCorporateId = keyParts[6];
                if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, Long.valueOf(messageCorporateId)))) {
                    String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, Long.valueOf(messageCorporateId)));
                    Map<String, Object> contentJson = new HashMap<>();
                    contentJson.put("type", "template");
                    //更新按钮状态
                    Map<String, Object> msgMap = (Map<String, Object>) redisUtils.getObj(key);
                    log.info("飞书发送消息，msg:{}", JsonUtils.toJson(msgMap));
                    Map<String, Object> variables = JsonUtils.fromJsonMapDeserializer((String) msgMap.get("templateVariable"), Map.class);
                    String messageId = (String) msgMap.get("messageId");
                    log.info("飞书消息模版参数：{}", variables);
                    Map<String, Object> dataMap = new HashMap<>();
                    dataMap.put("template_id", msgMap.get("templateId"));
                    variables.put("main_disable", Boolean.TRUE);
                    variables.put("secondary_disable", Boolean.TRUE);
                    dataMap.put("template_variable", variables);
                    contentJson.put("data", dataMap);
                    log.info("更新按钮参数：{}", JsonUtils.toJson(contentJson));
                    UpdateMessageReqVo updateMessageReqVo = new UpdateMessageReqVo();
                    updateMessageReqVo.setContent(JsonUtils.toJson(contentJson));
                    updateMessageReqVo.setMessageId(messageId);
                    updateMessageReqVo.setTenantAccessToken(tenantAccessToken);
                    Result<Boolean> updateMessageResult = feiShuImFeignService.updateMessage(updateMessageReqVo);
                    log.info("更新按钮结果：{}", updateMessageResult);
                    redisUtils.delete(key);
                }
            }
        }
    }
}

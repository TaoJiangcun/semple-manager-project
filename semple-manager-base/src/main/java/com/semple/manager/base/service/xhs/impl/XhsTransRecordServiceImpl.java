package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.bean.xhs.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.enums.OceanTransferStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.mapper.xhs.*;
import com.semple.manager.base.service.ocean.CustomerReserveAcctService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.service.xhs.XhsTransRecordService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.req.xhs.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.*;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/3/20 10:20
 * @description: 小红书转账交易记录
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class XhsTransRecordServiceImpl extends ServiceImpl<XhsTransRecordMapper, XhsTransRecord> implements XhsTransRecordService {

    @Autowired(required = false)
    private HttpServletRequest request;

    private final XhsTransRecordDetailMapper xhsTransRecordDetailMapper;
    private final CustomerReserveAcctMapper customerReserveAcctMapper;
    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    private final CustomerReserveAcctService customerReserveAcctService;
    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;
    private final CustomerInfoMapper customerInfoMapper;
    private final BaseConfig baseConfig;
    private final RedisUtils redisUtils;
    private final SysUserMapper sysUserMapper;
    private final FeiShuImFeignService feiShuImFeignService;
    private final AgentInfoMapper agentInfoMapper;
    private final XhsRebateInfoMapper xhsRebateInfoMapper;
    private final RebateTypeMapper rebateTypeMapper;
    private final SysDeptMapper sysDeptMapper;
    private final ReserveAcctCalculateService reserveAcctCalculateService;
    private final XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

    private final RabbitTemplate rabbitTemplate;

    private final CustomerBillMapper customerBillMapper;

    private final XhsAdvertiserAcctInfoService xhsAdvertiserAcctInfoService;

    private final XhsRebateInfoService xhsRebateInfoService;

    private final XhsTransRecordWalletDetailMapper xhsTransRecordWalletDetailMapper;

    @Override
    public void add(List<AddXhsTransRecordReqVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        List<XhsTransRecord> transRecordList = new ArrayList<>();
        for (AddXhsTransRecordReqVo reqVo : list) {
            XhsTransRecord transRecord = new XhsTransRecord();
            BeanUtils.copyProperties(reqVo, transRecord);
            transRecord.setTranVoucher(StringUtils.isNotBlank(transRecord.getTranVoucher()) ? JSONUtil.toJsonStr(Arrays.asList(transRecord.getTranVoucher())) : null);
            transRecordList.add(transRecord);
        }
        baseMapper.insert(transRecordList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateFailStatus(XhsUpdateTransRecordFailStatusReqVo reqVo) {
        try {
            XhsTransRecord transRecord = new XhsTransRecord();
            transRecord.setTranStatus(reqVo.getTranStatus());
            transRecord.setReason(reqVo.getReason());
            transRecord.setTranTime(new Date());
            QueryWrapper<XhsTransRecord> queryWrapperDetail = new QueryWrapper<>();
            queryWrapperDetail.in("id", Arrays.asList(reqVo.getIds()));
            baseMapper.update(transRecord, queryWrapperDetail);
            if (reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType()) {
                //更新冻结金额 = 冻结金额 - 充值金额
                reserveAcctCalculateService.toFrozen(reqVo.getCustomerReserveId(), reqVo.getRebateAmount().negate(), null, null, false);
            }
            return 1;
        } catch (Exception e) {
            log.error("交易失败，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateTransSuccessRespVo updateSuccessStatus(UpdateTransStatusReqVo updateReqVo) {
        UpdateTransSuccessRespVo updateTransSuccessRespVo = null;
        CustomerReserveAcct customerReserveAcct = null;
        try {
            for (UpdateTransStatusSuccessReqVo reqVo : updateReqVo.getList()) {
                updateTransSuccessRespVo = new UpdateTransSuccessRespVo();
                XhsTransRecord transRecord = new XhsTransRecord();
                transRecord.setId(reqVo.getId());
                transRecord.setTranStatus(reqVo.getTranStatus());
                transRecord.setTranTime(DateUtils.strToDateTime(reqVo.getTranTime(), DateUtils.DATETIME_FORMAT));
                transRecord.setTranVoucher(StringUtils.isNotBlank(reqVo.getTranVoucher()) ? JSONUtil.toJsonStr(Arrays.asList(reqVo.getTranVoucher())) : null);
                transRecord.setRebateAmount(reqVo.getReabteAmount());
                //transRecord.setTruthAmount(reqVo.getTruthAmount());
                transRecord.setTransNo(reqVo.getTransNo());
                baseMapper.updateById(transRecord);
                if (reqVo.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus() || reqVo.getTranStatus() == TransferStatusEnum.TRANSFER_PART.getStatus()) {
                    List<XhsTransRecordDetail> detailList = new ArrayList<XhsTransRecordDetail>();
                    for (AddXhsTransRecordDetailReqVo addTransDetail : reqVo.getXhsDetailList()) {
                        XhsTransRecordDetail transRecordDetail = new XhsTransRecordDetail();
                        BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                        transRecordDetail.setTranTime(DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
                        detailList.add(transRecordDetail);
                    }
                    xhsTransRecordDetailMapper.insert(detailList);
                    if (reqVo.getTransType() == TransferTypeEnum.RECHARGE.getType()) {

                        //执行资金账户扣款逻辑
                        customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(reqVo.getCustomerReserveId(), reqVo.getReabteAmount().abs(), reqVo.getId(), ReserveTranType.ADV_RECHARGE.getCode(), true);
                    } else if (reqVo.getTransType() == TransferTypeEnum.REFUND.getType()) {

                        //执行资金账户加款逻辑
                        customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(reqVo.getCustomerReserveId(), reqVo.getReabteAmount().abs(), reqVo.getId(), ReserveTranType.REFUND_RESERVE.getCode());
                    } else if (reqVo.getTransType() == TransferTypeEnum.TRANS.getType()) {
                        //如果转款账户返点后的金额大于收款方返点后的金额，则多余的金额自动转到该客户的备款账户中，
                        if (reqVo.getPayRebateAmount().compareTo(reqVo.getCollectRebateAmount()) > 0) {
                            BigDecimal amount = reqVo.getPayRebateAmount().subtract(reqVo.getCollectRebateAmount());

                            //执行资金账户加款逻辑
                            customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(reqVo.getCustomerReserveId(), amount, reqVo.getId(), ReserveTranType.TRANS_RESERVE.getCode());

                        } else if (reqVo.getPayRebateAmount().compareTo(reqVo.getCollectRebateAmount()) == 0) {

                            customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getCustomerReserveId());

                            CustomerReserveAcctTranDetail customerReserveAcctTranDetail = reserveAcctCalculateService.buildTranDetail(customerReserveAcct, BigDecimal.ZERO, reqVo.getId(), ReserveTranType.TRANS_RESERVE.getCode(), "无");
                            customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
                        } else if (reqVo.getPayRebateAmount().compareTo(reqVo.getCollectRebateAmount()) < 0) {
                            //如果转款账户返点后的金额小于收款方返点后的金额，则资金账户需要扣减 收款方返点后的金额减去转账账户返点后的 金额 ，
                            BigDecimal amount = reqVo.getCollectRebateAmount().subtract(reqVo.getPayRebateAmount());

                            //执行资金账户扣款逻辑
                            customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(reqVo.getCustomerReserveId(), amount, reqVo.getId(), ReserveTranType.TRANS_SUPPLY.getCode(), true);
                        }
                    }
                }
            }

            //批量插入客户账单信息
            if (!CollectionUtils.isEmpty(updateReqVo.getBillList())) {
                List<CustomerBill> custBillList = new ArrayList<>();
                for (CustBillReqVo bill : updateReqVo.getBillList()) {
                    CustomerBill custBill = new CustomerBill();
                    BeanUtils.copyProperties(bill, custBill);
                    custBillList.add(custBill);
                }
                customerBillMapper.insert(custBillList);
            }
            updateTransSuccessRespVo.setReserveName(customerReserveAcct.getName());
            updateTransSuccessRespVo.setReserveAmount(customerReserveAcct.getActualAvailableAmount());
            return updateTransSuccessRespVo;
        } catch (Exception e) {
            log.error("交易成功，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public int updateStatus(String[] ids, int tranStatus, String reason) {
        XhsTransRecord transRecord = new XhsTransRecord();
        transRecord.setTranStatus(tranStatus);
        transRecord.setReason(reason);
        transRecord.setTranTime(new Date());
        QueryWrapper<XhsTransRecord> queryWrapperDetail = new QueryWrapper<>();
        queryWrapperDetail.in("id", Arrays.asList(ids));
        return baseMapper.update(transRecord,queryWrapperDetail);
    }

    @Override
    public Map<String, List<GetAdvRechargeRespVo>> queryAdvRechagreList(List<String> advertiserIds) {
        Map<String, List<GetAdvRechargeRespVo>> resultMap = new HashMap<>();
        for (String advertiserId : advertiserIds) {
            List<GetAdvRechargeRespVo> list = baseMapper.queryByAdvId(advertiserId);
            if (!CollectionUtils.isEmpty(list)) {
                resultMap.put(advertiserId, list);
            }
        }
        return resultMap;
    }

    @Override
    public Page<QueryTransRecordRespVo> queryList(QueryTransRecordListReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getTranOutAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranOutAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranOutAdvId(Long.parseLong(reqVo.getTranOutAcct()));
            } else {
                reqVo.setTranOutName(reqVo.getTranOutAcct());
            }
        }
        if (!StringUtils.isEmpty(reqVo.getTranInAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranInAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranInAdvId(Long.parseLong(reqVo.getTranInAcct()));
            } else {
                reqVo.setTranInName(reqVo.getTranInAcct());
            }
        }

        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }
        reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
        Page<QueryTransRecordListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return baseMapper.queryList(page, reqVo);
    }

    @Override
    public String exportData(QueryTransRecordListReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getTranOutAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranOutAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranOutAdvId(Long.parseLong(reqVo.getTranOutAcct()));
            } else {
                reqVo.setTranOutName(reqVo.getTranOutAcct());
            }
        }
        if (!StringUtils.isEmpty(reqVo.getTranInAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getTranInAcct().trim());
            if (matcher.matches()) {
                reqVo.setTranInAdvId(Long.parseLong(reqVo.getTranInAcct()));
            } else {
                reqVo.setTranInName(reqVo.getTranInAcct());
            }
        }
        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }
        try {
            reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
            List<ExportTransRecordVo> exportList = baseMapper.queryAll(reqVo);
            String name = String.valueOf(System.currentTimeMillis()) + ".xlsx";
            String path = "file".concat(File.separator).concat("downloadfile").concat(File.separator).concat("transrecord").concat(File.separator);
            File filePath = new File(baseConfig.customerDownloadPath.concat(path));
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            String allPath = baseConfig.customerDownloadPath.concat(path).concat(name);
            FileOutputStream fileOutputStream = new FileOutputStream(new File(allPath));
            ExcelUtils.writeExcel(exportList, ExportTransRecordVo.class, fileOutputStream);
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "transRecord".concat("/").concat(name);
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出交易记录excel 异常：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public Integer getRecordStatus(String id) {
        XhsTransRecord record = baseMapper.selectById(id);
        return record.getTranStatus();
    }

    @Override
    public EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsTransferInfoReqVo reqVo, boolean isImport) {

        //判断正整数
        if (!isImport && new BigDecimal(reqVo.getAmount()).compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "金额只能为正数");
        }
        //判断时间
        if (!isValidDate(reqVo.getTranTime())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作时间格式异常");
        }
        if (DateUtil.parseDateTime(reqVo.getTranTime()).after(new Date())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作时间不能大于当前时间");
        }
        return this.buildEnterOrderByRecord(reqVo);
    }

    /**
     * 判断是不是正整数
     * @param str
     * @return
     */
    public boolean isPositiveInteger(String str) {
        return StringUtils.isNotBlank(str) && str.matches("\\d+");
    }

    /**
     * 验证 dateStr 是否符合 yyyy-MM-dd HH:mm:ss 格式
     * @return true 如果符合格式，否则 false
     */
    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }
        try {
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }


    /**
     * 根据转账单单条记录查询对应的交易信息
     * @param reqVo
     * @return
     */
    public EnterOrderTransferRecordRespVo buildEnterOrderByRecord(QueryXhsTransferInfoReqVo reqVo) {

        //广告账户
        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, reqVo.getSubAdvertiserId()));
        if (xhsAdvertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户信息未找到");
        }
        //资金账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getCustomerReserveId());
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户信息未找到");
        }
        //所属客户
        CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户信息未找到");
        }
        //校验信息匹配
        if (!Objects.equals(customerInfo.getId(), xhsAdvertiserAcctInfo.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "子账户ID不属于当前客户");
        }
        if (!Objects.equals(customerInfo.getId(), customerReserveAcct.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不属于当前客户");
        }

        //负责人
        SysUser sysUser = customerInfo != null ? sysUserMapper.selectById(customerInfo.getResponsId()) : null;

        //转账类型 1:充值（代理商账户转账到客户广告账户） 2：退款（客户广告账户转账到代理商账户） 3：转账（客户广告账户A转账到客户广告账户B）
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(reqVo.getTransferType());

        //转账记录
        EnterOrderTransferRecordRespVo transferRecord = new EnterOrderTransferRecordRespVo();
        transferRecord.setId(IdUtil.getSnowflake().nextId());
        transferRecord.setTransactionTime(reqVo.getTranTime());
        transferRecord.setType(typeEnum.getName());
        transferRecord.setUserId(reqVo.getUserId());

        if (typeEnum == TransferTypeEnum.RECHARGE) {
            //充值（代理商账户转账到客户广告账户）
            transferRecord.setReceiveAccountName(xhsAdvertiserAcctInfo.getSubAdvertiserName());
            transferRecord.setReceiveAccountId(reqVo.getSubAdvertiserId());
        } else {
            //退款（客户广告账户转账到代理商账户）
            transferRecord.setPayAccountName(xhsAdvertiserAcctInfo.getSubAdvertiserName());
            transferRecord.setPayAccountId(reqVo.getSubAdvertiserId());
        }
        transferRecord.setAmount(new BigDecimal(reqVo.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        transferRecord.setCustName(customerInfo.getCustName());
        transferRecord.setCustId(customerInfo.getId());
        transferRecord.setResponName(sysUser != null ? sysUser.getUserName() : null);
        if (sysUser != null && StringUtils.isNotBlank(sysUser.getDeptId())) {
            SysDept sysDept = sysDeptMapper.selectById(sysUser.getDeptId());
            transferRecord.setResponDept(sysDept != null ? sysDept.getDeptName() : null);
        }
        transferRecord.setTransferStatus(OceanTransferStatusEnum.TRANSFER_SUCCESS.getName());
        transferRecord.setAgentId(xhsAdvertiserAcctInfo.getAgentId());
        transferRecord.setPayVoucher(reqVo.getPayVoucher());
        //查询明细项
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, customerInfo.getId(), xhsAdvertiserAcctInfo.getSubAdvertiserId(), transferRecord, customerReserveAcct.getId());
        transferRecord.setChildren(transactionDetailList);
        return transferRecord;
    }



    /**
     * 构建交易明细
     * @param typeEnum 交易类型 {@link TransferTypeEnum}
     * @param custId 客户id
     * @param advertiserId 广告账户id（充值时-只有唯一的广告账户id，转账时-传接收方广告账户id，总得来说 充值和转账都是接收方转账id 退款用不到）
     * @param transferRecord 转账记录
     * @param fundAccountId 资金账户id
     * @return
     */
    public List<EnterOrderTransactionDetailsRespVo> buildDetails(TransferTypeEnum typeEnum, String custId, String advertiserId, EnterOrderTransferRecordRespVo transferRecord, String fundAccountId) {
        List<EnterOrderTransactionDetailsRespVo> list = new ArrayList<>();
        List<TransactionDetailsPointReqVo> pointInfoList = null;
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        //交易金额
        BigDecimal tradeAmount = new BigDecimal(transferRecord.getAmount());
        //===============充值场景===============
        if (typeEnum == TransferTypeEnum.RECHARGE) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            detailsRespVo.setId(IdUtil.getSnowflake().nextId());
            detailsRespVo.setType(typeEnum.getName());
            detailsRespVo.setAccountId(transferRecord.getReceiveAccountId());
            detailsRespVo.setAccountName(transferRecord.getReceiveAccountName());
            detailsRespVo.setTransactionAmount(transferRecord.getAmount());

            //查询广告账户信息
            QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(advertiserId);

            //查询客户的资金账户（对公、对私）
            CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
            }

            //返点 金额相关信息
            pointInfoList = new ArrayList<>();
            //返点
            BigDecimal rebatePoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? queryAdvAcctRespVo.getPublicPolicy() : queryAdvAcctRespVo.getPrivatePolicy();
            pointInfoList.add(this.buildPointInfo(rebatePoint.toPlainString(), queryAdvAcctRespVo.getRebateTypeName(), customerReserveAcct.getName(), customerReserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, queryAdvAcctRespVo);

            detailsRespVo.setRelationTransNo(null);
            list.add(detailsRespVo);
            return list;
        }

        //===============退款场景===============
        //查询广告账户对应的支付记录+已退款金额
        List<GetAdvRechargeRespVo> respVoList = baseMapper.queryByAdvId(transferRecord.getPayAccountId());
        //过滤已全退，只查询在交易时间之前
        respVoList = respVoList.stream().filter(x -> x.getAmount().compareTo(x.getRefundAmount()) > 0 && x.getTranTime().before(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT))).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(respVoList) && typeEnum.getType() == TransferTypeEnum.REFUND.getType()) {
            //没查到交易记录时 退款场景直接返回null，转账时需要返回一条充值信息
            return Collections.EMPTY_LIST;
        }

        //查到交易记录就处理
        if (CollectionUtil.isNotEmpty(respVoList)) {
            //按交易时倒序
            Collections.sort(respVoList, Comparator.comparing(GetAdvRechargeRespVo::getTranTime).reversed());

            //过滤逻辑 这里获取最新一条可退单记录，只取和最新记录相同资金账户id的记录，就是保证统一，最新一条是对公就都是对公，最新一条是对私就都是对私
            String customerReserveId = respVoList.get(0).getCustomerReserveId();
            respVoList = respVoList.stream().filter(x -> ObjectUtil.equals(x.getCustomerReserveId(), customerReserveId)).collect(Collectors.toList());

            //遍历充值记录，计算充值记录可退款金额正好满足退款金额的数据索引
            int index = -1;
            BigDecimal amount = BigDecimal.ZERO;
            GetAdvRechargeRespVo advRechargeRespVo = null;
            for (int i = 0; i < respVoList.size(); i++) {
                advRechargeRespVo = respVoList.get(i);
                //每笔充值记录的剩余可退金额
                amount = amount.add(advRechargeRespVo.getAmount().subtract(advRechargeRespVo.getRefundAmount()));
                if (amount.compareTo(tradeAmount) >= 0) {
                    //这里做处理 金额会正好到达预期金额
                    advRechargeRespVo.setAmount(advRechargeRespVo.getAmount().subtract(amount.subtract(tradeAmount)));
                    index = i;
                    break;
                }
            }
            respVoList = index != -1 ? respVoList.subList(0, index + 1) : respVoList;

            for (GetAdvRechargeRespVo respVo : respVoList) {
                detailsRespVo = new EnterOrderTransactionDetailsRespVo();
                detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
                detailsRespVo.setAccountId(transferRecord.getPayAccountId());
                detailsRespVo.setAccountName(transferRecord.getPayAccountName());
                //交易金额
                detailsRespVo.setTransactionAmount(respVo.getAmount().subtract(respVo.getRefundAmount()).toPlainString());

                pointInfoList = new ArrayList<>();
                pointInfoList.add(this.buildPointInfo(respVo.getRebatePolicy().toPlainString(), respVo.getRebateTypeName(), respVo.getCustomerReserveName(), respVo.getCustomerReserveId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
                //返点信息
                detailsRespVo.setPointInfoList(pointInfoList);

                detailsRespVo.setAgentName(respVo.getAgentName());
//                detailsRespVo.setAcctTypeName(respVo.getAcctTypeName());
//                detailsRespVo.setAcctTypeId(respVo.getAcctTypeId());
//                detailsRespVo.setIndustryTypeName(respVo.getIndustryClassName());
//                detailsRespVo.setIndustryTypeId(respVo.getIndustryClassId());
//                detailsRespVo.setSystemTagName(respVo.getSystemTagName());
//                detailsRespVo.setSystemTagId(respVo.getSystemTagId());
                //这里关联记录id
                detailsRespVo.setRelationTransNo(respVo.getTranRecordId().toString());
                detailsRespVo.setTranOutId(respVo.getId());
                list.add(detailsRespVo);
            }
        }


        list.forEach(x -> {
            x.setId(IdUtil.getSnowflake().nextId());
            x.setTransactionAmount(new BigDecimal(x.getTransactionAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        });
        return list;
    }

    @Override
    public List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo) {

        CustomerReserveAcct reserveAcct = customerReserveAcctMapper.selectById(transactionDetailsReqVo.getFundAccountId());
        if (reserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
        }

        //查询广告账户详情
        QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(transactionDetailsReqVo.getAdvertiserId());

        List<TransactionDetailsPointReqVo> pointInfoList = null;

        List<EnterOrderTransactionDetailsRespVo> detailsList = new ArrayList<>();
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        for (TransactionDetailsPointReqVo point : transactionDetailsReqVo.getPointReqVoList()) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            //交易类型
            detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
            //广告账户
            detailsRespVo.setAccountId(queryAdvAcctRespVo.getAdvertiserId());
            detailsRespVo.setAccountName(queryAdvAcctRespVo.getAdvertiserName());
            //交易金额
            detailsRespVo.setTransactionAmount(new BigDecimal(point.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());

            pointInfoList = new ArrayList<>();
            pointInfoList.add(this.buildPointInfo(point.getRebatePoint(), point.getRebateTypeName(), reserveAcct.getName(), reserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));

            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, queryAdvAcctRespVo);

            detailsList.add(detailsRespVo);
        }

        detailsList.forEach(x -> x.setId(IdUtil.getSnowflake().nextId()));

        return detailsList;
    }

    /**
     * 根据广告账户id，查询广告账户详情
     * @param advertiserId 广告账户id
     */
    private QueryAdvAcctRespVo queryByAdvertiserId(String advertiserId) {

        //广告账户
        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, advertiserId));
        if (xhsAdvertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到广告账户");
        }

        //返点
        XhsRebateInfo rebateInfo = xhsRebateInfoMapper.selectOne(new LambdaQueryWrapper<XhsRebateInfo>()
                .eq(XhsRebateInfo::getAdvertiserAcctInfoId, xhsAdvertiserAcctInfo.getId())
                .eq(XhsRebateInfo::getCustId, xhsAdvertiserAcctInfo.getCustId())
                .eq(XhsRebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE.getCode()));
        if (rebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到广告账户返点信息");
        }

        //代理商
        AgentInfo agentInfo = agentInfoMapper.selectById(xhsAdvertiserAcctInfo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到广告账户代理商信息");
        }

        //返点类型
        RebateType rebateType = rebateTypeMapper.selectById(rebateInfo.getRebateType());
        if (rebateType == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到广告账户返点类型信息");
        }

        //小红书代理商类型id 名称
        List<XhsAcctTypeInfo> xhsAcctTypeInfoList = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>()
                .eq(XhsAcctTypeInfo::getAgentId, xhsAdvertiserAcctInfo.getAgentId()));

        QueryAdvAcctRespVo queryAdvAcctRespVo = new QueryAdvAcctRespVo();
        queryAdvAcctRespVo.setPublicPolicy(rebateInfo.getPublicPolicy());
        queryAdvAcctRespVo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
        queryAdvAcctRespVo.setRebateTypeName(rebateType.getRebateTypeName());
        queryAdvAcctRespVo.setAgentName(agentInfo.getAgentName());
        queryAdvAcctRespVo.setAdvertiserName(xhsAdvertiserAcctInfo.getSubAdvertiserName());
        queryAdvAcctRespVo.setAdvertiserId(xhsAdvertiserAcctInfo.getSubAdvertiserId());

        if (CollectionUtil.isNotEmpty(xhsAcctTypeInfoList)) {
            queryAdvAcctRespVo.setAcctTypeName(xhsAcctTypeInfoList.get(0).getAcctTypeName());
            queryAdvAcctRespVo.setAcctTypeId(xhsAcctTypeInfoList.get(0).getId());
        }
        return queryAdvAcctRespVo;
    }

    /**
     * 构建返点明细
     * @param rebatePoint 返点政策
     * @param rebateTypeName 返点类型名称
     * @param fundAccount 资金账户名称
     * @param fundAccountId 资金账户ID
     * @param transactionAmount 交易金额
     * @return
     */
    private TransactionDetailsPointReqVo buildPointInfo(String rebatePoint, String rebateTypeName, String fundAccount, String fundAccountId, BigDecimal transactionAmount) {
        TransactionDetailsPointReqVo pointReqVo = new TransactionDetailsPointReqVo();
        //返点政策（保留2位小数）
        pointReqVo.setRebatePoint(new BigDecimal(rebatePoint).setScale(2, RoundingMode.HALF_UP).toPlainString());
        //返点类型名称
        pointReqVo.setRebateTypeName(rebateTypeName);
        //交易金额
        pointReqVo.setAmount(transactionAmount.toPlainString());
        //资金账户名称
        pointReqVo.setFundAccount(fundAccount);
        //资金账户ID
        pointReqVo.setFundAccountId(fundAccountId);
        //实付金额
        pointReqVo.setPaymentAmount(ReturnPointUtil.getPostReturnAmount(pointReqVo.getRebateTypeName(), new BigDecimal(pointReqVo.getRebatePoint()), transactionAmount).toPlainString());
        return pointReqVo;
    }

    /**
     * 填充信息 代理商名称、账户分类、行业分类、系统标签
     * @param detailsRespVo 被填充对象
     * @param queryAdvAcctRespVo 广告账号详情
     */
    private void fillAccInfo(EnterOrderTransactionDetailsRespVo detailsRespVo, QueryAdvAcctRespVo queryAdvAcctRespVo) {
        detailsRespVo.setAgentName(queryAdvAcctRespVo.getAgentName());
        detailsRespVo.setAcctTypeId(queryAdvAcctRespVo.getAcctTypeId());
        detailsRespVo.setAcctTypeName(queryAdvAcctRespVo.getAcctTypeName());
//        detailsRespVo.setIndustryTypeName(queryAdvAcctRespVo.getIndustryTypeName());
//        detailsRespVo.setIndustryTypeId(queryAdvAcctRespVo.getIndustryTypeId());
//        detailsRespVo.setSystemTagName(queryAdvAcctRespVo.getSystemTagName());
//        detailsRespVo.setSystemTagId(queryAdvAcctRespVo.getSystemTagId());
    }

    @Override
    public Boolean saveTransRecord(QueryXhsTransferInfoReqVo param, boolean isImport) {

        //校验是否重复导入 根据操作时间、所属客户、子账号ID做唯一性校验
        LambdaQueryWrapper<XhsTransRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsTransRecord::getCustId, param.getCustId());
        queryWrapper.eq(XhsTransRecord::getTranTime, param.getTranTime());
        if (ObjectUtil.equals(param.getTransferType(), TransferTypeEnum.RECHARGE.getType())) {
            //充值（代理商账户转账到客户广告账户）
            queryWrapper.eq(XhsTransRecord::getTranInAdvId, param.getSubAdvertiserId());
        } else {
            //退款（客户广告账户转账到代理商账户）
            queryWrapper.eq(XhsTransRecord::getTranOutAdvId, param.getSubAdvertiserId());
        }
        Long count = baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "重复提交");
        }

        EnterOrderTransferRecordRespVo transferRecordRespVo = this.queryTransferInfo(param, isImport);

        XhsTransRecordService proxy = (XhsTransRecordService) AopContext.currentProxy();
        proxy.executeSaveRecord(transferRecordRespVo, param);
        return true;
    }

    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryXhsTransferInfoReqVo param) {

        Integer type = param.getTransferType();

        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        if (!ObjectUtil.equals(transferRecord.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_SUCCESS.getName())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "转账记录状态异常");
        }

        //交易金额
        BigDecimal amount = new BigDecimal(transferRecord.getAmount());
        //资金账户变更金额
        BigDecimal changeAmount = amount;
        //转账时 退款实付金额是否够充值实付金额
        boolean transferAmountEnough = true;

        if (type == TransferTypeEnum.RECHARGE.getType()) {
            //===============充值场景===============

            //交易明细
            EnterOrderTransactionDetailsRespVo detailsRespVo = transactionDetailList.get(0);

            if (StringUtils.isBlank(transferRecord.getCustName()) || CollectionUtil.isEmpty(detailsRespVo.getPointInfoList())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单信息不完整，请补充后再补录该订单");
            }
            //返点信息
            TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);
            //充值 资金账户用户自己选的时候 这里把选定的值放进去，后面会用
            detailsRespVo.getPointInfoList().clear();
            detailsRespVo.getPointInfoList().add(pointReqVo);

        } else if (type == TransferTypeEnum.REFUND.getType()) {
            //===============退款场景===============

            //是否正常订单（可以查询到交易明细就是正常单）
            if (CollectionUtil.isEmpty(transactionDetailList) && CollectionUtil.isEmpty(param.getPointReqVoList())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未补充退款单");
            }
            if (CollectionUtil.isEmpty(transactionDetailList)) {
                transactionDetailList = new ArrayList<>();
            }

            //补录信息
            if (CollectionUtil.isNotEmpty(param.getPointReqVoList())) {
                XhsTransactionDetailsReqVo transactionDetailsReqVo = new XhsTransactionDetailsReqVo();
                transactionDetailsReqVo.setAdvertiserId(param.getSubAdvertiserId());
                transactionDetailsReqVo.setFundAccountId(param.getPointReqVoList().get(0).getFundAccountId());
                transactionDetailsReqVo.setPointReqVoList(param.getPointReqVoList());
                transactionDetailList.addAll(this.findFillInfo(transactionDetailsReqVo));
            }
            //判断明细交易金额 == 交易金额
            BigDecimal transactionAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getTransactionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (transactionAmount.compareTo(amount) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "明细中的交易金额相加需等于交易记录的交易金额");
            }

            //退款的实际到账金额取支付金额相加
            changeAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            changeAmount = changeAmount.abs();
        }

        //退款、转账时 校验退款记录的广告账户和资金账户是否唯一
        if (type != TransferTypeEnum.RECHARGE.getType() && !this.checkDataValidation(transactionDetailList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "退款记录广告账户和资金账户不唯一");
        }

        //这里将未查到交易明细，手动增加交易单时的数据也保存进去
        transferRecord.setChildren(transactionDetailList);

        //任意一条明细记录的资金账户id
        String fundAccountId = transactionDetailList.get(0).getPointInfoList().get(0).getFundAccountId();
        //开启改变资金账户余额
        String uuid = null;
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //1.变更资金账户余额，返回uuid(唯一值，和id类型)  此时资金账户的交易金额就是真实变更金额（转账只算差额）
            TransactionDetailsPointReqVo pointInfo = getPointInfo(type, transferRecord.getChildren());
            uuid = changeReserveAcct(fundAccountId,transferRecord.getCustId(), changeAmount, type, pointInfo, transferAmountEnough);
        }

        //2.保存交易记录和交易记录详情 返回交易记录id 此时转账记录的金额就是转账单金额（转账只算差额）
        XhsTransRecordService proxy = (XhsTransRecordService) AopContext.currentProxy();
        String recordId = proxy.saveRecords(type, transferRecord, getRemainAmount(fundAccountId), param.getChangeFundAccount(), param.getDeductFundRemark());

        //开启改变资金账户余额
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, recordId);
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, recordId);
            customerBillUpdateWrapper.set(CustomerBill::getTranNo, recordId);
            customerBillMapper.update(customerBillUpdateWrapper);
        }
    }

    /**
     * 校验数据有效性（同一笔单（子单），退款记录的广告账户和资金账户应该是唯一）
     * @param transactionDetailList
     * @return
     */
    public boolean checkDataValidation(List<EnterOrderTransactionDetailsRespVo> transactionDetailList) {
        long accountIdCount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(EnterOrderTransactionDetailsRespVo::getAccountId).distinct().count();
        Long fundAccountIdCount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> x.getPointInfoList().get(0).getFundAccountId()).distinct().count();
        return accountIdCount == 1 && fundAccountIdCount == 1;
    }

    /**
     * 返回资金账户的剩余金额
     * @param fundAccountId 资金账户id
     * @return
     */
    public BigDecimal getRemainAmount(String fundAccountId){
        //剩余金额 （账户余额-垫款已用-已冻结）
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
        return customerReserveAcct.getActualAvailableAmount();
    }


    /**
     * 资金账户余额变更
     * @param fundAccountId 资金账户id
     * @param amount 变更金额（正数）
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param pointInfo 返点相关信息
     */
    public String changeReserveAcct(String fundAccountId,String custId, BigDecimal amount, Integer type, TransactionDetailsPointReqVo pointInfo, boolean transferAmountEnough) {
        //这里自己生成uuid作为transNo，后面根据这个uuid来更新真正的uuid
        String uuid = String.valueOf(IdUtil.getSnowflake().nextId());
        //交易类型
        String tranType = type == TransferTypeEnum.RECHARGE.getType() ? ReserveTranType.ADV_RECHARGE.getCode() : type == TransferTypeEnum.REFUND.getType() ? ReserveTranType.REFUND_RESERVE.getCode() : ReserveTranType.TRANS_RESERVE.getCode();
        //转账不够抵扣需要补差
        if (!transferAmountEnough) {
            tranType = ReserveTranType.TRANS_SUPPLY.getCode();
        }

        //充值需计算返点后金额，退款转账是在外面就已经计算好了
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            amount = ReturnPointUtil.getPostReturnAmount(pointInfo.getRebateTypeName(), new BigDecimal(pointInfo.getRebatePoint()), amount);
        }
        if (type == TransferTypeEnum.REFUND.getType() || (type == TransferTypeEnum.TRANS.getType() && transferAmountEnough)) {
            //退款或者转账时差额大于0
            //===============资金账户加钱===============
            customerReserveAcctService.updateIncrTotalAmount(fundAccountId, amount, uuid, tranType);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount);
            customerBill.setTranId(uuid);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //充值 或者转账时差额小于0
            //查询备款账户可用金额
            GetReserveAmoutRespVo reserveAmount = reserveAcctCalculateService.getActualEffectiveAmount(fundAccountId);
            if (reserveAmount.getAvailableAmout().compareTo(amount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法补录 资金账户余额不足");
            }
            //===============资金账户扣钱===============
            customerReserveAcctService.updateReduceTotalAmount(fundAccountId, amount, uuid, tranType, Boolean.TRUE);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount.negate());
            customerBill.setTranId(uuid);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        return uuid;
    }


    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     */
    @Override
    public String saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount, String deductFundRemark) {
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

        //当前代理商账号信息
        List<XhsAcctTypeInfo> xhsAcctTypeInfoList = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>()
                .eq(XhsAcctTypeInfo::getAgentId, transferRecord.getAgentId()));

        //转账记录
        XhsTransRecord transRecord = new XhsTransRecord();
        transRecord.setCustId(transferRecord.getCustId());
        transRecord.setAgentId(transferRecord.getAgentId());
        transRecord.setAcctTypeName(detailsRespVo.getAcctTypeName());
        transRecord.setAcctTypeId(detailsRespVo.getAcctTypeId());
        transRecord.setTranVoucher(transferRecord.getPayVoucher());
        //transRecord.setTranCapitalType(OceanTransferCapitalTypeEnum.getByName(transferRecord.getCapitalType()).getType());
        //交易金额
        transRecord.setAmount(new BigDecimal(transferRecord.getAmount()));
        //返点后金额 转账场景取退款记录实付金额
        if (type == TransferTypeEnum.TRANS.getType()) {
            //退款实付金额
            BigDecimal refundAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            //充值实付金额
            BigDecimal payAmount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.RECHARGE.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            transRecord.setRebateAmount(refundAmount.subtract(payAmount));
        } else {
            transRecord.setRebateAmount(transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        transRecord.setRemainAmount(remainAmount);
        //充值时 返点政策和返点类型才赋值，因为关联的多条充值单返点和类型可能不同
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            transRecord.setRebatePolicy(new BigDecimal(pointReqVo.getRebatePoint()));
            transRecord.setRebateTypeName(pointReqVo.getRebateTypeName());
            //充值时取负数
            transRecord.setRebateAmount(transRecord.getRebateAmount().negate());
        }
        transRecord.setCustomerReserveId(pointReqVo.getFundAccountId());

        transRecord.setTranInAdvId(StringUtils.isNotBlank(transferRecord.getReceiveAccountId())? transferRecord.getReceiveAccountId() : null);
        transRecord.setTranInAdvName(transferRecord.getReceiveAccountName());
        transRecord.setTranOutAdvId(StringUtils.isNotBlank(transferRecord.getPayAccountId())? transferRecord.getPayAccountId() : null);
        transRecord.setTranOutAdvName(transferRecord.getPayAccountName());
        transRecord.setTranType(type);
        transRecord.setTranTime(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT));
        transRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        transRecord.setOrderType(2);
        transRecord.setChangeReserve(changeFundAccount);
        transRecord.setDeductFundRemark(deductFundRemark);
        transRecord.setCreateBy(transferRecord.getUserId());

        //补单时，自动填充转入/转出代理商信息
        if (CollectionUtil.isNotEmpty(xhsAcctTypeInfoList)) {
            XhsAcctTypeInfo xhsAcctTypeInfo = xhsAcctTypeInfoList.get(0);
            if (type == TransferTypeEnum.RECHARGE.getType()) {
                transRecord.setTranOutAdvId(xhsAcctTypeInfo.getVirtualSellerId());
                transRecord.setTranOutAdvName(xhsAcctTypeInfo.getAcctTypeName());
            } else if (type == TransferTypeEnum.REFUND.getType()) {
                transRecord.setTranInAdvId(xhsAcctTypeInfo.getVirtualSellerId());
                transRecord.setTranInAdvName(xhsAcctTypeInfo.getAcctTypeName());
            }
        }

        baseMapper.insert(transRecord);

        List<XhsTransRecordDetail> transRecordDetailList = new ArrayList<>();
        XhsTransRecordDetail transRecordDetail = null;
        for (EnterOrderTransactionDetailsRespVo respVo : transactionDetailList) {
            //返点、实付金额相关
            TransactionDetailsPointReqVo point = respVo.getPointInfoList().get(0);

            transRecordDetail = new XhsTransRecordDetail();
            transRecordDetail.setId(null);
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setAdvertiserId(respVo.getAccountId());
            transRecordDetail.setAdvertiserName(respVo.getAccountName());
            transRecordDetail.setSystemTagName(respVo.getSystemTagName());
            transRecordDetail.setSystemTagId(respVo.getSystemTagId());
            transRecordDetail.setAcctTypeName(respVo.getAcctTypeName());
            transRecordDetail.setAcctTypeId(respVo.getAcctTypeId());
            transRecordDetail.setCustomerReserveName(point.getFundAccount());
            transRecordDetail.setCustomerReserveId(point.getFundAccountId());
            transRecordDetail.setIndustryClassName(respVo.getIndustryTypeName());
            transRecordDetail.setIndustryClassId(respVo.getIndustryTypeId());
            transRecordDetail.setAgentName(respVo.getAgentName());
            transRecordDetail.setAgentId(transRecord.getAgentId());
            //营销平台
            //transRecordDetail.setPlatformName(platformInfoMapper.queryNameByAdvertiserId(transRecordDetail.getAdvertiserId()));
            transRecordDetail.setAmount(new BigDecimal(respVo.getTransactionAmount()));
            transRecordDetail.setRebateAmount(new BigDecimal(point.getPaymentAmount()));
            transRecordDetail.setRebatePolicy(new BigDecimal(point.getRebatePoint()));
            transRecordDetail.setRebateTypeName(point.getRebateTypeName());
            transRecordDetail.setTransNo(transRecord.getTransNo());
            //关联充值id
            transRecordDetail.setTranOutId(respVo.getTranOutId());
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setTranType(ObjectUtil.equal(respVo.getType(), TransferTypeEnum.RECHARGE.getName()) ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
            transRecordDetail.setTranTime(transRecord.getTranTime());
            transRecordDetail.setCreateBy(transferRecord.getUserId());
            transRecordDetailList.add(transRecordDetail);
        }
        xhsTransRecordDetailMapper.insert(transRecordDetailList);
        return transRecord.getId();
    }


    /**
     * 获取交易记录里的返点信息
     * @param type
     * @param transactionDetailList
     * @return
     */
    public TransactionDetailsPointReqVo getPointInfo(int type, List<EnterOrderTransactionDetailsRespVo> transactionDetailList) {
        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        return detailsRespVo.getPointInfoList().get(0);
    }

    @Override
    public Page<EnterXhsOrderTransferRecordRespVo> supplementPage(SupplementPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);
        param.setCorporateId(param.getCorporateId());
        Page<EnterXhsOrderTransferRecordRespVo> page = baseMapper.supplementPage(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        List<Long> recordIds = page.getRecords().stream().map(EnterXhsOrderTransferRecordRespVo::getId).collect(Collectors.toList());
        Map<String, List<XhsTransRecordDetail>> tranDetailMap = xhsTransRecordDetailMapper.selectList(new LambdaQueryWrapper<XhsTransRecordDetail>()
                .in(XhsTransRecordDetail::getTranId, recordIds)).stream().collect(Collectors.groupingBy(XhsTransRecordDetail::getTranId));

        //剩余金额
        List<String> ids = page.getRecords().stream().map(x -> String.valueOf(x.getId())).collect(Collectors.toList());
        Map<String, BigDecimal> map = customerReserveAcctTranDetailMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>().in(CustomerReserveAcctTranDetail::getTranNo, ids)).stream().collect(Collectors.toMap(CustomerReserveAcctTranDetail::getTranNo, s -> Optional.ofNullable(s.getTotalAmount()).orElse(BigDecimal.ZERO), (k1, k2) -> k2));

        page.getRecords().forEach(x -> {
            //交易金额
            x.setAmount(new BigDecimal(x.getAmount()).toPlainString());
            //实付金额
            BigDecimal paymentAmount = new BigDecimal(x.getPaymentAmount());
//            if (x.getType() == TransferTypeEnum.RECHARGE.getType()) {
//                paymentAmount = paymentAmount.negate();
//            }
            x.setPaymentAmount(paymentAmount.toPlainString());
            //剩余金额
            if (x.getOrderType() == 1 && x.getTranStatus() == TransferStatusEnum.SUCCESS.getStatus()) {
                x.setRemainAmount(map.getOrDefault(String.valueOf(x.getId()), BigDecimal.ZERO).toPlainString());
            } else {
                x.setRemainAmount("-");
            }

            if (ObjectUtil.equal(param.getPageSize(), AbstractExtendStrategy.EXPORT_MAX_PAGESIZE)) {
                return;
            }

            //详情
            x.setChildren(buildDetailsRespVo(tranDetailMap.getOrDefault(x.getId().toString(), Collections.EMPTY_LIST)));

            x.getChildren().forEach(xx -> {
                xx.setType(x.getType());
                xx.setAccountId(x.getType() == TransferTypeEnum.RECHARGE.getType() ? x.getTranInAdvId() : x.getTranOutAdvId());
                xx.setAccountName(x.getType() == TransferTypeEnum.RECHARGE.getType() ? x.getTranInAdvName() : x.getTranOutAdvName());
                xx.setCustName(x.getCustName());
            });
        });
        return page;
    }

    /**
     * 构建详情
     * @param recordDetailList
     * @return
     */
    public List<EnterXhsOrderTransactionDetailsRespVo> buildDetailsRespVo(List<XhsTransRecordDetail> recordDetailList) {
        List<EnterXhsOrderTransactionDetailsRespVo> children = new ArrayList<>();
        EnterXhsOrderTransactionDetailsRespVo detailsRespVo = null;

        for (XhsTransRecordDetail detail : recordDetailList) {
            detailsRespVo = new EnterXhsOrderTransactionDetailsRespVo();
            detailsRespVo.setId(detail.getId());
            detailsRespVo.setTransactionAmount(detail.getAmount().toPlainString());
            detailsRespVo.setRebateTypeName(detail.getRebateTypeName());
            detailsRespVo.setRebatePoint(detail.getRebatePolicy().toPlainString());
            detailsRespVo.setPaymentAmount(detail.getRebateAmount().toPlainString());
            detailsRespVo.setFundAccountName(detail.getCustomerReserveName());
            detailsRespVo.setAgentName(detail.getAgentName());
            detailsRespVo.setRelationTransId(this.queryRelationTransId(detail.getTranOutId()));
            children.add(detailsRespVo);
        }
        return children;
    }

    /**
     *
     * 根据关联的充值单交易明细id，找到对应的充值记录id
     * @param tranOutId
     * @return
     */
    public Long queryRelationTransId(String tranOutId) {
        if (StringUtils.isBlank(tranOutId)) {
            return null;
        }
        XhsTransRecordDetail xhsTransRecordDetail = xhsTransRecordDetailMapper.selectById(tranOutId);
        return xhsTransRecordDetail != null ? Long.valueOf(xhsTransRecordDetail.getTranId()) : null;
    }

    @Override
    public void importExcel(String userId, Long corporateId, String fileName) {
        try {
            String path = baseConfig.customerDownloadPath + "file/uploadfile/xhsAdImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportXhsTransRecordVo> importXhsTransRecordVoList = ExcelUtils.readExcel(inputStream, ImportXhsTransRecordVo.class, 1);
            if (CollectionUtils.isEmpty(importXhsTransRecordVoList)) {
                return;
            }
            //操作时间正序
            importXhsTransRecordVoList = importXhsTransRecordVoList.stream().sorted(Comparator.comparing(ImportXhsTransRecordVo::getOperatorTime)).collect(Collectors.toList());
            if (importXhsTransRecordVoList.size() > 2000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
            }
            //队列排队处理导入
            Map<String,Object> importMap = new HashMap<>();
            importMap.put("userId", userId);
            importMap.put("corporateId", corporateId);
            importMap.put("fileName", fileName);
            importMap.put("importXhsTransRecordVoList", JsonUtils.toJson(importXhsTransRecordVoList));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_XHS_TRANS_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_XHS_TRANS_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
        } catch (IOException e) {
            log.error("导入文件异常:", e);
        }
    }

    @Override
    public void doImportExcel(List<ImportXhsTransRecordVo> importXhsTransRecordVoList, String userId, Long corporateId, String fileName) {
        try{
            //去空格
            importXhsTransRecordVoList.forEach(x -> TrimFieldsUtil.trimStringFields(x));

            //广告账户信息
            List<String> subAdvertiserIds = importXhsTransRecordVoList.stream().map(ImportXhsTransRecordVo::getSubAdvertiserId).distinct().collect(Collectors.toList());
            Map<String, XhsAdvertiserAcctInfo> acctInfoMap = xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().in(XhsAdvertiserAcctInfo::getSubAdvertiserId, subAdvertiserIds)).stream().collect(Collectors.toMap(XhsAdvertiserAcctInfo::getSubAdvertiserId, Function.identity()));
            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getCustName, Function.identity(), (x1, x2) -> x1));
            //资金账户信
            List<String> customerReserveIds = importXhsTransRecordVoList.stream().map(ImportXhsTransRecordVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = customerReserveAcctMapper.selectBatchIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));
            //代理商
            Map<Long, Integer> agentMap = agentInfoMapper.selectList(null).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentType));

            //失败记录
            List<ExportXhsTransFailRecordVo> failRecordVoList = new ArrayList<>();

            QueryXhsTransferInfoReqVo queryXhsTransferInfoReqVo = null;

            Date date = new Date();
            for (ImportXhsTransRecordVo transRecordVo : importXhsTransRecordVoList) {
                if (org.apache.commons.lang3.StringUtils.isAnyBlank(transRecordVo.getLaunchDay(), transRecordVo.getOperationType(), transRecordVo.getBusinessType(), transRecordVo.getFundType(), transRecordVo.getSubAdvertiserId(),
                        transRecordVo.getUserName(), transRecordVo.getAmount(), transRecordVo.getOperatorTime(), transRecordVo.getCustName(), transRecordVo.getCustomerReserveId(), transRecordVo.getChangeFundAccount())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                if (!acctInfoMap.containsKey(transRecordVo.getSubAdvertiserId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "广告账户不存在"));
                    continue;
                }
                XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = acctInfoMap.get(transRecordVo.getSubAdvertiserId());
                if (!agentMap.containsKey(xhsAdvertiserAcctInfo.getAgentId()) || !ObjectUtil.equal(agentMap.get(xhsAdvertiserAcctInfo.getAgentId()), 1)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "子账户代理商必须是一级代理商"));
                }
                if (!isValidDate(transRecordVo.getOperatorTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "操作时间格式异常"));
                    continue;
                }
                if (DateUtil.parseDateTime(transRecordVo.getOperatorTime()).after(date)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作时间不能大于当前时间");
                }
                if (!customerInfoMap.containsKey(transRecordVo.getCustName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "客户不存在"));
                    continue;
                }
                if (!customerReserveAcctMap.containsKey(transRecordVo.getCustomerReserveId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不存在"));
                    continue;
                }
                if (!Arrays.asList("是", "否").contains(transRecordVo.getChangeFundAccount())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "是否增减资金账户余额填写错误"));
                    continue;
                }

                String custId = customerInfoMap.get(transRecordVo.getCustName()).getId();
                String custIdByAcctInfo = acctInfoMap.get(transRecordVo.getSubAdvertiserId()).getCustId();
                String custIdByReserveAcct = customerReserveAcctMap.get(transRecordVo.getCustomerReserveId()).getCustId();
                if (!Objects.equals(custId, custIdByAcctInfo)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "子账户ID不属于当前客户"));
                    continue;
                }
                if (!Objects.equals(custId, custIdByReserveAcct)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不属于当前客户"));
                    continue;
                }


                try {
                    BigDecimal amount = new BigDecimal(transRecordVo.getAmount());
                    queryXhsTransferInfoReqVo = new QueryXhsTransferInfoReqVo();
                    queryXhsTransferInfoReqVo.setTransferType(amount.compareTo(BigDecimal.ZERO) > 0 ? TransferTypeEnum.REFUND.getType() : TransferTypeEnum.RECHARGE.getType());
                    queryXhsTransferInfoReqVo.setCustId(custId);
                    queryXhsTransferInfoReqVo.setSubAdvertiserId(transRecordVo.getSubAdvertiserId());
                    queryXhsTransferInfoReqVo.setAmount(amount.abs().toPlainString());
                    queryXhsTransferInfoReqVo.setTranTime(transRecordVo.getOperatorTime());
                    queryXhsTransferInfoReqVo.setCustomerReserveId(transRecordVo.getCustomerReserveId());
                    queryXhsTransferInfoReqVo.setChangeFundAccount(ObjectUtil.equals(transRecordVo.getChangeFundAccount(), "是") ? 1 : 0);

                    // 通过代理对象调用方法
                    XhsTransRecordService proxy = (XhsTransRecordService) AopContext.currentProxy();
                    proxy.saveTransRecord(queryXhsTransferInfoReqVo, true);
                } catch (Exception e) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {
                String savePath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/";
                File saveFile = new File(savePath + saveFileName);
                FileOutputStream outputStream = new FileOutputStream(saveFile);
                ExcelUtils.writeExcel(failRecordVoList, ExportXhsTransFailRecordVo.class, outputStream);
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
            content.append("文件总数量: ").append(importXhsTransRecordVoList.size()).append("\n");
            content.append("上传成功: ").append(importXhsTransRecordVoList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "交易记录导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("交易记录导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入小红书交易记录异常:", e);
        }
    }

    /**
     * 构建失败记录
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportXhsTransFailRecordVo buildFailRecord(ImportXhsTransRecordVo recordVo, String failReason) {
        ExportXhsTransFailRecordVo exportXhsTransFailRecordVo = BeanUtil.copyProperties(recordVo, ExportXhsTransFailRecordVo.class);
        exportXhsTransFailRecordVo.setFailReason(failReason);
        return exportXhsTransFailRecordVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSupplementOrder(String id) {
        XhsTransRecord transRecord = baseMapper.selectById(id);
        if (transRecord == null || transRecord.getOrderType() != 2) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "非补录订单不支持删除");
        }

        if (transRecord.getChangeReserve() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "旧的历史订单不支持删除");
        }

        XhsTransRecordService proxy = (XhsTransRecordService) AopContext.currentProxy();

        // 1、判断关联的充值单有没有被退款
        if (transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType() || transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) {
            //交易记录对应充值明细
            XhsTransRecordDetail xhsTransRecordDetail = xhsTransRecordDetailMapper.selectList(new LambdaQueryWrapper<XhsTransRecordDetail>().eq(XhsTransRecordDetail::getTranId, id)).stream().filter(x -> x.getTranType() == 1).findFirst().get();
            //充值明细对应的退款记录
            Long count = xhsTransRecordDetailMapper.selectCount(new LambdaQueryWrapper<XhsTransRecordDetail>().eq(XhsTransRecordDetail::getTranOutId, String.valueOf(xhsTransRecordDetail.getId())));
            if (count > 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该充值单已退款，无法删除");
            }
        }

        // 2、不改变时资金余额时，删除记录就行
        if (transRecord.getChangeReserve() == 0) {
            //删除交易记录、交易明细
            return proxy.deleteByRecordId(id);
        }

        // 3、判断资金账户是否被删
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>()
                .eq(CustomerReserveAcctTranDetail::getTranNo, String.valueOf(transRecord.getId())));
        if (customerReserveAcctTranDetail == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到相关资金变更记录，无法删除");
        }

        // 4、金额为0时不处理（转账时才有这种情况）
        if (customerReserveAcctTranDetail.getTranAmount().compareTo(BigDecimal.ZERO) == 0) {
            //删除交易记录、交易明细
            return proxy.deleteByRecordId(id);
        }

        // 5、判断资金账户是否被删
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(transRecord.getCustomerReserveId());
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单对应的资金账户不存在，无法删除");
        }

        //交易金额
        // “正数”时为退款单|转账退回  ——>  需要进行扣款操作
        // “负数”时为充值单|转账扣除  ——>  需要进行加款操作
        BigDecimal tranAmount = customerReserveAcctTranDetail.getTranAmount();

        // 6、进行实际加款或者扣款
        if (tranAmount.compareTo(BigDecimal.ZERO) > 0) {

            // 7、进行扣款操作时，需要判断资金账户余额够不够

            //资金账户可用金额
            GetReserveAmoutRespVo actualEffectiveAmount = reserveAcctCalculateService.getActualEffectiveAmount(customerReserveAcct.getId());
            //可用金额（垫款不可用时，可用总金额减去垫款额度）
            BigDecimal effectiveAmount = actualEffectiveAmount.getIsAvailableAdvances() ? actualEffectiveAmount.getAvailableAmout() : actualEffectiveAmount.getAvailableAmout().subtract(actualEffectiveAmount.getAvailableAdvances());
            if (effectiveAmount.compareTo(tranAmount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单对应的资金账户余额不足，无法删除");
            }

            //实际扣款
            reserveAcctCalculateService.reduceTotalAmount(customerReserveAcct.getId(), tranAmount, id, ReserveTranType.REMOVE_ORDER.getCode(), false);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(tranAmount.abs());
            customerBill.setTruthAmount(tranAmount);
            customerBill.setTranId(String.valueOf(id));
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //实际加款
            reserveAcctCalculateService.incrTotalAmount(customerReserveAcct.getId(), tranAmount.abs(), id, ReserveTranType.REMOVE_ORDER.getCode());

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(tranAmount.abs());
            customerBill.setTruthAmount(tranAmount.abs());
            customerBill.setTranId(String.valueOf(id));
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }

        //删除交易记录、交易明细
        return proxy.deleteByRecordId(id);
    }

    @Override
    public Boolean deleteByRecordId(String id) {
        //删除交易明细
        int b1 = xhsTransRecordDetailMapper.delete(new LambdaQueryWrapper<XhsTransRecordDetail>()
                .eq(XhsTransRecordDetail::getTranId, id));

        //删除交易记录
        int b2 = baseMapper.deleteById(id);
        return b1 > 0 && b2 > 0;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateSuccess(UpdateTransferStatusReqVo reqVo) {
        if (StringUtils.isBlank(reqVo.getId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "记录id为空");
        }
        if (StringUtils.isBlank(reqVo.getTransNo())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易编号为空");
        }
        if (StringUtils.isBlank(reqVo.getTranVoucher())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易凭证为空");
        }
        XhsTransRecord transRecord = this.baseMapper.selectById(reqVo.getId());
        if (transRecord == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "记录id错误");
        }
        //如果不是交易中状态，则不能修改
        if (transRecord.getTranStatus() != TransferStatusEnum.TRANSFER_ING.getStatus()) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单不是交易中的状态");
        }
        //充值
        if (transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType()) {
            //返点政策
            BigDecimal rebatePolicy = transRecord.getRebatePolicy();
            //返点类型
            String rebateTypeName = transRecord.getRebateTypeName();
            //交易金额
            BigDecimal amount = transRecord.getAmount();
            //返点金额
            BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
            //资金账户余额判断
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(transRecord.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
            }
            if (customerReserveAcct.getFrozenAmount().compareTo(rebateAmount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "冻结金额不足，无法修改");
            }
            //查询广告账户
            List<String> campaignAccountIds = new ArrayList<>();
            campaignAccountIds.add(transRecord.getTranInAdvId());
            Map<String, GetXhsAdvertiserInfoRespVo> advInfoMap = xhsAdvertiserAcctInfoService.queryBySubAdvertiserId(campaignAccountIds);
            if (CollectionUtils.isEmpty(advInfoMap) && !advInfoMap.containsKey(String.valueOf(transRecord.getTranInAdvId()))) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户不存在");
            }
            //查询返点
            GetXhsAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(transRecord.getTranInAdvId()));
            //获取广告账户返点
//            List<QueryXhsRebateInfoRespVo> rebateInfoMap = xhsRebateInfoService.queryBySubAdvertiserIds(transRecord.getCustId(),String.valueOf(advInfo.getId()));
//            if (CollectionUtils.isEmpty(rebateInfoMap)) {
//                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户未查询到返点");
//            }
//            QueryXhsRebateInfoRespVo rebateInfo = rebateInfoMap.get(0);

            //修改交易记录
            XhsTransRecord updateTransRecord = new XhsTransRecord();
            updateTransRecord.setId(reqVo.getId());
            updateTransRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
            updateTransRecord.setTransNo(reqVo.getTransNo());
            updateTransRecord.setTranVoucher(JSONUtil.toJsonStr(Arrays.asList(reqVo.getTranVoucher())));
            updateTransRecord.setRebateAmount(rebateAmount.negate());
            this.baseMapper.updateById(updateTransRecord);
            //新增交易详情
            XhsTransRecordDetail transRecordDetail = new XhsTransRecordDetail();
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setTransNo(reqVo.getTransNo());
            transRecordDetail.setAdvertiserId(transRecord.getTranInAdvId());
            transRecordDetail.setAdvertiserName(transRecord.getTranInAdvName());
            transRecordDetail.setAcctTypeId(transRecord.getAcctTypeId());
            transRecordDetail.setAcctTypeName(transRecord.getAcctTypeName());
            transRecordDetail.setCustomerReserveId(transRecord.getCustomerReserveId());
            transRecordDetail.setCustomerReserveName(customerReserveAcct.getName());
            transRecordDetail.setAgentId(transRecord.getAgentId());
            transRecordDetail.setAgentName(advInfo.getAgentName());
            transRecordDetail.setAmount(amount);
            transRecordDetail.setRebateAmount(rebateAmount);
            transRecordDetail.setRebatePolicy(rebatePolicy);
            transRecordDetail.setRebateTypeName(rebateTypeName);
            transRecordDetail.setTranType(transRecord.getTranType());
            transRecordDetail.setTranTime(new Date());
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setPlatformName("巨量引擎");
            xhsTransRecordDetailMapper.insert(transRecordDetail);
            //执行资金账户扣款逻辑
            reserveAcctCalculateService.reduceTotalAmount(transRecord.getCustomerReserveId(), rebateAmount.abs(), reqVo.getId(), ReserveTranType.ADV_RECHARGE.getCode(), true);

            //添加对账单
            CustomerBill bill = new CustomerBill();
            bill.setTranContent(BillType.ADV_RECHARGE.getDesc());
            bill.setTranCode(BillType.ADV_RECHARGE.getCode());
            bill.setTranOutId(String.valueOf(transRecord.getTranOutAdvId()));
            bill.setTranOutName(transRecord.getTranOutAdvName());
            bill.setReserveFundId(transRecord.getCustomerReserveId());
            bill.setTranAmount(transRecord.getAmount());
            bill.setTranInId(String.valueOf(transRecord.getTranInAdvId()));
            bill.setTranInName(transRecord.getTranInAdvName());
            bill.setTruthAmount(rebateAmount.negate());
            bill.setTranId(transRecord.getId());
            bill.setTranNo(reqVo.getTransNo());
            bill.setTranTime(new Date());
            bill.setCustId(transRecord.getCustId());
            bill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBillMapper.insert(bill);
        } else if (transRecord.getTranType() == TransferTypeEnum.REFUND.getType()) {
            //查询广告账户
            List<String> subAdvertiserIds = new ArrayList<>();
            subAdvertiserIds.add(transRecord.getTranOutAdvId());
            Map<String, GetXhsAdvertiserInfoRespVo> advInfoMap = xhsAdvertiserAcctInfoService.queryBySubAdvertiserId(subAdvertiserIds);
            if (CollectionUtils.isEmpty(advInfoMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户不存在");
            }
            GetXhsAdvertiserInfoRespVo advInfo = advInfoMap.get(transRecord.getTranOutAdvId());
            Map<String, List<GetAdvRechargeRespVo>> advRechargeMap = queryAdvRechagreList(subAdvertiserIds);
            if (CollectionUtils.isEmpty(advRechargeMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户退款未查询到充值记录的返点");
            }
            List<GetAdvRechargeRespVo> advRechargeList = advRechargeMap.get(transRecord.getTranOutAdvId());
            BigDecimal transferOutAmount = transRecord.getAmount();
            List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
            for (GetAdvRechargeRespVo respVo : advRechargeList) {
                Map<String, Object> transferOutDetailMap = new HashMap<>();
                if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                    continue;
                } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                    //可转金额 = 返点前金额 - 已退总金额
                    BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                    if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                        continue;
                    }
                    // 如果转出金额大于可转金额
                    if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                        transferOutDetailMap.put("amount", canRefundAmount);
                        transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                        transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                        transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                        transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                        transferOutDetailMap.put("custId", respVo.getCustId());
                        transferOutDetailMap.put("id", respVo.getId());
                        transferOutDetailMap.put("transNo", respVo.getTransNo());
                        transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                        transferOutRefundDetailList.add(transferOutDetailMap);
                        continue;
                    } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                        // 如果转出金额小于等于可转金额
                        transferOutDetailMap.put("amount", transferOutAmount);
                        transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                        transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                        transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                        transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                        transferOutDetailMap.put("custId", respVo.getCustId());
                        transferOutDetailMap.put("id", respVo.getId());
                        transferOutDetailMap.put("transNo", respVo.getTransNo());
                        transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                        transferOutRefundDetailList.add(transferOutDetailMap);
                        break;
                    }
                } else {
                    log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                    continue;
                }
            }
            List<XhsTransRecordDetail> transRecordDetailList = new ArrayList<>();
            BigDecimal transferOutReturnAmount = new BigDecimal(0);
            for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                String tranOutId = (String) transferOutRefundDetailMap.get("id");
                String transNo = (String) transferOutRefundDetailMap.get("transNo");
                String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                String custId = (String) transferOutRefundDetailMap.get("custId");
                BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                XhsTransRecordDetail transferOutDetail = new XhsTransRecordDetail();
                transferOutDetail.setTranOutId(tranOutId);
                transferOutDetail.setRebatePolicy(rebatePolicy);
                transferOutDetail.setRebateTypeName(rebateTypeName);
                transferOutDetail.setAmount(amount);
                transferOutDetail.setRebateAmount(pointAmount);
                transferOutDetail.setCustomerReserveId(customerReserveId);
                transferOutDetail.setCustomerReserveName(customerReserveName);
                transferOutDetail.setCustId(custId);
                transferOutDetail.setAdvertiserId(transRecord.getTranOutAdvId());
                transferOutDetail.setAdvertiserName(advInfo.getSubAdvertiserName());
                transferOutDetail.setAcctTypeId(advInfo.getXhsAcctTypeInfoReqVoList().get(0).getId());
                transferOutDetail.setAcctTypeName(advInfo.getXhsAcctTypeInfoReqVoList().get(0).getAcctTypeName());
                transferOutDetail.setAgentName(advInfo.getAgentName());
                transferOutDetail.setAgentId(advInfo.getAgentId());
                transferOutDetail.setPlatformName(advInfo.getAppTypeName());
                transferOutDetail.setTranId(transRecord.getId());
                transferOutDetail.setTranType(TransferTypeEnum.REFUND.getType());
                transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                transRecordDetailList.add(transferOutDetail);
            }
            XhsTransRecord updateTransRecord = new XhsTransRecord();
            updateTransRecord.setId(reqVo.getId());
            updateTransRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
            updateTransRecord.setTransNo(reqVo.getTransNo());
            updateTransRecord.setTranVoucher(JSONUtil.toJsonStr(Arrays.asList(reqVo.getTranVoucher())));
            updateTransRecord.setRebateAmount(transferOutReturnAmount);
            this.baseMapper.updateById(updateTransRecord);
            if (!CollectionUtils.isEmpty(transRecordDetailList)) {
                xhsTransRecordDetailMapper.insert(transRecordDetailList);
            }
            //执行资金账户加款逻辑
            reserveAcctCalculateService.incrTotalAmount(transRecord.getCustomerReserveId(), transferOutReturnAmount.abs(), reqVo.getId(), ReserveTranType.REFUND_RESERVE.getCode());
            //添加对账单
            CustomerBill bill = new CustomerBill();
            bill.setTranContent(BillType.REFUND_RESERVE.getDesc());
            bill.setTranCode(BillType.REFUND_RESERVE.getCode());
            bill.setTranOutId(String.valueOf(transRecord.getTranOutAdvId()));
            bill.setTranOutName(transRecord.getTranOutAdvName());
            bill.setReserveFundId(transRecord.getCustomerReserveId());
            bill.setTranAmount(transRecord.getAmount());
            bill.setTranInId(String.valueOf(transRecord.getTranInAdvId()));
            bill.setTranInName(transRecord.getTranInAdvName());
            bill.setTruthAmount(transRecord.getAmount());
            bill.setTranId(transRecord.getId());
            bill.setTranNo(reqVo.getTransNo());
            bill.setTranTime(new Date());
            bill.setCustId(transRecord.getCustId());
            bill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBillMapper.insert(bill);
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateFail(String id, String reason, Long corporateId) {
        try {
            XhsTransRecord transRecord = this.baseMapper.selectById(id);
            XhsTransRecord updateRecord = new XhsTransRecord();
            updateRecord.setId(id);
            updateRecord.setTranStatus(TransferStatusEnum.FAIL.getStatus());
            updateRecord.setReason(reason);
            updateRecord.setTranTime(new Date());
            this.baseMapper.updateById(updateRecord);
            if ((transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType() || transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) && !StringUtils.isBlank(transRecord.getCustomerReserveId())) {
                //更新冻结金额 = 冻结金额 - 充值金额
                reserveAcctCalculateService.toFrozen(transRecord.getCustomerReserveId(), transRecord.getRebateAmount().negate(), null, null, false);
//                    customerReserveAcctMapper.updateReduceFrozenAmount(reqVo.getCustomerReserveId(), reqVo.getRebateAmount());
            }
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("交易失败，更新交易及备款失败，{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public void addXhsTransRecordWalletDetail(AddXhsTransRecordWalletDetailReqVo param) {
        XhsTransRecordWalletDetail xhsTransRecordWalletDetail = BeanUtil.copyProperties(param, XhsTransRecordWalletDetail.class);
        xhsTransRecordWalletDetail.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
        xhsTransRecordWalletDetailMapper.insert(xhsTransRecordWalletDetail);
    }

    @Override
    public Integer updateXhsTransRecordWalletStatus(Long id, Boolean isSuccess) {
        XhsTransRecordWalletDetail xhsTransRecordWalletDetail = xhsTransRecordWalletDetailMapper.selectById(id);
        if (xhsTransRecordWalletDetail == null) {
            return null;
        }

        xhsTransRecordWalletDetail.setTranStatus(isSuccess ? TransferStatusEnum.SUCCESS.getStatus() : TransferStatusEnum.FAIL.getStatus());
        xhsTransRecordWalletDetailMapper.updateById(xhsTransRecordWalletDetail);

        //更新状态，成功|失败
        Integer tranStatus = isSuccess ? TransferStatusEnum.SUCCESS.getStatus() : TransferStatusEnum.FAIL.getStatus();

        Long count = xhsTransRecordWalletDetailMapper.selectCount(new LambdaQueryWrapper<XhsTransRecordWalletDetail>().eq(XhsTransRecordWalletDetail::getRecordId, xhsTransRecordWalletDetail.getRecordId()).eq(XhsTransRecordWalletDetail::getTranStatus, tranStatus));

        if (count == 1) {
            //部分成功
            XhsTransRecord xhsTransRecord = new XhsTransRecord();
            xhsTransRecord.setId(xhsTransRecordWalletDetail.getRecordId());
            xhsTransRecord.setTranStatus(TransferStatusEnum.TRANSFER_PART.getStatus());
            baseMapper.updateById(xhsTransRecord);
            return null;
        }
        if (count == 2) {
            //2条成功|失败时，返回全部成功标识：1，全部失败标识：2，此时不更新状态，后面写入明细再更新状态
            return isSuccess ? 1 : 2;
        }
        return null;
    }
}

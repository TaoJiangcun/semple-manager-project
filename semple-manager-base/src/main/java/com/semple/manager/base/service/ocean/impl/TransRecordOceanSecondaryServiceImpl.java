package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.CustFollowUpOperationTypeEnum;
import com.semple.manager.base.enums.OceanTransferStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.TransactionDetailsPointReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.aop.framework.AopContext;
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
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/10/29 11:27
 * @description: 巨量二代订单
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TransRecordOceanSecondaryServiceImpl extends ServiceImpl<TransRecordOceanSecondaryMapper, TransRecordOceanSecondary> implements TransRecordOceanSecondaryService {

    private final TransRecordOceanDetailSecondaryMapper transRecordOceanDetailSecondaryMapper;
    private final CustomerReserveAcctMapper customerReserveAcctMapper;
    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    private final CustomerReserveAcctService customerReserveAcctService;
    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;
    private final CustomerInfoMapper customerInfoMapper;
    private final BaseConfig baseConfig;
    private final RedisUtils redisUtils;
    private final SysUserMapper sysUserMapper;
    private final FeiShuImFeignService feiShuImFeignService;
    private final SysDeptMapper sysDeptMapper;
    private final ReserveAcctCalculateService reserveAcctCalculateService;
    private final AdvertiserAcctInfoService advertiserAcctInfoService;
    private final AgentInfoMapper agentInfoMapper;
    private final RabbitTemplate rabbitTemplate;
    private final CustomerBillMapper customerBillMapper;
    private final AgentInfoService agentInfoService;
    private final CustFollowUpRecordService custFollowUpRecordService;


    /**
     * 二代订单对应资金变更记录的交易编号前缀
     */
    private static final String PREFIX = "se";


    @Override
    public EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsTransferInfoReqVo reqVo, boolean isImport,Long corporateId) {
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(reqVo.getTransferType());
        if (typeEnum != TransferTypeEnum.RECHARGE && typeEnum != TransferTypeEnum.REFUND) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易类型只支持充值、退款");
        }
        //判断正数
        if (!isImport && new BigDecimal(reqVo.getAmount()).compareTo(BigDecimal.ZERO) < 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "金额只能为正数");
        }
        //判断时间
        if (!isValidDate(reqVo.getTranTime())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作时间格式异常");
        }
        return this.buildEnterOrderByRecord(reqVo,corporateId);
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
    public EnterOrderTransferRecordRespVo buildEnterOrderByRecord(QueryXhsTransferInfoReqVo reqVo,Long corporateId) {

        //广告账户
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(Long.parseLong(reqVo.getSubAdvertiserId()), corporateId);
        if (advertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "广告账户信息未找到");
        }
        //校验二代代理商
        AgentInfo agentInfo = agentInfoMapper.selectById(advertiserAcctInfo.getAgentId());
        if (agentInfo == null || agentInfo.getAgentType() != 2) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商须为二代代理商");
        }
        //资金账户
        CustomerReserveAcct customerReserveAcct = null;
        String customerReserveId = null;
        if (reqVo.getTransferType() == 1) {
            customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户信息未找到");
            }
            customerReserveId = customerReserveAcct.getId();
        }

        //所属客户
        CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户信息未找到");
        }
        //校验信息匹配
        if (!Objects.equals(customerInfo.getId(), advertiserAcctInfo.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "子账户ID不属于当前客户");
        }
        if (customerReserveAcct != null && !Objects.equals(customerInfo.getId(), customerReserveAcct.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不属于当前客户");
        }
        //判断交易记录重复（充值|退款 + 客户 + 账户id + 交易金额 + 交易时间判重）
        LambdaQueryWrapper<TransRecordOceanSecondary> queryWrapper = new LambdaQueryWrapper<TransRecordOceanSecondary>()
                .eq(TransRecordOceanSecondary::getCustId, reqVo.getCustId())
                .eq(TransRecordOceanSecondary::getAmount, new BigDecimal(reqVo.getAmount()))
                .eq(TransRecordOceanSecondary::getTranTime, reqVo.getTranTime())
                .eq(TransRecordOceanSecondary::getAdvertiserId, reqVo.getSubAdvertiserId());
        Long count = baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易记录重复");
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

        transferRecord.setAccountId(String.valueOf(advertiserAcctInfo.getAdvertiserId()));
        transferRecord.setAccountName(advertiserAcctInfo.getAdvertiserName());

        transferRecord.setAmount(new BigDecimal(reqVo.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        transferRecord.setCustName(customerInfo.getCustName());
        transferRecord.setCustId(customerInfo.getId());
        transferRecord.setResponName(sysUser != null ? sysUser.getUserName() : null);
        if (sysUser != null && StringUtils.isNotBlank(sysUser.getDeptId())) {
            SysDept sysDept = sysDeptMapper.selectById(sysUser.getDeptId());
            transferRecord.setResponDept(sysDept != null ? sysDept.getDeptName() : null);
        }
        transferRecord.setTransferStatus(OceanTransferStatusEnum.TRANSFER_SUCCESS.getName());
        transferRecord.setAgentId(advertiserAcctInfo.getAgentId());
        transferRecord.setPayVoucher(reqVo.getPayVoucher());
        transferRecord.setUserId(reqVo.getUserId());
        transferRecord.setRemark(reqVo.getRemark());
        //查询明细项
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, String.valueOf(advertiserAcctInfo.getAdvertiserId()),corporateId, transferRecord, customerReserveId);
        transferRecord.setChildren(transactionDetailList);
        return transferRecord;
    }


    /**
     * 构建交易明细
     * @param typeEnum 交易类型 {@link TransferTypeEnum}
     * @param advertiserId 广告账户id（充值时-只有唯一的广告账户id，转账时-传接收方广告账户id，总得来说 充值和转账都是接收方转账id 退款用不到）
     * @param transferRecord 转账记录
     * @param fundAccountId 资金账户id
     * @return
     */
    public List<EnterOrderTransactionDetailsRespVo> buildDetails(TransferTypeEnum typeEnum, String advertiserId,Long corporateId,EnterOrderTransferRecordRespVo transferRecord, String fundAccountId) {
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
            detailsRespVo.setAccountId(transferRecord.getAccountId());
            detailsRespVo.setAccountName(transferRecord.getAccountName());
            detailsRespVo.setTransactionAmount(transferRecord.getAmount());

            //查询广告账户信息
            QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(Long.valueOf(advertiserId),corporateId);

            //查询客户的资金账户（对公、对私）
            CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
            }

            detailsRespVo.setCustomerReserveId(customerReserveAcct.getId());
            detailsRespVo.setCustomerReserveName(customerReserveAcct.getName());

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
        List<GetAdvRechargeRespVo> respVoList = baseMapper.queryByAdvId(transferRecord.getAccountId(), transferRecord.getAgentId());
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

            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(respVoList.get(0).getCustomerReserveId());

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
                detailsRespVo.setAccountId(transferRecord.getAccountId());
                detailsRespVo.setAccountName(transferRecord.getAccountName());
                //交易金额
                detailsRespVo.setTransactionAmount(respVo.getAmount().subtract(respVo.getRefundAmount()).toPlainString());

                pointInfoList = new ArrayList<>();
                pointInfoList.add(this.buildPointInfo(respVo.getRebatePolicy().toPlainString(), respVo.getRebateTypeName(), respVo.getCustomerReserveName(), respVo.getCustomerReserveId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
                //返点信息
                detailsRespVo.setPointInfoList(pointInfoList);

                detailsRespVo.setCustomerReserveId(customerReserveAcct.getId());
                detailsRespVo.setCustomerReserveName(customerReserveAcct.getName());

                detailsRespVo.setAgentName(respVo.getAgentName());
                detailsRespVo.setAcctTypeName(respVo.getAcctTypeName());
                detailsRespVo.setAcctTypeId(respVo.getAcctTypeId());
                detailsRespVo.setIndustryTypeName(respVo.getIndustryClassName());
                detailsRespVo.setIndustryTypeId(respVo.getIndustryClassId());
                detailsRespVo.setSystemTagName(respVo.getSystemTagName());
                detailsRespVo.setSystemTagId(respVo.getSystemTagId());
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
    public List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionDetailsReqVo transactionDetailsReqVo,Long corporateId) {

        CustomerReserveAcct reserveAcct = customerReserveAcctMapper.selectById(transactionDetailsReqVo.getFundAccountId());
        if (reserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
        }

        //查询广告账户详情
        QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(Long.valueOf(transactionDetailsReqVo.getAdvertiserId()),corporateId);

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

            detailsRespVo.setCustomerReserveId(reserveAcct.getId());
            detailsRespVo.setCustomerReserveName(reserveAcct.getName());

            detailsList.add(detailsRespVo);
        }

        detailsList.forEach(x -> x.setId(IdUtil.getSnowflake().nextId()));

        return detailsList;
    }


    /**
     * 根据广告账户id，查询广告账户详情
     * @param advertiserId 广告账户id
     */
    private QueryAdvAcctRespVo queryByAdvertiserId(Long advertiserId,Long corporateId) {
        QueryAdvAcctRespVo advAcctRespVo = advertiserAcctInfoService.queryById(advertiserId,corporateId);
        if (advAcctRespVo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到广告账户相关信息");
        }
        if (advAcctRespVo.getPublicPolicy() == null || advAcctRespVo.getPrivatePolicy() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未查询到该广告账户返点，请检查账户是否已配置返点政策");
        }
        return advAcctRespVo;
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
        detailsRespVo.setIndustryTypeName(queryAdvAcctRespVo.getIndustryTypeName());
        detailsRespVo.setIndustryTypeId(queryAdvAcctRespVo.getIndustryTypeId());
        detailsRespVo.setSystemTagName(queryAdvAcctRespVo.getSystemTagName());
        detailsRespVo.setSystemTagId(queryAdvAcctRespVo.getSystemTagId());
    }


    @Override
    public Boolean saveTransRecord(QueryXhsTransferInfoReqVo param, boolean isImport, Long corporateId) {

        //校验是否重复导入 根据操作时间、所属客户、子账号ID做唯一性校验
        LambdaQueryWrapper<TransRecordOceanSecondary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TransRecordOceanSecondary::getCustId, param.getCustId());
        queryWrapper.eq(TransRecordOceanSecondary::getTranTime, param.getTranTime());
        queryWrapper.eq(TransRecordOceanSecondary::getAdvertiserId, param.getSubAdvertiserId());
        Long count = baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "重复提交");
        }

        EnterOrderTransferRecordRespVo transferRecordRespVo = this.queryTransferInfo(param, isImport, corporateId);

        paramFitter(param, param.getTransferType());

        TransRecordOceanSecondaryService proxy = (TransRecordOceanSecondaryService) AopContext.currentProxy();
        proxy.executeSaveRecord(transferRecordRespVo, param, corporateId);

        //校验客户绑定商机是否首次消耗，同步状态
        if (param.getTransferType() == TransferTypeEnum.RECHARGE.getType()) {
            CompletableFuture.runAsync(() -> custFollowUpRecordService.syncFirstState(param.getCustId(), CustFollowUpOperationTypeEnum.PAY.getType(), DateUtil.parseDateTime(param.getTranTime())));
        }

        return true;
    }

    /**
     * 参数适配
     * @param param
     * @param type 交易类型 {@link TransferTypeEnum}
     */
    public void paramFitter(QueryXhsTransferInfoReqVo param, Integer type) {
        param.setRebatePoint(null);
        if (CollectionUtil.isNotEmpty(param.getPointReqVoList())) {
            List<TransactionDetailsPointReqVo> pointReqVoList = param.getPointReqVoList();
            if (type == TransferTypeEnum.RECHARGE.getType()) {
                //填充返点
                param.setRebatePoint(pointReqVoList.get(0).getRebatePoint());
            } else {

                //前端校验 这里必须是退款的记录

                //广告账户ID去重数量
                List<Long> advertiserIds = pointReqVoList.stream().map(TransactionDetailsPointReqVo::getAdvertiserId).distinct().collect(Collectors.toList());
                //资金账户ID去重数量
                List<String> fundAccountIds = pointReqVoList.stream().map(TransactionDetailsPointReqVo::getFundAccountId).distinct().collect(Collectors.toList());
                if (advertiserIds.size() != 1 || fundAccountIds.size() != 1) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据异常，补入退款记录广告账户ID或资金账户ID不唯一");
                }

                param.setPointReqVoList(pointReqVoList);
            }
        }
    }


    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryXhsTransferInfoReqVo param,Long corporateId) {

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
            //导入场景没有自定义返点
            if (StringUtils.isNotBlank(param.getRebatePoint())) {
                //前端传入的动态返点政策
                pointReqVo.setRebatePoint(param.getRebatePoint());
                //根据传入返点，重新计算实付金额
                pointReqVo.setPaymentAmount(ReturnPointUtil.getPostReturnAmount(pointReqVo.getRebateTypeName(), new BigDecimal(pointReqVo.getRebatePoint()), amount).toPlainString());
            }

            //充值 资金账户用户自己选的时候 这里把选定的值放进去，后面会用
            detailsRespVo.getPointInfoList().clear();
            detailsRespVo.getPointInfoList().add(pointReqVo);

        } else if (type == TransferTypeEnum.REFUND.getType()) {
            //===============退款场景===============

            //是否正常订单（可以查询到交易明细就是正常单）
            if (CollectionUtil.isEmpty(transactionDetailList) && CollectionUtil.isEmpty(param.getPointReqVoList())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未查询到历史充值单");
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
                transactionDetailList.addAll(this.findFillInfo(transactionDetailsReqVo,corporateId));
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
        TransRecordOceanSecondaryService proxy = (TransRecordOceanSecondaryService) AopContext.currentProxy();
        String recordId = proxy.saveRecords(type, transferRecord, getRemainAmount(fundAccountId), param.getChangeFundAccount());

        //开启改变资金账户余额
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, PREFIX + recordId);
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            //4.更新资金变更记录id
            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, PREFIX + recordId);
            customerBillUpdateWrapper.set(CustomerBill::getTranNo, PREFIX + recordId);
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
            customerBill.setTranContent(BillType.SUPPLEMENT_SECOND_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_SECOND_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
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
            customerBill.setTranContent(BillType.SUPPLEMENT_SECOND_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_SECOND_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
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
    public String saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount) {
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

//        //当前代理商账号信息
//        List<TxAcctTypeInfo> txAcctTypeInfoList = txAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<TxAcctTypeInfo>()
//                .eq(TxAcctTypeInfo::getAgentId, transferRecord.getAgentId()));

        //转账记录
        TransRecordOceanSecondary transRecord = new TransRecordOceanSecondary();
        transRecord.setCustId(transferRecord.getCustId());
        transRecord.setAgentId(transferRecord.getAgentId());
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

        transRecord.setAdvertiserId(transferRecord.getAccountId());
        transRecord.setAdvertiserName(transferRecord.getAccountName());
        transRecord.setTranType(type);
        transRecord.setTranTime(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT));
        transRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        transRecord.setOrderType(2);
        transRecord.setChangeReserve(changeFundAccount);
        transRecord.setCreateBy(transferRecord.getUserId());
        transRecord.setRemark(transferRecord.getRemark());
//        //补单时，自动填充转入/转出代理商信息
//        if (CollectionUtil.isNotEmpty(txAcctTypeInfoList)) {
//            TxAcctTypeInfo txAcctTypeInfo = txAcctTypeInfoList.get(0);
//            if (type == TransferTypeEnum.RECHARGE.getType()) {
//                transRecord.setTranOutAdvId(txAcctTypeInfo.getAcctId());
//                transRecord.setTranOutAdvName(txAcctTypeInfo.getAcctTypeName());
//            } else if (type == TransferTypeEnum.REFUND.getType()) {
//                transRecord.setTranInAdvId(txAcctTypeInfo.getAcctId());
//                transRecord.setTranInAdvName(txAcctTypeInfo.getAcctTypeName());
//            }
//        }

        baseMapper.insert(transRecord);

        List<TransRecordOceanDetailSecondary> transRecordDetailList = new ArrayList<>();
        TransRecordOceanDetailSecondary transRecordDetail = null;
        for (EnterOrderTransactionDetailsRespVo respVo : transactionDetailList) {
            //返点、实付金额相关
            TransactionDetailsPointReqVo point = respVo.getPointInfoList().get(0);

            transRecordDetail = new TransRecordOceanDetailSecondary();
            transRecordDetail.setId(null);
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setAdvertiserId(respVo.getAccountId());
            transRecordDetail.setAdvertiserName(respVo.getAccountName());
            transRecordDetail.setAcctTypeName(respVo.getAcctTypeName());
            transRecordDetail.setAcctTypeId(respVo.getAcctTypeId());
            transRecordDetail.setIndustryClassId(respVo.getIndustryTypeId());
            transRecordDetail.setIndustryClassName(respVo.getIndustryTypeName());
            transRecordDetail.setCustomerReserveName(point.getFundAccount());
            transRecordDetail.setCustomerReserveId(point.getFundAccountId());
            transRecordDetail.setAgentName(respVo.getAgentName());
            transRecordDetail.setAgentId(transRecord.getAgentId());
            transRecordDetail.setSystemTagId(respVo.getSystemTagId());
            transRecordDetail.setSystemTagName(respVo.getSystemTagName());
            //营销平台
            transRecordDetail.setAmount(new BigDecimal(respVo.getTransactionAmount()));
            transRecordDetail.setRebateAmount(new BigDecimal(point.getPaymentAmount()));
            transRecordDetail.setRebatePolicy(new BigDecimal(point.getRebatePoint()));
            transRecordDetail.setRebateTypeName(point.getRebateTypeName());
            //关联充值id
            transRecordDetail.setTranOutId(respVo.getTranOutId());
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setTranType(ObjectUtil.equal(respVo.getType(), TransferTypeEnum.RECHARGE.getName()) ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
            transRecordDetail.setTranTime(transRecord.getTranTime());
            transRecordDetail.setCreateBy(transferRecord.getUserId());
            transRecordDetailList.add(transRecordDetail);
        }
        transRecordOceanDetailSecondaryMapper.insert(transRecordDetailList);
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
    public Page<EnterXhsOrderTransferRecordRespVo> supplementPage(SupplementOceanPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);
        param.setCorporateId(param.getCorporateId());
        Page<EnterXhsOrderTransferRecordRespVo> page = baseMapper.supplementPage(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        List<Long> recordIds = page.getRecords().stream().map(EnterXhsOrderTransferRecordRespVo::getId).collect(Collectors.toList());
        Map<String, List<TransRecordOceanDetailSecondary>> tranDetailMap = transRecordOceanDetailSecondaryMapper.selectList(new LambdaQueryWrapper<TransRecordOceanDetailSecondary>()
                .in(TransRecordOceanDetailSecondary::getTranId, recordIds)).stream().collect(Collectors.groupingBy(TransRecordOceanDetailSecondary::getTranId));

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
                xx.setAccountId(x.getAdvertiserId());
                xx.setAccountName(x.getAdvertiserName());
                xx.setCustName(x.getCustName());
                xx.setResponName(x.getResponName());
                xx.setResponseDept(x.getResponseDept());
            });
        });
        return page;
    }


    /**
     * 构建详情
     * @param recordDetailList
     * @return
     */
    public List<EnterXhsOrderTransactionDetailsRespVo> buildDetailsRespVo(List<TransRecordOceanDetailSecondary> recordDetailList) {
        List<EnterXhsOrderTransactionDetailsRespVo> children = new ArrayList<>();
        EnterXhsOrderTransactionDetailsRespVo detailsRespVo = null;

        List<String> transOutIds = recordDetailList.stream().map(TransRecordOceanDetailSecondary::getTranOutId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        //详情id - 交易单号
        Map<String, String> transDetailNoMap = CollectionUtil.isNotEmpty(transOutIds) ? transRecordOceanDetailSecondaryMapper.selectBatchIds(transOutIds).stream().collect(Collectors.toMap(x->String.valueOf(x.getId()), TransRecordOceanDetailSecondary::getTranId)) : Collections.EMPTY_MAP;

        for (TransRecordOceanDetailSecondary detail : recordDetailList) {
            detailsRespVo = new EnterXhsOrderTransactionDetailsRespVo();
            detailsRespVo.setId(detail.getId());
            detailsRespVo.setType(detail.getTranType());
            detailsRespVo.setTransactionAmount(detail.getAmount().toPlainString());
            detailsRespVo.setRebateTypeName(detail.getRebateTypeName());
            detailsRespVo.setRebatePoint(detail.getRebatePolicy().toPlainString());
            detailsRespVo.setPaymentAmount(detail.getRebateAmount().toPlainString());
            detailsRespVo.setFundAccountName(detail.getCustomerReserveName());
            detailsRespVo.setAgentName(detail.getAgentName());
            detailsRespVo.setAcctTypeId(detail.getAcctTypeId());
            detailsRespVo.setAcctTypeName(detail.getAcctTypeName());
            detailsRespVo.setIndustryTypeName(detail.getIndustryClassName());
            detailsRespVo.setIndustryTypeId(detail.getIndustryClassId());
            detailsRespVo.setSystemTagId(detail.getSystemTagId());
            detailsRespVo.setSystemTagName(detail.getSystemTagName());
            detailsRespVo.setRelationRechargeNo(StringUtils.isNotBlank(detail.getTranOutId()) ? transDetailNoMap.get(detail.getTranOutId()) : null);
            children.add(detailsRespVo);
        }
        return children;
    }


    @Override
    public void importExcel(String userId, Long corporateId, String fileName) {
        try {
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportOceanSecondaryReqVo> importXhsTransRecordVoList = ExcelUtils.readExcel(inputStream, ImportOceanSecondaryReqVo.class, 1);
            if (CollectionUtils.isEmpty(importXhsTransRecordVoList)) {
                return;
            }
            //操作时间正序
            importXhsTransRecordVoList = importXhsTransRecordVoList.stream().sorted(Comparator.comparing(ImportOceanSecondaryReqVo::getTranTime)).collect(Collectors.toList());
            if (importXhsTransRecordVoList.size() > 2000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
            }

            //去空格
            importXhsTransRecordVoList.forEach(x -> TrimFieldsUtil.trimStringFields(x));

            //队列排队处理导入
            Map<String, Object> importMap = new HashMap<>();
            importMap.put("userId", userId);
            importMap.put("corporateId", corporateId);
            importMap.put("fileName", fileName);
            importMap.put("platformId", GlobalConstant.PLATFORM_OCEAN_ID);
            importMap.put("importList", JsonUtils.toJson(importXhsTransRecordVoList));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
        } catch (IOException e) {
            log.error("导入文件异常！异常信息：{}", ExceptionUtils.getStackTrace(e));
        }

    }

    /**
     * 构建失败记录
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportOceanSecondaryFailRecordVo buildFailRecord(ImportOceanSecondaryReqVo recordVo, String failReason) {
        ExportOceanSecondaryFailRecordVo exportXhsTransFailRecordVo = BeanUtil.copyProperties(recordVo, ExportOceanSecondaryFailRecordVo.class);
        exportXhsTransFailRecordVo.setFailReason(failReason);
        return exportXhsTransFailRecordVo;
    }

    @Override
    public void doImportOceanExcel(List<ImportOceanSecondaryReqVo> importXhsTransRecordVoList, String userId, Long corporateId, String fileName, String platformId) {
        try {
            //广告账户信息

            List<Long> agentIdsByCorporate = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, null);
            List<String> subAdvertiserIds = importXhsTransRecordVoList.stream().map(ImportOceanSecondaryReqVo::getAdvertiserId).distinct().collect(Collectors.toList());
            List<AdvertiserAcctInfo> advertiserAcctInfoList = advertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<AdvertiserAcctInfo>().in(AdvertiserAcctInfo::getAdvertiserId, subAdvertiserIds).in(AdvertiserAcctInfo::getAgentId, agentIdsByCorporate));
            Map<String, AdvertiserAcctInfo> acctInfoMap = advertiserAcctInfoList.stream().collect(Collectors.toMap(x -> String.valueOf(x.getAdvertiserId()), Function.identity()));
            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getCustName, Function.identity(), (x1, x2) -> x1));
            //资金账户信
            List<String> customerReserveIds = importXhsTransRecordVoList.stream().map(ImportOceanSecondaryReqVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = customerReserveAcctMapper.selectBatchIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

            //代理商ID
            List<Long> agentIds = advertiserAcctInfoList.stream().map(AdvertiserAcctInfo::getAgentId).distinct().collect(Collectors.toList());
            //二代代理商
            List<Long> agentIdBySecond = agentInfoMapper.selectBatchIds(agentIds).stream().filter(x -> x.getAgentType() == 2).map(AgentInfo::getId).distinct().collect(Collectors.toList());

            //客户+账户id+交易时间
            Set<String> repeatSet = baseMapper.selectList(null).stream().map(x -> x.getCustId().concat(x.getAdvertiserId()).concat(String.valueOf(x.getTranTime().getTime()))).collect(Collectors.toSet());

            //失败记录
            List<ExportOceanSecondaryFailRecordVo> failRecordVoList = new ArrayList<>();

            QueryXhsTransferInfoReqVo queryXhsTransferInfoReqVo = null;

            for (ImportOceanSecondaryReqVo transRecordVo : importXhsTransRecordVoList) {
                if (StringUtils.isAnyBlank(transRecordVo.getPayType(), transRecordVo.getAgentName(), transRecordVo.getCustName(), transRecordVo.getAdvertiserId(), transRecordVo.getTranTime(),
                        transRecordVo.getAmount(), transRecordVo.getCustomerReserveId(), transRecordVo.getChangeFundAccount())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                if (!Arrays.asList("充值", "退款").contains(transRecordVo.getPayType())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易类型错误"));
                    continue;
                }
                if (!acctInfoMap.containsKey(transRecordVo.getAdvertiserId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "广告账户不存在"));
                    continue;
                }
                if (!agentIdBySecond.contains(acctInfoMap.get(transRecordVo.getAdvertiserId()).getAgentId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "代理商不属于二级代理商"));
                    continue;
                }
                if (!isValidDate(transRecordVo.getTranTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "操作时间格式异常"));
                    continue;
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
                String custIdByAcctInfo = acctInfoMap.get(transRecordVo.getAdvertiserId()).getCustId();
                String custIdByReserveAcct = customerReserveAcctMap.get(transRecordVo.getCustomerReserveId()).getCustId();
                if (!Objects.equals(custId, custIdByAcctInfo)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "账户ID不属于当前客户"));
                    continue;
                }
                if (!Objects.equals(custId, custIdByReserveAcct)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不属于当前客户"));
                    continue;
                }
                //校验重复
                String str = custId.concat(transRecordVo.getAdvertiserId()).concat(String.valueOf(DateUtil.parseDateTime(transRecordVo.getTranTime()).getTime()));
                if (!repeatSet.add(str)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易记录重复"));
                    continue;
                }

                try {
                    BigDecimal amount = new BigDecimal(transRecordVo.getAmount());
                    queryXhsTransferInfoReqVo = new QueryXhsTransferInfoReqVo();
                    queryXhsTransferInfoReqVo.setTransferType(ObjectUtil.equals(transRecordVo.getPayType(), "充值") ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
                    queryXhsTransferInfoReqVo.setCustId(custId);
                    queryXhsTransferInfoReqVo.setUserId(userId);
                    queryXhsTransferInfoReqVo.setSubAdvertiserId(transRecordVo.getAdvertiserId());
                    queryXhsTransferInfoReqVo.setAmount(amount.abs().toPlainString());
                    queryXhsTransferInfoReqVo.setTranTime(transRecordVo.getTranTime());
                    queryXhsTransferInfoReqVo.setCustomerReserveId(transRecordVo.getCustomerReserveId());
                    queryXhsTransferInfoReqVo.setChangeFundAccount(ObjectUtil.equals(transRecordVo.getChangeFundAccount(), "是") ? 1 : 0);

                    // 通过代理对象调用方法
                    TransRecordOceanSecondaryService proxy = (TransRecordOceanSecondaryService) AopContext.currentProxy();
                    proxy.saveTransRecord(queryXhsTransferInfoReqVo, true, corporateId);
                } catch (Exception e) {
                    log.error("执行处理数据异常！异常信息：{}", ExceptionUtils.getStackTrace(e));
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {
                String savePath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/";
                File saveFile = new File(savePath + saveFileName);
                FileOutputStream outputStream = new FileOutputStream(saveFile);
                ExcelUtils.writeExcel(failRecordVoList, ExportOceanSecondaryFailRecordVo.class, outputStream);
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
            log.info("巨量二代交易记录导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));

        } catch (IOException e) {
            log.error("导入文件异常！异常信息：{}", ExceptionUtils.getStackTrace(e));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSupplementOrder(String id) {
        TransRecordOceanSecondary transRecord = baseMapper.selectById(id);
        if (transRecord == null || transRecord.getOrderType() != 2) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "非补录订单不支持删除");
        }

        if (transRecord.getChangeReserve() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "旧的历史订单不支持删除");
        }

        TransRecordOceanSecondaryService proxy = (TransRecordOceanSecondaryService) AopContext.currentProxy();

        // 1、判断关联的充值单有没有被退款
        if (transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType() || transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) {
            //交易记录对应充值明细
            TransRecordOceanDetailSecondary txTransRecordDetail = transRecordOceanDetailSecondaryMapper.selectList(new LambdaQueryWrapper<TransRecordOceanDetailSecondary>().eq(TransRecordOceanDetailSecondary::getTranId, id)).stream().filter(x -> x.getTranType() == 1).findFirst().get();
            //充值明细对应的退款记录
            Long count = transRecordOceanDetailSecondaryMapper.selectCount(new LambdaQueryWrapper<TransRecordOceanDetailSecondary>().eq(TransRecordOceanDetailSecondary::getTranOutId, String.valueOf(txTransRecordDetail.getId())));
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
                .eq(CustomerReserveAcctTranDetail::getTranNo, PREFIX + String.valueOf(transRecord.getId())));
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

        // 6、进行实际加款|扣款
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
            customerBill.setTranId(id);
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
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
            customerBill.setTranId(id);
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }

        //删除交易记录、交易明细
        return proxy.deleteByRecordId(id);
    }

    @Override
    public Boolean deleteByRecordId(String id) {
        //删除交易明细
        int b1 = transRecordOceanDetailSecondaryMapper.delete(new LambdaQueryWrapper<TransRecordOceanDetailSecondary>()
                .eq(TransRecordOceanDetailSecondary::getTranId, id));

        //删除交易记录
        int b2 = baseMapper.deleteById(id);
        return b1 > 0 && b2 > 0;
    }

}

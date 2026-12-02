/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.service.xhs.impl;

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
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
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
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.service.xhs.XhsTransRecordDetailNewSecondaryService;
import com.semple.manager.base.service.xhs.XhsTransRecordNewSecondaryService;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.utils.RecordNewSecondaryCalculateUtil;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.req.xhs.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsRebateSecondInfoRespVo;
import com.semple.manager.constants.CommonConstants;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.out.vo.req.SendTextMsgReqVo;
import com.semple.manager.out.vo.req.UpdateMessageReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 小红书二代交易记录表（新） 服务实现类
 *
 * @author zengzhewen
 * @since 2026-04-08
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class XhsTransRecordNewSecondaryServiceImpl extends ServiceImpl<XhsTransRecordNewSecondaryMapper, XhsTransRecordNewSecondary> implements XhsTransRecordNewSecondaryService {

    private final XhsTransRecordDetailNewSecondaryMapper xhsTransRecordDetailNewSecondaryMapper;
    private final XhsTransRecordDetailNewSecondaryService xhsTransRecordDetailNewSecondaryService;
    private final CustomerReserveAcctMapper customerReserveAcctMapper;
    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    private final CustomerReserveAcctService customerReserveAcctService;
    private final CustomerInfoMapper customerInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final AgentInfoMapper agentInfoMapper;
    private final RebateTypeMapper rebateTypeMapper;
    private final SysDeptMapper sysDeptMapper;
    private final ReserveAcctCalculateService reserveAcctCalculateService;
    private final CustomerBillMapper customerBillMapper;
    private final XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;
    private final XhsRebateInfoMapper xhsRebateInfoMapper;
    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;
    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    private final BaseConfig baseConfig;

    private final WechatFeignService wechatFeignService;

    private final FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    private final XhsRebateSecondInfoMapper xhsRebateSecondInfoMapper;

    private final AgentReserveAcctCalculateService agentReserveAcctCalculateService;

    private final AgentReserveAcctMapper agentReserveAcctMapper;

    private final AgentReserveAcctTranDetailMapper agentReserveAcctTranDetailMapper;

    private final AgentGroupInfoService agentGroupInfoService;

    private final RedissonClientTemplate redissonClientTemplate;

    private final MessageGroupInfoService messageGroupInfoService;

    private final XhsSecondaryCardSyncService cardSyncService;

    /**
     * 二代订单对应资金变更记录的交易编号前缀
     */
    private static final String PREFIX = "se";


    @Override
    public void add(List<AddXhsTransRecordReqVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        List<XhsTransRecordNewSecondary> transRecordList = new ArrayList<>();
        for (AddXhsTransRecordReqVo reqVo : list) {
            XhsTransRecordNewSecondary transRecord = new XhsTransRecordNewSecondary();
            BeanUtils.copyProperties(reqVo, transRecord);
            transRecord.setId(Long.parseLong(reqVo.getId()));
            transRecord.setTranVoucher(StringUtils.isNotBlank(transRecord.getTranVoucher()) ? JSONUtil.toJsonStr(Arrays.asList(transRecord.getTranVoucher())) : null);
            transRecordList.add(transRecord);
        }
        baseMapper.insert(transRecordList);
    }


    @Override
    public int updateStatus(String[] ids, int tranStatus, String reason) {
        XhsTransRecordNewSecondary transRecord = new XhsTransRecordNewSecondary();
        transRecord.setTranStatus(tranStatus);
        transRecord.setReason(reason);
        transRecord.setTranTime(new Date());
        QueryWrapper<XhsTransRecordNewSecondary> queryWrapperDetail = new QueryWrapper<>();
        queryWrapperDetail.in("id", Arrays.asList(ids));
        if (tranStatus == TransferStatusEnum.WARN_WAIT.getStatus()) {
            queryWrapperDetail.eq("tran_status", TransferStatusEnum.WAIT.getStatus());
        }
        return baseMapper.update(transRecord, queryWrapperDetail);
    }

    @Override
    public EnterOrderTransferRecordRespVo queryTransferInfo(QueryXhsNewSecondaryTransferInfoReqVo reqVo, boolean isImport, Long corporateId) {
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
        return this.buildEnterOrderByRecord(reqVo, corporateId);
    }


    /**
     * 验证 dateStr 是否符合 yyyy-MM-dd HH:mm:ss 格式
     *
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
     *
     * @param reqVo
     * @return
     */
    public EnterOrderTransferRecordRespVo buildEnterOrderByRecord(QueryXhsNewSecondaryTransferInfoReqVo reqVo, Long corporateId) {

        //转账类型 1:充值（代理商账户转账到客户广告账户） 2：退款（客户广告账户转账到代理商账户） 3：转账（客户广告账户A转账到客户广告账户B）
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(reqVo.getTransferType());

        //判断交易记录重复（充值|退款 + 客户 + 账户id + 交易金额 + 交易时间判重）
        this.checkRepeat(typeEnum, reqVo.getCustId(), DateUtil.parseDateTime(reqVo.getTranTime()), new BigDecimal(reqVo.getAmount()), reqVo.getSubAdvertiserId());


        //广告账户
        XhsAdvertiserAcctInfo advertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, reqVo.getSubAdvertiserId()));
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

        //负责人
        SysUser sysUser = customerInfo != null ? sysUserMapper.selectById(customerInfo.getResponsId()) : null;


        //转账记录
        EnterOrderTransferRecordRespVo transferRecord = new EnterOrderTransferRecordRespVo();
        transferRecord.setId(IdUtil.getSnowflake().nextId());
        transferRecord.setTransactionTime(reqVo.getTranTime());
        transferRecord.setType(typeEnum.getName());
        transferRecord.setTranInAdvId(typeEnum == TransferTypeEnum.RECHARGE ? String.valueOf(advertiserAcctInfo.getSubAdvertiserId()) : String.valueOf(agentInfo.getId()));
        transferRecord.setTranInAdvName(typeEnum == TransferTypeEnum.RECHARGE ? advertiserAcctInfo.getSubAdvertiserName() : agentInfo.getAgentName());
        transferRecord.setTranOutAdvId(typeEnum == TransferTypeEnum.REFUND ? String.valueOf(advertiserAcctInfo.getSubAdvertiserId()) : String.valueOf(agentInfo.getId()));
        transferRecord.setTranOutAdvName(typeEnum == TransferTypeEnum.REFUND ? advertiserAcctInfo.getSubAdvertiserName() : agentInfo.getAgentName());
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
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, String.valueOf(advertiserAcctInfo.getSubAdvertiserId()), corporateId, transferRecord, customerReserveId);
        transferRecord.setChildren(transactionDetailList);
        return transferRecord;
    }


    /**
     * 构建交易明细
     *
     * @param typeEnum       交易类型 {@link TransferTypeEnum}
     * @param advertiserId   广告账户id（充值时-只有唯一的广告账户id，转账时-传接收方广告账户id，总得来说 充值和转账都是接收方转账id 退款用不到）
     * @param transferRecord 转账记录
     * @param fundAccountId  资金账户id
     * @return
     */
    public List<EnterOrderTransactionDetailsRespVo> buildDetails(TransferTypeEnum typeEnum, String advertiserId, Long corporateId, EnterOrderTransferRecordRespVo transferRecord, String fundAccountId) {
        List<EnterOrderTransactionDetailsRespVo> list = new ArrayList<>();
        List<TransactionDetailsPointReqVo> pointInfoList = null;
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        //交易金额
        BigDecimal tradeAmount = new BigDecimal(transferRecord.getAmount());

        //查询广告账户信息
        QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(advertiserId);

        //===============充值场景===============
        if (typeEnum == TransferTypeEnum.RECHARGE) {
            detailsRespVo = new EnterOrderTransactionDetailsRespVo();
            detailsRespVo.setId(IdUtil.getSnowflake().nextId());
            detailsRespVo.setType(typeEnum.getName());
            detailsRespVo.setAccountId(transferRecord.getTranInAdvId());
            detailsRespVo.setAccountName(transferRecord.getTranInAdvName());
            detailsRespVo.setTransactionAmount(transferRecord.getAmount());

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

            //代理商返点
            BigDecimal totalPoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? queryAdvAcctRespVo.getPublicPolicy().add(queryAdvAcctRespVo.getPublicAfter()) : queryAdvAcctRespVo.getPrivatePolicy().add(queryAdvAcctRespVo.getPrivateAfter());
            fillAgentPointInfo(detailsRespVo, transferRecord.getAgentId(), totalPoint, typeEnum.getType(), queryAdvAcctRespVo, customerReserveAcct.getBusinessType());

            detailsRespVo.setRelationTransNo(null);
            list.add(detailsRespVo);
            return list;
        }

        //===============退款场景===============
        //查询广告账户对应的支付记录+已退款金额
        List<GetAdvRechargeRespVo> respVoList = baseMapper.queryByAdvId(transferRecord.getTranOutAdvId(), transferRecord.getAgentId());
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
            if(customerReserveAcct ==null){
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"客户所属资金账号不存在!");
            }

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

            XhsRebateInfo xhsRebateInfo = null;
            for (GetAdvRechargeRespVo respVo : respVoList) {
                detailsRespVo = new EnterOrderTransactionDetailsRespVo();
                detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
                detailsRespVo.setAccountId(transferRecord.getTranOutAdvId());
                detailsRespVo.setAccountName(transferRecord.getTranOutAdvName());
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

                //todo 获取退款记录当时的广告账户后返 为空
                xhsRebateInfo = this.queryAcctHistoryRebate(transferRecord.getTranOutAdvId(), respVo.getTranTime());

                //代理商返点
                BigDecimal totalPoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? respVo.getRebatePolicy().add(xhsRebateInfo.getPublicAfter()) : respVo.getRebatePolicy().add(xhsRebateInfo.getPrivateAfter());
                fillAgentPointInfo(detailsRespVo, transferRecord.getAgentId(), totalPoint, typeEnum.getType(), queryAdvAcctRespVo, customerReserveAcct.getBusinessType());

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
    public List<EnterOrderTransactionDetailsRespVo> findFillInfo(XhsTransactionNewSecondaryDetailsReqVo transactionDetailsReqVo, Long corporateId) {

        CustomerReserveAcct reserveAcct = customerReserveAcctMapper.selectById(transactionDetailsReqVo.getFundAccountId());
        if (reserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
        }

        //查询广告账户详情
        QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(transactionDetailsReqVo.getAdvertiserId());

        List<TransactionDetailsPointReqVo> pointInfoList = null;

        List<EnterOrderTransactionDetailsRespVo> detailsList = new ArrayList<>();
        EnterOrderTransactionDetailsRespVo detailsRespVo = null;
        for (XhsTransactionDetailsPointReqVo point : transactionDetailsReqVo.getPointReqVoList()) {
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

            //手动补录充值单时，获取不到当时的代理商返点，所以都赋值0
            detailsRespVo.setAgentRebateAmount(BigDecimal.ZERO);
            detailsRespVo.setAgentRebatePolicy(BigDecimal.ZERO);
            detailsRespVo.setAgentProfit(BigDecimal.ZERO);

            detailsRespVo.setCustomerReserveId(reserveAcct.getId());
            detailsRespVo.setCustomerReserveName(reserveAcct.getName());

            detailsList.add(detailsRespVo);
        }

        detailsList.forEach(x -> x.setId(IdUtil.getSnowflake().nextId()));

        return detailsList;
    }


    /**
     * 根据广告账户id，查询广告账户详情
     *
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
        queryAdvAcctRespVo.setPublicAfter(rebateInfo.getPublicAfter());
        queryAdvAcctRespVo.setPrivatePolicy(rebateInfo.getPrivatePolicy());
        queryAdvAcctRespVo.setPrivateAfter(rebateInfo.getPrivateAfter());
        queryAdvAcctRespVo.setRebateTypeName(rebateType.getRebateTypeName());
        queryAdvAcctRespVo.setAgentName(agentInfo.getAgentName());
        queryAdvAcctRespVo.setAgentId(xhsAdvertiserAcctInfo.getAgentId());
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
     *
     * @param rebatePoint       返点政策
     * @param rebateTypeName    返点类型名称
     * @param fundAccount       资金账户名称
     * @param fundAccountId     资金账户ID
     * @param transactionAmount 交易金额
     * @return
     */
    private TransactionDetailsPointReqVo buildPointInfo(String rebatePoint, String rebateTypeName, String fundAccount, String fundAccountId, BigDecimal transactionAmount) {
        TransactionDetailsPointReqVo pointReqVo = new TransactionDetailsPointReqVo();
        //返点政策（保留2位小数）
        pointReqVo.setRebatePoint(new BigDecimal(rebatePoint).setScale(2, RoundingMode.HALF_UP).toPlainString());
        //返点类型名称
        pointReqVo.setRebateTypeName(rebateTypeName);
        //手动补录无法还原历史后返政策，按零值落库，避免保存明细时空值转换。
        pointReqVo.setRebateAfterPolicy(BigDecimal.ZERO.toPlainString());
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
     *
     * @param detailsRespVo      被填充对象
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

    /**
     * 填充代理商返点利润相关信息
     *
     * @param detailsRespVo
     * @param agentId       代理商ID
     * @param totalPoint    客户广告账户总返（前返+后返）
     */
    private void fillAgentPointInfo(EnterOrderTransactionDetailsRespVo detailsRespVo, Long agentId, BigDecimal totalPoint, Integer tranType, QueryAdvAcctRespVo queryAdvAcctRespVo, String businessType) {
        boolean isPublic = ObjectUtil.equal(businessType, BaseConstant.BUSINESS_TYPE_BUSINESS);
        XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(agentId, null, detailsRespVo.getAccountId());
        String rebateTypeName = rebateSecondInfo.getRebateType() != null ? CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateType())) : null;
        //返点
        detailsRespVo.setAgentRebatePolicy(rebateSecondInfo.getPublicPolicy());
        detailsRespVo.setAgentRebateTypeName(rebateTypeName);
        detailsRespVo.getPointInfoList().get(0).setRebateAfterPolicy(isPublic ? queryAdvAcctRespVo.getPublicAfter().toPlainString() : queryAdvAcctRespVo.getPrivateAfter().toPlainString());
        detailsRespVo.setAgentRebateAfterPolicy(rebateSecondInfo.getPublicAfter());
        //实付
        if (rebateSecondInfo.getRebateType() == null) {
            //代理商未配置返点时，实付就是交易金额
            detailsRespVo.setAgentRebateAmount(new BigDecimal(detailsRespVo.getTransactionAmount()));
        } else {
            //实付金额
            detailsRespVo.setAgentRebateAmount(ReturnPointUtil.getPostReturnAmount(rebateTypeName, detailsRespVo.getAgentRebatePolicy(), new BigDecimal(detailsRespVo.getTransactionAmount())));
        }

        //对私利润系数（对公时传0）
        BigDecimal profitCoefficient = this.getProfitCoefficient(detailsRespVo.getCustomerReserveId());
        detailsRespVo.setProfitCoefficient(profitCoefficient);
        //计算利润
        detailsRespVo.setAgentProfit(this.calculateAgentProfit(this.buildCalculateAgentProfitReqVo(detailsRespVo, isPublic, profitCoefficient, tranType)));
    }

    /**
     * 获取利润系数
     *
     * @param customerReserveId 客户资金账户id
     * @return
     */
    public CalculateAgentProfitReqVo buildCalculateAgentProfitReqVo(EnterOrderTransactionDetailsRespVo detailsRespVo, boolean isPublic, BigDecimal profitCoefficient, Integer tranType) {
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

        CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
        calculateAgentProfitReqVo.setTransactionAmount(detailsRespVo.getTransactionAmount());
        calculateAgentProfitReqVo.setTranType(tranType);
        calculateAgentProfitReqVo.setPublic(isPublic);
        calculateAgentProfitReqVo.setPaymentAmount(pointReqVo.getPaymentAmount());
        calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
        calculateAgentProfitReqVo.setAgentRebateAmount(detailsRespVo.getAgentRebateAmount());
        calculateAgentProfitReqVo.setRebatePoint(pointReqVo.getRebatePoint());
        calculateAgentProfitReqVo.setRebateAfterPolicy(pointReqVo.getRebateAfterPolicy());
        calculateAgentProfitReqVo.setRebateTypeName(pointReqVo.getRebateTypeName());
        calculateAgentProfitReqVo.setAgentRebatePoint(detailsRespVo.getAgentRebatePolicy().toPlainString());
        calculateAgentProfitReqVo.setAgentRebateAfterPolicy(detailsRespVo.getAgentRebateAfterPolicy().toPlainString());
        calculateAgentProfitReqVo.setAgentRebateTypeName(detailsRespVo.getAgentRebateTypeName());
        return calculateAgentProfitReqVo;
    }

    public BigDecimal calculateAgentProfit(CalculateAgentProfitReqVo reqVo) {
        BigDecimal convertAmount = RecordNewSecondaryCalculateUtil.calculateConvertAmount(reqVo.isPublic(), reqVo.getPaymentAmount(), reqVo.getProfitCoefficient());
        BigDecimal previousProfitAmount = RecordNewSecondaryCalculateUtil.calculatePreviousProfitAmount(reqVo.isPublic(), reqVo.getPaymentAmount(), reqVo.getAgentRebateAmount(), convertAmount);
        BigDecimal custRebateAfterAmount = RecordNewSecondaryCalculateUtil.calculateRebateAfterAmount(reqVo.getTransactionAmount(), reqVo.getRebatePoint(), reqVo.getRebateAfterPolicy(), reqVo.getRebateTypeName());
        BigDecimal afterTaxAmount = RecordNewSecondaryCalculateUtil.calculateAfterTaxAmount(custRebateAfterAmount);
        BigDecimal agentRebateAfterAmount = RecordNewSecondaryCalculateUtil.calculateRebateAfterAmount(reqVo.getTransactionAmount(), reqVo.getAgentRebatePoint(), reqVo.getAgentRebateAfterPolicy(), reqVo.getAgentRebateTypeName());
        BigDecimal afterProfitAmount = RecordNewSecondaryCalculateUtil.calculateAfterProfitAmount(reqVo.isPublic(), agentRebateAfterAmount, custRebateAfterAmount, afterTaxAmount);
        log.info("-----------计算小红书代理商利润入参：{}，计算值:{}，{}，{}，{}，{},{}", JSONUtil.toJsonStr(reqVo), convertAmount.toPlainString(), previousProfitAmount.toPlainString(), custRebateAfterAmount.toPlainString(), afterTaxAmount.toPlainString(), agentRebateAfterAmount.toPlainString(), afterProfitAmount.toPlainString());
        return RecordNewSecondaryCalculateUtil.calculateAgentProfit(previousProfitAmount, afterProfitAmount, reqVo.getTranType());
    }

    public BigDecimal getProfitCoefficient(String customerReserveId) {
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(customerReserveId);
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
        }
        //对公
        if (ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS)) {
            return BigDecimal.ZERO;
        }
        //对私
        if (redisUtils.exists(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY)) {
            return new BigDecimal(redisUtils.get(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY));
        }
        return new BigDecimal(BaseConstant.PRIVATE_PROFIT_COEFFICIENT);
    }


    /**
     * 判断交易记录重复（充值|退款 + 客户 + 账户id + 交易金额 + 交易时间判重）
     *
     * @param typeEnum
     * @param custId
     * @param tranTime
     * @param amount
     * @param subAdvertiserId
     */
    public void checkRepeat(TransferTypeEnum typeEnum, String custId, Date tranTime, BigDecimal amount, String subAdvertiserId) {
        LambdaQueryWrapper<XhsTransRecordNewSecondary> queryWrapper = new LambdaQueryWrapper<XhsTransRecordNewSecondary>()
                .eq(XhsTransRecordNewSecondary::getCustId, custId)
                .eq(XhsTransRecordNewSecondary::getAmount, amount)
                .eq(XhsTransRecordNewSecondary::getTranTime, tranTime)
                .eq(typeEnum == TransferTypeEnum.RECHARGE, XhsTransRecordNewSecondary::getTranInAdvId, subAdvertiserId)
                .eq(typeEnum == TransferTypeEnum.REFUND, XhsTransRecordNewSecondary::getTranOutAdvId, subAdvertiserId);
        Long count = baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易记录重复");
        }
    }


    @Override
    public Boolean saveTransRecord(QueryXhsNewSecondaryTransferInfoReqVo param, boolean isImport, Long corporateId) {
        TransferTypeEnum typeEnum = TransferTypeEnum.getByType(param.getTransferType());

        //判断交易记录重复（充值|退款 + 客户 + 账户id + 交易金额 + 交易时间判重）
        this.checkRepeat(typeEnum, param.getCustId(), DateUtil.parseDateTime(param.getTranTime()), new BigDecimal(param.getAmount()), param.getSubAdvertiserId());

        EnterOrderTransferRecordRespVo transferRecordRespVo = this.queryTransferInfo(param, isImport, corporateId);

        paramFitter(param, param.getTransferType());

        XhsTransRecordNewSecondaryService proxy = (XhsTransRecordNewSecondaryService) AopContext.currentProxy();
        proxy.executeSaveRecord(transferRecordRespVo, param, corporateId);

        return true;
    }

    /**
     * 参数适配
     *
     * @param param
     * @param type  交易类型 {@link TransferTypeEnum}
     */
    public void paramFitter(QueryXhsNewSecondaryTransferInfoReqVo param, Integer type) {
        param.setRebatePoint(null);
        if (CollectionUtil.isNotEmpty(param.getPointReqVoList())) {
            List<XhsTransactionDetailsPointReqVo> pointReqVoList = param.getPointReqVoList();
            if (type == TransferTypeEnum.RECHARGE.getType()) {
                //填充返点
                param.setRebatePoint(pointReqVoList.get(0).getRebatePoint());
            } else {

                //前端校验 这里必须是退款的记录

                //广告账户ID去重数量
                List<String> advertiserIds = pointReqVoList.stream().map(XhsTransactionDetailsPointReqVo::getAdvertiserId).distinct().collect(Collectors.toList());
                //资金账户ID去重数量
                List<String> fundAccountIds = pointReqVoList.stream().map(XhsTransactionDetailsPointReqVo::getFundAccountId).distinct().collect(Collectors.toList());
                if (advertiserIds.size() != 1 || fundAccountIds.size() != 1) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据异常，补入退款记录广告账户ID或资金账户ID不唯一");
                }

                param.setPointReqVoList(pointReqVoList);
            }
        }
    }


    /**
     * 执行保存
     *
     * @param transferRecord 转账记录
     * @param param          入参
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeSaveRecord(EnterOrderTransferRecordRespVo transferRecord, QueryXhsNewSecondaryTransferInfoReqVo param, Long corporateId) {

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

            //资金账户
            CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(transferRecord.getChildren().get(0).getCustomerReserveId());
            //查询广告账户信息
            QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(transferRecord.getChildren().get(0).getAccountId());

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

            //广告账户总返
            BigDecimal totalPoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? new BigDecimal(pointReqVo.getRebatePoint()).add(queryAdvAcctRespVo.getPublicAfter()) : new BigDecimal(pointReqVo.getRebatePoint()).add(queryAdvAcctRespVo.getPrivateAfter());
            fillAgentPointInfo(detailsRespVo, transferRecord.getAgentId(), totalPoint, type, queryAdvAcctRespVo, customerReserveAcct.getBusinessType());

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
                XhsTransactionNewSecondaryDetailsReqVo transactionDetailsReqVo = new XhsTransactionNewSecondaryDetailsReqVo();
                transactionDetailsReqVo.setAdvertiserId(param.getSubAdvertiserId());
                transactionDetailsReqVo.setFundAccountId(param.getPointReqVoList().get(0).getFundAccountId());
                transactionDetailsReqVo.setPointReqVoList(param.getPointReqVoList());
                transactionDetailList.addAll(this.findFillInfo(transactionDetailsReqVo, corporateId));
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
        String agentUuid = null;
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //1.变更资金账户余额，返回uuid(唯一值，和id类型)  此时资金账户的交易金额就是真实变更金额（转账只算差额）
            TransactionDetailsPointReqVo pointInfo = getPointInfo(type, transferRecord.getChildren());
            uuid = changeReserveAcct(fundAccountId, transferRecord.getCustId(), changeAmount, type, pointInfo, transferAmountEnough);

            //todo 更新代理商资金余额，删除订单退回
            AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>().eq(AgentReserveAcct::getAgentId, transferRecord.getAgentId()));
            if (agentReserveAcct != null) {
                //代理商实付金额
                BigDecimal agentRebateAmount = transactionDetailList.stream().map(x -> x.getAgentRebateAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
                agentUuid = changeAgentReserveAcct(agentReserveAcct.getId(), agentRebateAmount, type, transferRecord.getTranInAdvId(), transferRecord.getTranInAdvName(), null, null, new BigDecimal(transferRecord.getAmount()));
            }
        }

        //2.保存交易记录和交易记录详情 返回交易记录id 此时转账记录的金额就是转账单金额（转账只算差额）
        XhsTransRecordNewSecondaryService proxy = (XhsTransRecordNewSecondaryService) AopContext.currentProxy();
        Long recordId = proxy.saveRecords(type, transferRecord, getRemainAmount(fundAccountId), param.getChangeFundAccount());

        //开启改变资金账户余额
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, PREFIX + recordId);
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            // 更新交易记录id到代理商资金变更记录里
            if (StringUtils.isNotBlank(agentUuid)) {
                LambdaUpdateWrapper<AgentReserveAcctTranDetail> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(AgentReserveAcctTranDetail::getTranNo, agentUuid);
                wrapper.set(AgentReserveAcctTranDetail::getTranNo, PREFIX + recordId);
                agentReserveAcctTranDetailMapper.update(wrapper);
            }

            //4.更新资金变更记录id
            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, PREFIX + recordId);
            customerBillUpdateWrapper.set(CustomerBill::getTranNo, PREFIX + recordId);
            customerBillMapper.update(customerBillUpdateWrapper);
        }
    }


    @Override
    public CompanyPaidAmountRespVo companyPaidAmount(CompanyPaidAmountReqVo reqvo) {
        //广告账户——金额、返点、返点类型，计算实付
        BigDecimal paymentAmount = ReturnPointUtil.getPostReturnAmount(reqvo.getRebateTypeName(), new BigDecimal(reqvo.getRebatePoint()), reqvo.getTransactionAmount());

        //资金账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(reqvo.getCustomerReserveId());
        //查询广告账户信息
        QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(reqvo.getAccountId());
        //广告账户总返点
        boolean isPublic = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS);

        //对私利润系数（对公时传1）
        BigDecimal profitCoefficient = this.getProfitCoefficient(reqvo.getCustomerReserveId());
        XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(queryAdvAcctRespVo.getAgentId(), null, queryAdvAcctRespVo.getAdvertiserId());
        String agentRebateTypeName = rebateSecondInfo.getRebateType() != null ? CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateType())) : null;
        CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
        calculateAgentProfitReqVo.setTransactionAmount(reqvo.getTransactionAmount().toPlainString());
        calculateAgentProfitReqVo.setTranType(TransferTypeEnum.RECHARGE.getType());
        calculateAgentProfitReqVo.setPublic(isPublic);
        calculateAgentProfitReqVo.setPaymentAmount(paymentAmount.toPlainString());
        calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
        calculateAgentProfitReqVo.setAgentRebateAmount(reqvo.getAgentRebateAmount());
        calculateAgentProfitReqVo.setRebatePoint(reqvo.getRebatePoint());
        calculateAgentProfitReqVo.setRebateAfterPolicy(isPublic ? queryAdvAcctRespVo.getPublicAfter().toPlainString() : queryAdvAcctRespVo.getPrivateAfter().toPlainString());
        calculateAgentProfitReqVo.setRebateTypeName(queryAdvAcctRespVo.getRebateTypeName());
        calculateAgentProfitReqVo.setAgentRebatePoint(rebateSecondInfo.getPublicPolicy().toPlainString());
        calculateAgentProfitReqVo.setAgentRebateAfterPolicy(rebateSecondInfo.getPublicAfter().toPlainString());
        calculateAgentProfitReqVo.setAgentRebateTypeName(agentRebateTypeName);
        //计算利润
        BigDecimal agentProfit = this.calculateAgentProfit(calculateAgentProfitReqVo);

        CompanyPaidAmountRespVo respVo = new CompanyPaidAmountRespVo();
        respVo.setPaymentAmount(paymentAmount);
        respVo.setAgentProfit(agentProfit);
        return respVo;
    }


    /**
     * 校验数据有效性（同一笔单（子单），退款记录的广告账户和资金账户应该是唯一）
     *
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
     *
     * @param fundAccountId 资金账户id
     * @return
     */
    public BigDecimal getRemainAmount(String fundAccountId) {
        //剩余金额 （账户余额-垫款已用-已冻结）
        CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(fundAccountId);
        return customerReserveAcct.getActualAvailableAmount();
    }


    /**
     * 资金账户余额变更
     *
     * @param fundAccountId 资金账户id
     * @param amount        变更金额（正数）
     * @param type          交易类型 {@link TransferTypeEnum}
     * @param pointInfo     返点相关信息
     */
    public String changeReserveAcct(String fundAccountId, String custId, BigDecimal amount, Integer type, TransactionDetailsPointReqVo pointInfo, boolean transferAmountEnough) {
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
            customerBill.setTranContent(BillType.SUPPLEMENT_SECOND_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_SECOND_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        return uuid;
    }

    /**
     * 代理商资金余额变更
     *
     * @param agentCustAccountId
     * @param amount
     * @param type
     * @return
     */
    public String changeAgentReserveAcct(String agentCustAccountId, BigDecimal amount, Integer type, String advertiserId, String advertiserName, String campaignAccountId, String email, BigDecimal transAmount) {
        AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectById(agentCustAccountId);
        if (agentReserveAcct == null) {
            log.info("代理商资金账户未配置：{}", agentCustAccountId);
            return null;
        }

        //这里自己生成uuid作为transNo，后面根据这个uuid来更新真正的uuid
        String uuid = String.valueOf(IdUtil.getSnowflake().nextId());
        //交易类型
        String tranType = type == TransferTypeEnum.RECHARGE.getType() ? ReserveTranType.ADV_RECHARGE.getCode() : type == TransferTypeEnum.REFUND.getType() ? ReserveTranType.REFUND_RESERVE.getCode() : ReserveTranType.TRANS_RESERVE.getCode();

        if (type == TransferTypeEnum.REFUND.getType()) {
            //===============资金账户加钱===============
            agentReserveAcctCalculateService.incrTotalAmount(agentCustAccountId, amount, uuid, tranType, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
        } else {
            //===============资金账户扣钱===============
            AgentReserveAcct agentAcct = agentReserveAcctCalculateService.reduceTotalAmount(agentCustAccountId, amount, uuid, tranType, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            List<GetAgentGroupInfoRespVo> agentGroupInfoList = agentGroupInfoService.getAgentGroupInfo(agentReserveAcct.getAgentId(), "WECHAT_MESSAGE");
            if (!CollectionUtil.isEmpty(agentGroupInfoList)) {
                GetAgentGroupInfoRespVo groupInfo = agentGroupInfoList.get(0);
                StringBuilder sb = new StringBuilder("\n");
                sb.append("子账户ID：").append(advertiserId).append("\n");
                sb.append("投放账户ID：").append("").append("\n");
                sb.append("账户名称：").append(advertiserName).append("\n");
                sb.append("邮箱：").append("").append("\n");
                sb.append("交易金额：").append(transAmount).append("\n");
                sb.append("账户扣款：").append(amount).append("\n");
                sb.append("端口剩余备款：").append(agentAcct.getReserveAmount()).append("\n");
                SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                sendTextMsgReqVo.setTextContent(sb.toString());
                sendTextMsgReqVo.setConversationId(groupInfo.getGroupId());
                sendTextMsgReqVo.setIp(groupInfo.getIp());
                sendTextMsgReqVo.setGuid(groupInfo.getGuid());
                wechatFeignService.sendTextMsg(sendTextMsgReqVo);
            }
        }
        return uuid;
    }

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     *
     * @param type           交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount   资金账户剩余金额
     */
    @Override
    public Long saveRecords(int type, EnterOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, Integer changeFundAccount) {
        List<EnterOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

        //转账记录
        XhsTransRecordNewSecondary transRecord = new XhsTransRecordNewSecondary();
        transRecord.setCustId(transferRecord.getCustId());
        transRecord.setAgentId(transferRecord.getAgentId());
        transRecord.setTranVoucher(transferRecord.getPayVoucher());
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

        //代理商实付
        transRecord.setAgentRebateAmount(transactionDetailList.stream().map(x -> x.getAgentRebateAmount()).reduce(BigDecimal.ZERO, BigDecimal::add));
        //代理商利润
        transRecord.setAgentProfit(transactionDetailList.stream().map(x -> x.getAgentProfit()).reduce(BigDecimal.ZERO, BigDecimal::add));

        transRecord.setRemainAmount(remainAmount);
        //充值时 返点政策和返点类型才赋值，因为关联的多条充值单返点和类型可能不同
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            transRecord.setRebatePolicy(new BigDecimal(pointReqVo.getRebatePoint()));
            transRecord.setRebateTypeName(pointReqVo.getRebateTypeName());
            //todo 充值时取负数 对账数据需要，先注释
//            transRecord.setRebateAmount(transRecord.getRebateAmount().negate());
//            transRecord.setAgentRebateAmount(transRecord.getAgentRebateAmount().negate());
        }
        transRecord.setCustomerReserveId(pointReqVo.getFundAccountId());

        transRecord.setTranInAdvId(transferRecord.getTranInAdvId());
        transRecord.setTranInAdvName(transferRecord.getTranInAdvName());
        transRecord.setTranOutAdvId(transferRecord.getTranOutAdvId());
        transRecord.setTranOutAdvName(transferRecord.getTranOutAdvName());
        transRecord.setTranType(type);
        transRecord.setTranTime(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT));
        transRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        transRecord.setOrderType(2);
        transRecord.setChangeReserve(changeFundAccount);
        transRecord.setCreateBy(transferRecord.getUserId());

        baseMapper.insert(transRecord);

        List<XhsTransRecordDetailNewSecondary> transRecordDetailList = new ArrayList<>();
        XhsTransRecordDetailNewSecondary transRecordDetail = null;
        for (EnterOrderTransactionDetailsRespVo respVo : transactionDetailList) {
            //返点、实付金额相关
            TransactionDetailsPointReqVo point = respVo.getPointInfoList().get(0);

            transRecordDetail = new XhsTransRecordDetailNewSecondary();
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
            //营销平台
            transRecordDetail.setAmount(new BigDecimal(respVo.getTransactionAmount()));
            transRecordDetail.setRebateAmount(new BigDecimal(point.getPaymentAmount()));
            transRecordDetail.setRebatePolicy(new BigDecimal(point.getRebatePoint()));
            transRecordDetail.setRebateTypeName(point.getRebateTypeName());
            //代理商相关信息
            transRecordDetail.setAgentRebatePolicy(respVo.getAgentRebatePolicy());
            transRecordDetail.setAgentRebateTypeName(respVo.getAgentRebateTypeName());
            transRecordDetail.setAgentRebateAmount(respVo.getAgentRebateAmount());
            transRecordDetail.setAgentProfit(respVo.getAgentProfit());
            //关联充值id
            transRecordDetail.setTranOutId(StringUtils.isNotBlank(respVo.getTranOutId()) ? Long.parseLong(respVo.getTranOutId()) : null);
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setTranType(ObjectUtil.equal(respVo.getType(), TransferTypeEnum.RECHARGE.getName()) ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
            transRecordDetail.setTranTime(transRecord.getTranTime());
            transRecordDetail.setCreateBy(transferRecord.getUserId());
            transRecordDetail.setRebateAfterPolicy(new BigDecimal(point.getRebateAfterPolicy()));
            transRecordDetail.setAgentRebateAfterPolicy(respVo.getAgentRebateAfterPolicy());
            transRecordDetail.setProfitCoefficient(respVo.getProfitCoefficient());
            transRecordDetailList.add(transRecordDetail);
        }
        xhsTransRecordDetailNewSecondaryMapper.insert(transRecordDetailList);
        return transRecord.getId();
    }


    /**
     * 获取交易记录里的返点信息
     *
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
        Map<Long, List<XhsTransRecordDetailNewSecondary>> tranDetailMap = xhsTransRecordDetailNewSecondaryMapper.selectList(new LambdaQueryWrapper<XhsTransRecordDetailNewSecondary>()
                .in(XhsTransRecordDetailNewSecondary::getTranId, recordIds)).stream().collect(Collectors.groupingBy(XhsTransRecordDetailNewSecondary::getTranId));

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
            x.setChildren(buildDetailsRespVo(tranDetailMap.getOrDefault(x.getId(), Collections.EMPTY_LIST)));

            x.getChildren().forEach(xx -> {
                xx.setAccountId(x.getType() == 1 ? x.getTranInAdvId() : x.getTranOutAdvId());
                xx.setAccountName(x.getType() == 1 ? x.getTranInAdvName() : x.getTranOutAdvName());
                xx.setCustName(x.getCustName());
                xx.setResponName(x.getResponName());
                xx.setResponseDept(x.getResponseDept());
                xx.setBusinessName(x.getBusinessName());
            });
        });
        return page;
    }


    /**
     * 构建详情
     *
     * @param recordDetailList
     * @return
     */
    public List<EnterXhsOrderTransactionDetailsRespVo> buildDetailsRespVo(List<XhsTransRecordDetailNewSecondary> recordDetailList) {
        List<EnterXhsOrderTransactionDetailsRespVo> children = new ArrayList<>();
        EnterXhsOrderTransactionDetailsRespVo detailsRespVo = null;

        List<Long> transOutIds = recordDetailList.stream().map(XhsTransRecordDetailNewSecondary::getTranOutId).filter(x -> x != null).distinct().collect(Collectors.toList());
        //详情id - 交易单号
        Map<Long, Long> transDetailNoMap = CollectionUtil.isNotEmpty(transOutIds) ? xhsTransRecordDetailNewSecondaryMapper.selectBatchIds(transOutIds).stream().collect(Collectors.toMap(x -> x.getId(), XhsTransRecordDetailNewSecondary::getTranId)) : Collections.EMPTY_MAP;

        for (XhsTransRecordDetailNewSecondary detail : recordDetailList) {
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
            detailsRespVo.setRelationRechargeNo(detail.getTranOutId() != null ? String.valueOf(transDetailNoMap.get(detail.getTranOutId())) : null);
            detailsRespVo.setAgentRebateAmount(detail.getAgentRebateAmount());
            detailsRespVo.setAgentRebatePolicy(detail.getAgentRebatePolicy());
            detailsRespVo.setAgentRebateTypeName(detail.getAgentRebateTypeName());
            detailsRespVo.setAgentProfit(detail.getAgentProfit());
            children.add(detailsRespVo);
        }
        return children;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSupplementOrder(String id) {
        XhsTransRecordNewSecondary transRecord = baseMapper.selectById(id);

        if (transRecord.getTranStatus() != TransferStatusEnum.SUCCESS.getStatus()) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前订单状态无法删除");
        }

        if (transRecord == null || transRecord.getOrderType() != 2) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "非补录订单不支持删除");
        }

        if (transRecord.getChangeReserve() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "旧的历史订单不支持删除");
        }

        XhsTransRecordNewSecondaryService proxy = (XhsTransRecordNewSecondaryService) AopContext.currentProxy();

        // 1、判断关联的充值单有没有被退款
        if (transRecord.getTranType() == TransferTypeEnum.RECHARGE.getType() || transRecord.getTranType() == TransferTypeEnum.TRANS.getType()) {
            //交易记录对应充值明细
            XhsTransRecordDetailNewSecondary txTransRecordDetail = xhsTransRecordDetailNewSecondaryMapper.selectList(new LambdaQueryWrapper<XhsTransRecordDetailNewSecondary>().eq(XhsTransRecordDetailNewSecondary::getTranId, id)).stream().filter(x -> x.getTranType() == 1).findFirst().get();
            //充值明细对应的退款记录
            Long count = xhsTransRecordDetailNewSecondaryMapper.selectCount(new LambdaQueryWrapper<XhsTransRecordDetailNewSecondary>().eq(XhsTransRecordDetailNewSecondary::getTranOutId, String.valueOf(txTransRecordDetail.getId())));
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
                .eq(CustomerReserveAcctTranDetail::getTranNo, PREFIX + transRecord.getId()));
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

        //代理商资金账户
        AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>().eq(AgentReserveAcct::getAgentId, transRecord.getAgentId()));
        AgentReserveAcctTranDetail agentReserveAcctTranDetail = agentReserveAcctTranDetailMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcctTranDetail>()
                .eq(AgentReserveAcctTranDetail::getTranNo, PREFIX + transRecord.getId()));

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
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);

            //代理商扣款
            if (agentReserveAcct != null && agentReserveAcctTranDetail != null && transRecord.getAgentRebateAmount() != null) {
                agentReserveAcctCalculateService.reduceTotalAmount(agentReserveAcct.getId(), transRecord.getAgentRebateAmount(), id, ReserveTranType.REMOVE_ORDER.getCode(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            }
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
            customerBill.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);

            //代理商加款
            if (agentReserveAcct != null && agentReserveAcctTranDetail != null && transRecord.getAgentRebateAmount() != null) {
                agentReserveAcctCalculateService.incrTotalAmount(agentReserveAcct.getId(), transRecord.getAgentRebateAmount(), id, ReserveTranType.REMOVE_ORDER.getCode(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
            }
        }

        //删除交易记录、交易明细
        return proxy.deleteByRecordId(id);
    }

    @Override
    public Boolean deleteByRecordId(String id) {
        //删除交易明细
        int b1 = xhsTransRecordDetailNewSecondaryMapper.delete(new LambdaQueryWrapper<XhsTransRecordDetailNewSecondary>()
                .eq(XhsTransRecordDetailNewSecondary::getTranId, id));

        //删除交易记录
        int b2 = baseMapper.deleteById(id);
        return b1 > 0 && b2 > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean changStatus(ChangeSecondaryRecordStatusReqVo reqVo) {
        String lockKey = String.format(RedisKeyConstant.XHS_CHANGE_STATUS_LOCK_KEY, reqVo.getId());
        boolean locked = false;
        try {
            locked = redissonClientTemplate.tryLock(lockKey, java.util.concurrent.TimeUnit.SECONDS, 0, 10);
            if (!locked) {
                log.warn("操作频繁，请稍后再试，id:{}", reqVo.getId());
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作频繁，请稍后再试");
            }
            XhsTransRecordNewSecondary secondary = baseMapper.selectForUpdate(reqVo.getId());
            if (secondary == null) {
                return false;
            }
            validateOrderCorporate(secondary, reqVo.getCorporateId());
            boolean stopWarning = Objects.equals(secondary.getTranStatus(), TransferStatusEnum.WARN_WAIT.getStatus())
                    && Objects.equals(secondary.getTranType(), TransferTypeEnum.RECHARGE.getType())
                    && Objects.equals(reqVo.getTranStatus(), TransferStatusEnum.FAIL.getStatus());
            if (!Objects.equals(reqVo.getTranStatus(), TransferStatusEnum.SUCCESS.getStatus())
                    && !Objects.equals(reqVo.getTranStatus(), TransferStatusEnum.FAIL.getStatus())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易状态只能为成功或失败");
            }
            if (!Objects.equals(secondary.getTranStatus(), TransferStatusEnum.WAIT.getStatus()) && !stopWarning) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单已处理");
            }
            if (!Objects.equals(secondary.getTranType(), TransferTypeEnum.RECHARGE.getType())
                    && !Objects.equals(secondary.getTranType(), TransferTypeEnum.REFUND.getType())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "不支持的交易类型");
            }
            String detailPattern = Objects.equals(secondary.getTranType(), TransferTypeEnum.RECHARGE.getType())
                    ? RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY : RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY;
            validateExecutionDetails((Map<String, Object>) redisUtils.getObj(String.format(detailPattern, secondary.getId())),
                    reqVo.getTranStatus());
            CustomerReserveAcct customerReserveAcct = customerReserveAcctService.getById(secondary.getCustomerReserveId());
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
            }
            if (reqVo.getTranStatus().equals(TransferStatusEnum.SUCCESS.getStatus())) {
                if (secondary.getTranType() == TransferTypeEnum.RECHARGE.getType()) {
                    if (redisUtils.exists(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId()))) {
                        Map<String, Object> transDetailMap = (Map<String, Object>) redisUtils.getObj(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId()));
                        List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                        List<CustBillReqVo> billList = (List<CustBillReqVo>) transDetailMap.get("transBill");
                        String guid = (String) transDetailMap.get("guid");
                        String senderName = (String) transDetailMap.get("senderName");
                        String clientIp = (String) transDetailMap.get("ip");
                        String roomConversationId = (String) transDetailMap.get("roomConversationId");
                        String businessType = (String) transDetailMap.get("businessType");
                        String agentGroupId = (String) transDetailMap.get("agentGroupId");
                        List<XhsTransRecordDetailNewSecondary> detailList = new ArrayList<>();
                        BigDecimal rebateAmount = new BigDecimal("0");
                        BigDecimal agentRebateAmount = BigDecimal.ZERO;
                        BigDecimal agentProfit = BigDecimal.ZERO;
                        for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                            XhsTransRecordDetailNewSecondary transRecordDetail = new XhsTransRecordDetailNewSecondary();
                            BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                            if (addTransDetail.getTranOutId() != null) {
                                transRecordDetail.setTranOutId(Long.parseLong(addTransDetail.getTranOutId()));
                            }
                            if (addTransDetail.getTranId() != null) {
                                transRecordDetail.setTranId(Long.parseLong(addTransDetail.getTranId()));
                            }
                            if (addTransDetail.getAgentRebatePolicy() != null) {
                                transRecordDetail.setAgentRebatePolicy(addTransDetail.getAgentRebatePolicy());
                            }

                            transRecordDetail.setTranTime(new Date());
                            rebateAmount = rebateAmount.add(addTransDetail.getRebateAmount());
                            //获取利润系数
                            BigDecimal profitCoefficient = this.getProfitCoefficient(addTransDetail.getCustomerReserveId());
                            if (addTransDetail.getAgentRebateAmount() != null) {
                                transRecordDetail.setAgentRebateTypeName(addTransDetail.getAgentRebateTypeName());
                                agentRebateAmount = agentRebateAmount.add(addTransDetail.getAgentRebateAmount());
                                transRecordDetail.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                //QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(String.valueOf(addTransDetail.getAdvertiserId()));
                                XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(addTransDetail.getAgentId(), null, addTransDetail.getAdvertiserId());
                                String agentRebateTypeName = rebateSecondInfo.getRebateType() != null ? CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateType())) : null;
                                CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
                                calculateAgentProfitReqVo.setTransactionAmount(addTransDetail.getAmount().toPlainString());
                                calculateAgentProfitReqVo.setTranType(TransferTypeEnum.RECHARGE.getType());
                                calculateAgentProfitReqVo.setPublic(ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS));
                                calculateAgentProfitReqVo.setPaymentAmount(addTransDetail.getRebateAmount().toPlainString());
                                calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
                                calculateAgentProfitReqVo.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                calculateAgentProfitReqVo.setRebatePoint(addTransDetail.getRebatePolicy().toPlainString());
                                calculateAgentProfitReqVo.setRebateAfterPolicy(addTransDetail.getAfterPolicy().toPlainString());
                                calculateAgentProfitReqVo.setRebateTypeName(addTransDetail.getRebateTypeName());
                                calculateAgentProfitReqVo.setAgentRebatePoint(rebateSecondInfo.getPublicPolicy().toPlainString());
                                calculateAgentProfitReqVo.setAgentRebateAfterPolicy(rebateSecondInfo.getPublicAfter().toPlainString());
                                calculateAgentProfitReqVo.setAgentRebateTypeName(agentRebateTypeName);
                                BigDecimal profit = this.calculateAgentProfit(calculateAgentProfitReqVo);
                                transRecordDetail.setAgentProfit(profit);
                                agentProfit = agentProfit.add(profit);
                                transRecordDetail.setAgentRebateTypeName(agentRebateTypeName);
                                transRecordDetail.setRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getRebateAfterPolicy()));
                                transRecordDetail.setAgentRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getAgentRebateAfterPolicy()));
                                transRecordDetail.setProfitCoefficient(calculateAgentProfitReqVo.getProfitCoefficient());
                            }
                            detailList.add(transRecordDetail);
                        }
                        secondary.setRebateAmount(rebateAmount);
                        secondary.setAgentProfit(agentProfit);
                        secondary.setAgentRebateAmount(agentRebateAmount);
                        List<CustomerBill> custBillList = new ArrayList<>();
                        for (CustBillReqVo bill : billList) {
                            CustomerBill custBill = new CustomerBill();
                            BeanUtils.copyProperties(bill, custBill);
                            custBillList.add(custBill);
                        }
                        customerBillMapper.insert(custBillList);

                        xhsTransRecordDetailNewSecondaryService.insert(detailList);
                        //执行资金账户扣款逻辑
                        customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(secondary.getCustomerReserveId(), secondary.getRebateAmount().abs(), String.valueOf(secondary.getId()), ReserveTranType.ADV_RECHARGE.getCode(), true);

                        //代理商资金账户
                        AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>()
                                .eq(AgentReserveAcct::getAgentId, secondary.getAgentId()).eq(AgentReserveAcct::getDeleted, 1));
                        //执行代理商资金扣款逻辑
                        if (agentReserveAcct != null) {
                            AgentReserveAcct agentAcct = agentReserveAcctCalculateService.reduceTotalAmount(agentReserveAcct.getId(), agentRebateAmount, String.valueOf(secondary.getId()), ReserveTranType.ADV_RECHARGE.getCode(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
                            if (agentGroupId != null) {
                                //发送端口备款账户变更通知
                                StringBuilder agentGroupMsg = new StringBuilder("\n");
                                agentGroupMsg.append("【端口备款余额变更通知】").append("\n");
                                agentGroupMsg.append("端口剩余备款：").append(agentAcct.getReserveAmount()).append("\n");

                                SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                                sendTextMsgReqVo.setTextContent(agentGroupMsg.toString());
                                sendTextMsgReqVo.setConversationId(agentGroupId);
                                sendTextMsgReqVo.setIp(clientIp);
                                sendTextMsgReqVo.setGuid(guid);
                                wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                            }
                        } else {
                            log.error("代理商资金账户不存在");
                        }
                        String url = reqVo.getTranVoucher().substring(2, reqVo.getTranVoucher().length() - 2);
                        String resultInclude = url.replace(baseConfig.tosVideoBucketDomain, "");
                        //发送微信消息 截图
                        Result<Map<String, Object>> uploadJsonResult = wechatFeignService.cdnC2cUpload(guid, resultInclude, clientIp);
                        if (uploadJsonResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && uploadJsonResult.getData() != null) {
                            Map<String, Object> uploadJson = uploadJsonResult.getData();
                            wechatFeignService.sendImage(guid, roomConversationId, (String) uploadJson.get("file_id"), (Integer) uploadJson.get("file_size"),
                                    (Integer) uploadJson.get("image_width"), (Integer) uploadJson.get("image_height"), (String) uploadJson.get("aes_key"), (String) uploadJson.get("file_md5"), clientIp, reqVo.getTranVoucher());
                        } else {
                            log.info("微信cdn图片上传失败！");
                        }
                        //发送备款账户变更通知
                        StringBuilder sb = new StringBuilder("\n");
                        sb.append("【资金账户余额变更】").append("\n");
                        sb.append("资金账户名称：").append(customerReserveAcct.getName()).append("\n");
                        sb.append("余额变更为：").append(customerReserveAcct.getActualAvailableAmount()).append("\n");

                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(sb.toString());
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);

                        //删除缓存
                        afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId())));
                    } else {
                        log.error("未查询到缓存中小红书交易单");
                    }
                } else if (secondary.getTranType() == TransferTypeEnum.REFUND.getType()) {
                    if (redisUtils.exists(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId()))) {
                        Map<String, Object> transDetailMap = (Map<String, Object>) redisUtils.getObj(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId()));
                        List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                        List<CustBillReqVo> billList = (List<CustBillReqVo>) transDetailMap.get("transBill");
                        String guid = (String) transDetailMap.get("guid");
                        String senderName = (String) transDetailMap.get("senderName");
                        String clientIp = (String) transDetailMap.get("ip");
                        String roomConversationId = (String) transDetailMap.get("roomConversationId");
                        String businessType = (String) transDetailMap.get("businessType");
                        String agentGroupId = (String) transDetailMap.get("agentGroupId");
                        List<XhsTransRecordDetailNewSecondary> detailList = new ArrayList<>();
                        List<UpdateTranDetailFrozenAmountReqVo> updateTranDetailList = new ArrayList<>();
                        BigDecimal rebateAmount = new BigDecimal("0");
                        BigDecimal agentRebateAmount = BigDecimal.ZERO;
                        BigDecimal agentProfit = BigDecimal.ZERO;
                        for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                            XhsTransRecordDetailNewSecondary transRecordDetail = new XhsTransRecordDetailNewSecondary();
                            BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                            if (addTransDetail.getTranOutId() != null) {
                                transRecordDetail.setTranOutId(Long.parseLong(addTransDetail.getTranOutId()));
                            }
                            if (addTransDetail.getTranId() != null) {
                                transRecordDetail.setTranId(Long.parseLong(addTransDetail.getTranId()));
                            }
                            if (addTransDetail.getAgentRebatePolicy() != null) {
                                transRecordDetail.setAgentRebatePolicy(addTransDetail.getAgentRebatePolicy());
                            }
                            transRecordDetail.setTranTime(new Date());
                            rebateAmount = rebateAmount.add(transRecordDetail.getRebateAmount());
                            if (addTransDetail.getTranOutId() != null) {
                                UpdateTranDetailFrozenAmountReqVo updateTranDetail = new UpdateTranDetailFrozenAmountReqVo();
                                updateTranDetail.setId(Long.parseLong(addTransDetail.getTranOutId()));
                                updateTranDetail.setFrozenAmount(BigDecimal.ZERO);
                                updateTranDetailList.add(updateTranDetail);
                            }
                            //查询查询广告账户后返
                            XhsRebateInfo advRebateInfo = this.queryAcctHistoryRebate(addTransDetail.getAdvertiserId(), DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
                            //获取利润系数
                            BigDecimal profitCoefficient = this.getProfitCoefficient(addTransDetail.getCustomerReserveId());
                            BigDecimal afterPolicy = BigDecimal.ZERO;
                            if (advRebateInfo != null) {
                                if (businessType.equals("BUSINESS_TO_BUSINESS")) {
                                    afterPolicy = advRebateInfo.getPublicAfter();
                                } else {
                                    afterPolicy = advRebateInfo.getPrivateAfter();
                                }
                            }
                            if (addTransDetail.getAgentRebateAmount() != null) {
                                transRecordDetail.setAgentRebateTypeName(addTransDetail.getAgentRebateTypeName());
                                transRecordDetail.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                agentRebateAmount = agentRebateAmount.add(addTransDetail.getAgentRebateAmount());
                                //QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(String.valueOf(addTransDetail.getAdvertiserId()));
                                XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(addTransDetail.getAgentId(), null, addTransDetail.getAdvertiserId());
                                String agentRebateTypeName = rebateSecondInfo.getRebateType() != null ? CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateType())) : null;
                                CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
                                calculateAgentProfitReqVo.setTransactionAmount(addTransDetail.getAmount().toPlainString());
                                calculateAgentProfitReqVo.setTranType(TransferTypeEnum.REFUND.getType());
                                calculateAgentProfitReqVo.setPublic(ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS));
                                calculateAgentProfitReqVo.setPaymentAmount(addTransDetail.getRebateAmount().toPlainString());
                                calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
                                calculateAgentProfitReqVo.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                calculateAgentProfitReqVo.setRebatePoint(addTransDetail.getRebatePolicy().toPlainString());
                                calculateAgentProfitReqVo.setRebateAfterPolicy(afterPolicy.toPlainString());
                                calculateAgentProfitReqVo.setRebateTypeName(addTransDetail.getRebateTypeName());
                                calculateAgentProfitReqVo.setAgentRebatePoint(rebateSecondInfo.getPublicPolicy().toPlainString());
                                calculateAgentProfitReqVo.setAgentRebateAfterPolicy(rebateSecondInfo.getPublicAfter().toPlainString());
                                calculateAgentProfitReqVo.setAgentRebateTypeName(agentRebateTypeName);
                                BigDecimal profit = this.calculateAgentProfit(calculateAgentProfitReqVo);
                                transRecordDetail.setAgentProfit(profit);
                                agentProfit = agentProfit.add(profit);
                                transRecordDetail.setAgentRebateTypeName(agentRebateTypeName);
                                transRecordDetail.setRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getRebateAfterPolicy()));
                                transRecordDetail.setAgentRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getAgentRebateAfterPolicy()));
                                transRecordDetail.setProfitCoefficient(calculateAgentProfitReqVo.getProfitCoefficient());
                            }
                            detailList.add(transRecordDetail);
                        }
                        secondary.setRebateAmount(rebateAmount);
                        secondary.setAgentRebateAmount(agentRebateAmount);
                        secondary.setAgentProfit(agentProfit);
                        List<CustomerBill> custBillList = new ArrayList<>();
                        for (CustBillReqVo bill : billList) {
                            CustomerBill custBill = new CustomerBill();
                            BeanUtils.copyProperties(bill, custBill);
                            custBillList.add(custBill);
                        }
                        customerBillMapper.insert(custBillList);

                        //释放详细冻结金额
                        if (!CollectionUtil.isEmpty(updateTranDetailList)) {
                            xhsTransRecordDetailNewSecondaryService.updateFrozenAmount(updateTranDetailList);
                        }
                        if (!CollectionUtil.isEmpty(detailList)) {
                            xhsTransRecordDetailNewSecondaryService.insert(detailList);
                        }
                        //执行资金账户加款逻辑
                        customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(secondary.getCustomerReserveId(), secondary.getRebateAmount().abs(), String.valueOf(secondary.getId()), ReserveTranType.REFUND_RESERVE.getCode());
                        //代理商资金账户
                        AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>()
                                .eq(AgentReserveAcct::getAgentId, secondary.getAgentId()).eq(AgentReserveAcct::getDeleted, 1));
                        //执行代理商资金扣款逻辑
                        if (agentReserveAcct != null) {
                            AgentReserveAcct agentAcct = agentReserveAcctCalculateService.incrTotalAmount(agentReserveAcct.getId(), agentRebateAmount, String.valueOf(secondary.getId()), ReserveTranType.REFUND_RESERVE.getCode(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
                            if (agentGroupId != null) {
                                //发送端口备款账户变更通知
                                StringBuilder agentGroupMsg = new StringBuilder("\n");
                                agentGroupMsg.append("【端口备款余额变更通知】").append("\n");
                                agentGroupMsg.append("端口剩余备款：").append(agentAcct.getReserveAmount()).append("\n");

                                SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                                sendTextMsgReqVo.setTextContent(agentGroupMsg.toString());
                                sendTextMsgReqVo.setConversationId(agentGroupId);
                                sendTextMsgReqVo.setIp(clientIp);
                                sendTextMsgReqVo.setGuid(guid);
                                wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                            }
                        } else {
                            log.error("代理商资金账户不存在");
                        }

                        String url = reqVo.getTranVoucher().substring(2, reqVo.getTranVoucher().length() - 2);
                        String resultInclude = url.replace(baseConfig.tosVideoBucketDomain, "");
                        //发送微信消息 截图
                        Result<Map<String, Object>> uploadJsonResult = wechatFeignService.cdnC2cUpload(guid, resultInclude, clientIp);
                        if (uploadJsonResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && uploadJsonResult.getData() != null) {
                            Map<String, Object> uploadJson = uploadJsonResult.getData();
                            wechatFeignService.sendImage(guid, roomConversationId, (String) uploadJson.get("file_id"), (Integer) uploadJson.get("file_size"),
                                    (Integer) uploadJson.get("image_width"), (Integer) uploadJson.get("image_height"), (String) uploadJson.get("aes_key"), (String) uploadJson.get("file_md5"), clientIp, reqVo.getTranVoucher());
                        } else {
                            log.info("微信cdn图片上传失败！");
                        }
                        //发送备款账户变更通知
                        StringBuilder sb = new StringBuilder("\n");
                        sb.append("【资金账户余额变更】").append("\n");
                        sb.append("资金账户名称：").append(customerReserveAcct.getName()).append("\n");
                        sb.append("余额变更为：").append(customerReserveAcct.getActualAvailableAmount()).append("\n");
                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(sb.toString());
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);

                        //删除缓存
                        afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId())));
                    } else {
                        log.error("未查询到缓存中小红书交易单");
                    }
                }
            } else {
                List<Map<String, String>> advList = new ArrayList<>();
                if (secondary.getTranType() == TransferTypeEnum.RECHARGE.getType()) {
                    if (redisUtils.exists(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId()))) {
                        Map<String, Object> transDetailMap = (Map<String, Object>) redisUtils.getObj(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId()));
                        List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                        String guid = (String) transDetailMap.get("guid");
                        String senderName = (String) transDetailMap.get("senderName");
                        String clientIp = (String) transDetailMap.get("ip");
                        String roomConversationId = (String) transDetailMap.get("roomConversationId");
                        String groupName = (String) transDetailMap.get("groupName");
                        String custName = (String) transDetailMap.get("custName");
                        String responsOpenUserId = (String) transDetailMap.get("responsOpenUserId");
                        BigDecimal rebateAmount = BigDecimal.ZERO;
                        for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                            rebateAmount = rebateAmount.add(addTransDetail.getRebateAmount());
                        }
                        Map<String, String> aMap = new HashMap<>();
                        aMap.put("subAdvertiserId", secondary.getTranInAdvId());
                        aMap.put("subAdvertiserName", secondary.getTranInAdvName());
                        advList.add(aMap);
                        //更新冻结金额 = 冻结金额 - 充值金额
                        reserveAcctCalculateService.toFrozen(secondary.getCustomerReserveId(), rebateAmount.negate(), null, null, false);

                        //删除缓存
                        afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId())));

                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(BuildMsgUtil.buildXhsRechargeFailMsg(advList, null));
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);

                        //  发送飞书消息
                        feishuMsgTemplateUtil.sendTransFailMsg(groupName, custName, reqVo.getCorporateId(), responsOpenUserId, reqVo.getReason(), TransferTypeEnum.RECHARGE);
                    }
                } else if (secondary.getTranType() == TransferTypeEnum.REFUND.getType()) {
                    if (redisUtils.exists(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId()))) {
                        Map<String, Object> transDetailMap = (Map<String, Object>) redisUtils.getObj(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId()));
                        List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                        String guid = (String) transDetailMap.get("guid");
                        String senderName = (String) transDetailMap.get("senderName");
                        String clientIp = (String) transDetailMap.get("ip");
                        String roomConversationId = (String) transDetailMap.get("roomConversationId");
                        String groupName = (String) transDetailMap.get("groupName");
                        String custName = (String) transDetailMap.get("custName");
                        String responsOpenUserId = (String) transDetailMap.get("responsOpenUserId");
                        List<UpdateTranDetailFrozenAmountReqVo> updateTranDetailList = new ArrayList<>();
                        for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                            UpdateTranDetailFrozenAmountReqVo updateTranDetail = new UpdateTranDetailFrozenAmountReqVo();
                            updateTranDetail.setId(Long.parseLong(addTransDetail.getTranOutId()));
                            updateTranDetail.setFrozenAmount(BigDecimal.ZERO);
                            updateTranDetailList.add(updateTranDetail);
                        }
                        Map<String, String> aMap = new HashMap<>();
                        aMap.put("subAdvertiserId", secondary.getTranOutAdvId());
                        aMap.put("subAdvertiserName", secondary.getTranOutAdvName());
                        advList.add(aMap);
                        //释放详细冻结金额
                        if (!CollectionUtil.isEmpty(updateTranDetailList)) {
                            xhsTransRecordDetailNewSecondaryService.updateFrozenAmount(updateTranDetailList);
                        }

                        //删除缓存
                        afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId())));

                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(BuildMsgUtil.buildXhsRefundFailMsg(advList, null));
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);

                        //  发送飞书消息
                        feishuMsgTemplateUtil.sendTransFailMsg(groupName, custName, reqVo.getCorporateId(), responsOpenUserId, reqVo.getReason(), TransferTypeEnum.REFUND);
                    } else {
                        log.error("未查询到缓存的小红书交易单");
                    }
                }
            }

            //todo 扣除资金那些操作
            secondary.setTranTime(new Date());
            secondary.setTranStatus(reqVo.getTranStatus());
            secondary.setTranVoucher(reqVo.getTranVoucher());
            secondary.setReason(reqVo.getReason());
            secondary.setUpdateBy(reqVo.getUserId());
            secondary.setUpdateTime(new Date());
            boolean updated = baseMapper.updateById(secondary) > 0;
            if (!updated) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单状态更新失败");
            }
            if (updated) {
                afterCommit(() -> refreshTransactionCards(secondary.getBatchId(), reqVo.getCorporateId(), secondary.getTranType()));
            }
            return updated;
        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新小红书二代订单交易异常：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        } finally {
            if(locked) {
                redissonClientTemplate.unlock(lockKey);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchChangStatus(ChangeSecondaryRecordStatusReqVo reqVo) {
        String lockKey = String.format(RedisKeyConstant.XHS_BATCH_CHANGE_STATUS_LOCK_KEY, reqVo.getId());
        boolean locked =false;
        // 用于记录所有已获取的记录级锁
        List<String> acquiredLockKeys = new ArrayList<>();
        try {
            locked = redissonClientTemplate.tryLock(lockKey, java.util.concurrent.TimeUnit.SECONDS, 0, 10);
            if (!locked) {
                log.warn("操作频繁，请稍后再试，id:{}", reqVo.getId());
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作频繁，请稍后再试");
            }
            if (!Objects.equals(reqVo.getTranStatus(), TransferStatusEnum.SUCCESS.getStatus())
                    && !Objects.equals(reqVo.getTranStatus(), TransferStatusEnum.FAIL.getStatus())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易状态只能为成功或失败");
            }
            if (!redisUtils.exists(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, reqVo.getId()))) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "批次明细缓存不存在");
            }
            if (redisUtils.exists(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, reqVo.getId()))) {
                Map<String, Object> transRecordMap = (Map<String, Object>) redisUtils.getObj(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, reqVo.getId()));
                int tranType = (int) transRecordMap.get("tranType");
                if (tranType != TransferTypeEnum.RECHARGE.getType() && tranType != TransferTypeEnum.REFUND.getType()) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "不支持的交易类型");
                }
                Map<String, Object> batchMap = (Map<String, Object>) transRecordMap.get("batchMap");
                if (CollectionUtils.isEmpty(batchMap)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "批次没有可处理订单，请刷新卡片");
                }
                Integer expectedStatus = transRecordMap.get("expectedTranStatus") instanceof Number
                        ? ((Number) transRecordMap.get("expectedTranStatus")).intValue() : null;
                String operationOriginalBatchId = (String) transRecordMap.get("originalBatchId");
                String guid = (String) transRecordMap.get("guid");
                String senderName = (String) transRecordMap.get("senderName");
                String clientIp = (String) transRecordMap.get("ip");
                String roomConversationId = (String) transRecordMap.get("roomConversationId");
                String groupName = (String) transRecordMap.get("groupName");
                String custName = (String) transRecordMap.get("custName");
                String responsOpenUserId = (String) transRecordMap.get("responsOpenUserId");
                String businessType = (String) transRecordMap.get("businessType");
                String agentGroupId = (String) transRecordMap.get("agentGroupId");
                List<String> transRecordIdList = new ArrayList<>();
                batchMap.forEach((k, v) -> {
                    transRecordIdList.add(k);
                });
                // 对所有记录ID排序后统一加锁，避免死锁，确保与changStatus使用相同锁key互斥
                List<String> sortedIds = new ArrayList<>(batchMap.keySet());
                Collections.sort(sortedIds);
                for (String recordId : sortedIds) {
                    String entityKey = String.format(RedisKeyConstant.XHS_CHANGE_STATUS_LOCK_KEY, recordId);
                    boolean entityLocked = redissonClientTemplate.tryLock(entityKey, java.util.concurrent.TimeUnit.SECONDS, 0, 5);
                    if (!entityLocked) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单已在处理中，id:" + recordId);
                    }
                    acquiredLockKeys.add(entityKey);
                }

                // 必须在取得全部记录锁后重新读取状态；否则单笔操作可能在首次查询和加锁之间完成，
                // 批量失败分支会用旧对象覆盖已经成功的终态。
                List<XhsTransRecordNewSecondary> xhsTransRecords = sortedIds.stream()
                        .map(recordId -> baseMapper.selectForUpdate(Long.valueOf(recordId))).filter(Objects::nonNull).collect(Collectors.toList());
                Map<Long, XhsTransRecordNewSecondary> xhsTransRecordMap = CollectionUtils.isEmpty(xhsTransRecords) ?
                        Collections.EMPTY_MAP : xhsTransRecords.stream().collect(Collectors.toMap(XhsTransRecordNewSecondary::getId, v -> v));
                if (expectedStatus == null && !xhsTransRecords.isEmpty()) {
                    expectedStatus = xhsTransRecords.get(0).getTranStatus();
                }
                if ((!Objects.equals(expectedStatus, TransferStatusEnum.WAIT.getStatus())
                        && !Objects.equals(expectedStatus, TransferStatusEnum.WARN_WAIT.getStatus()))
                        || (Objects.equals(expectedStatus, TransferStatusEnum.WARN_WAIT.getStatus())
                        && (tranType != TransferTypeEnum.RECHARGE.getType()
                        || !Objects.equals(reqVo.getTranStatus(), TransferStatusEnum.FAIL.getStatus())))) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "预警订单请先继续交易，请刷新卡片");
                }
                for (String recordId : sortedIds) {
                    XhsTransRecordNewSecondary secondary = xhsTransRecordMap.get(Long.parseLong(recordId));
                    if (secondary == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不存在，id:" + recordId);
                    }
                    validateOrderCorporate(secondary, reqVo.getCorporateId());
                    if (!Objects.equals(secondary.getTranType(), tranType)
                            || (StringUtils.isNotBlank(operationOriginalBatchId) && !operationOriginalBatchId.equals(secondary.getBatchId()))) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单与当前交易批次不匹配，id:" + recordId);
                    }
                    if (!Objects.equals(secondary.getTranStatus(), expectedStatus)) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单状态已变更，请刷新卡片，id:" + recordId);
                    }
                    validateExecutionDetails((Map<String, Object>) batchMap.get(recordId), reqVo.getTranStatus());
                }
                if (reqVo.getTranStatus().equals(TransferStatusEnum.SUCCESS.getStatus())) {
                    if (tranType == TransferTypeEnum.RECHARGE.getType()) {
                        List<XhsTransRecordDetailNewSecondary> detailList = new ArrayList<>();
                        List<CustomerBill> custBillList = new ArrayList<>();
                        List<XhsTransRecordNewSecondary> updateTransRecordList = new ArrayList<>();
                        CustomerReserveAcct customerReserveAcct = null;
                        for (Map.Entry<String, Object> entry : batchMap.entrySet()) {
                            String id = entry.getKey();
                            Map<String, Object> transDetailMap = (Map<String, Object>) entry.getValue();

                            XhsTransRecordNewSecondary secondary = xhsTransRecordMap.get(Long.parseLong(id));
                            if (secondary == null || secondary.getTranStatus() != 0) {
                                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不存在或状态异常，id:" + id);
                            }
                            if (secondary.getTranStatus() != TransferStatusEnum.WAIT.getStatus()) {
                                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单已处理");
                            }
                            CustomerReserveAcct recordCustomerReserveAcct = customerReserveAcctService.getById(secondary.getCustomerReserveId());
                            if (recordCustomerReserveAcct == null) {
                                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
                            }
                            List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                            List<CustBillReqVo> billList = (List<CustBillReqVo>) transDetailMap.get("transBill");
                            BigDecimal rebateAmount = new BigDecimal("0");
                            BigDecimal agentRebateAmount = BigDecimal.ZERO;
                            BigDecimal agentProfit = BigDecimal.ZERO;
                            for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                                XhsTransRecordDetailNewSecondary transRecordDetail = new XhsTransRecordDetailNewSecondary();
                                BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                                if (addTransDetail.getTranOutId() != null) {
                                    transRecordDetail.setTranOutId(Long.parseLong(addTransDetail.getTranOutId()));
                                }
                                if (addTransDetail.getTranId() != null) {
                                    transRecordDetail.setTranId(Long.parseLong(addTransDetail.getTranId()));
                                }
                                if (addTransDetail.getAgentRebatePolicy() != null) {
                                    transRecordDetail.setAgentRebatePolicy(addTransDetail.getAgentRebatePolicy());
                                }

                                transRecordDetail.setTranTime(new Date());
                                rebateAmount = rebateAmount.add(addTransDetail.getRebateAmount());
                                //获取利润系数
                                BigDecimal profitCoefficient = this.getProfitCoefficient(addTransDetail.getCustomerReserveId());
                                if (addTransDetail.getAgentRebateAmount() != null) {
                                    transRecordDetail.setAgentRebateTypeName(addTransDetail.getAgentRebateTypeName());
                                    agentRebateAmount = agentRebateAmount.add(addTransDetail.getAgentRebateAmount());
                                    transRecordDetail.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                    QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(String.valueOf(addTransDetail.getAdvertiserId()));
                                    XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(queryAdvAcctRespVo.getAgentId(), null, queryAdvAcctRespVo.getAdvertiserId());
                                    String agentRebateTypeName = rebateSecondInfo.getRebateType() != null ? CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateType())) : null;
                                    CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
                                    calculateAgentProfitReqVo.setTransactionAmount(addTransDetail.getAmount().toPlainString());
                                    calculateAgentProfitReqVo.setTranType(addTransDetail.getTranType());
                                    calculateAgentProfitReqVo.setPublic(ObjectUtil.equal(recordCustomerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS));
                                    calculateAgentProfitReqVo.setPaymentAmount(addTransDetail.getRebateAmount().toPlainString());
                                    calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
                                    calculateAgentProfitReqVo.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                    calculateAgentProfitReqVo.setRebatePoint(addTransDetail.getRebatePolicy().toPlainString());
                                    calculateAgentProfitReqVo.setRebateAfterPolicy(addTransDetail.getAfterPolicy().toPlainString());
                                    calculateAgentProfitReqVo.setRebateTypeName(addTransDetail.getRebateTypeName());
                                    calculateAgentProfitReqVo.setAgentRebatePoint(rebateSecondInfo.getPublicPolicy().toPlainString());
                                    calculateAgentProfitReqVo.setAgentRebateAfterPolicy(rebateSecondInfo.getPublicAfter().toPlainString());
                                    calculateAgentProfitReqVo.setAgentRebateTypeName(agentRebateTypeName);
                                    BigDecimal profit = this.calculateAgentProfit(calculateAgentProfitReqVo);
                                    transRecordDetail.setAgentProfit(profit);
                                    agentProfit = agentProfit.add(profit);
                                    transRecordDetail.setAgentRebateTypeName(agentRebateTypeName);
                                    transRecordDetail.setRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getRebateAfterPolicy()));
                                    transRecordDetail.setAgentRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getAgentRebateAfterPolicy()));
                                    transRecordDetail.setProfitCoefficient(calculateAgentProfitReqVo.getProfitCoefficient());
                                }
                                detailList.add(transRecordDetail);
                            }
                            secondary.setTranTime(new Date());
                            secondary.setRebateAmount(rebateAmount);
                            secondary.setAgentRebateAmount(agentRebateAmount);
                            secondary.setAgentProfit(agentProfit);
                            for (CustBillReqVo bill : billList) {
                                CustomerBill custBill = new CustomerBill();
                                BeanUtils.copyProperties(bill, custBill);
                                custBillList.add(custBill);
                            }
                            //执行资金账户扣款逻辑
                            customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(secondary.getCustomerReserveId(), secondary.getRebateAmount().abs(), String.valueOf(secondary.getId()), ReserveTranType.ADV_RECHARGE.getCode(), true);
                            //代理商资金账户
                            AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>()
                                    .eq(AgentReserveAcct::getAgentId, secondary.getAgentId()).eq(AgentReserveAcct::getDeleted, 1));
                            //执行代理商资金扣款逻辑
                            if (agentReserveAcct != null) {
                                AgentReserveAcct agentAcct = agentReserveAcctCalculateService.reduceTotalAmount(agentReserveAcct.getId(), agentRebateAmount, String.valueOf(secondary.getId()), ReserveTranType.ADV_RECHARGE.getCode(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
                                if (agentGroupId != null) {
                                    StringBuilder agentGroupMsg = new StringBuilder("\n");
                                    agentGroupMsg.append("【端口备款余额变更通知】").append("\n");
                                    //发送端口备款账户变更通知
                                    agentGroupMsg.append("端口剩余备款：").append(agentAcct.getReserveAmount()).append("\n");

                                    SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                                    sendTextMsgReqVo.setTextContent(agentGroupMsg.toString());
                                    sendTextMsgReqVo.setConversationId(agentGroupId);
                                    sendTextMsgReqVo.setIp(clientIp);
                                    sendTextMsgReqVo.setGuid(guid);
                                    wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                                }
                            } else {
                                log.error("代理商资金账户不存在");
                            }
                            secondary.setTranStatus(reqVo.getTranStatus());
                            secondary.setTranVoucher(reqVo.getTranVoucher());
                            secondary.setReason(reqVo.getReason());
                            secondary.setUpdateBy(reqVo.getUserId());
                            updateTransRecordList.add(secondary);

                            //删除缓存
                            afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId())));
                        }
                        customerBillMapper.insert(custBillList);
                        xhsTransRecordDetailNewSecondaryService.insert(detailList);
                        baseMapper.batchUpdate(updateTransRecordList);

                        String url = reqVo.getTranVoucher().substring(2, reqVo.getTranVoucher().length() - 2);
                        String resultInclude = url.replace(baseConfig.tosVideoBucketDomain, "");
                        //发送微信消息 截图
                        Result<Map<String, Object>> uploadJsonResult = wechatFeignService.cdnC2cUpload(guid, resultInclude, clientIp);
                        if (uploadJsonResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && uploadJsonResult.getData() != null) {
                            Map<String, Object> uploadJson = uploadJsonResult.getData();
                            wechatFeignService.sendImage(guid, roomConversationId, (String) uploadJson.get("file_id"), (Integer) uploadJson.get("file_size"),
                                    (Integer) uploadJson.get("image_width"), (Integer) uploadJson.get("image_height"), (String) uploadJson.get("aes_key"), (String) uploadJson.get("file_md5"), clientIp, reqVo.getTranVoucher());
                        } else {
                            log.info("微信cdn图片上传失败！");
                        }
                        //发送备款账户变更通知
                        StringBuilder sb = new StringBuilder("\n");
                        sb.append("【资金账户余额变更】").append("\n");
                        sb.append("资金账户名称：").append(customerReserveAcct.getName()).append("\n");
                        sb.append("余额变更为：").append(customerReserveAcct.getActualAvailableAmount()).append("\n");

                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(sb.toString());
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                    } else if (tranType == TransferTypeEnum.REFUND.getType()) {
                        List<XhsTransRecordDetailNewSecondary> detailList = new ArrayList<>();
                        List<CustomerBill> custBillList = new ArrayList<>();
                        List<XhsTransRecordNewSecondary> updateTransRecordList = new ArrayList<>();
                        CustomerReserveAcct customerReserveAcct = null;
                        List<UpdateTranDetailFrozenAmountReqVo> updateTranDetailList = new ArrayList<>();
                        for (Map.Entry<String, Object> entry : batchMap.entrySet()) {
                            String id = entry.getKey();
                            Map<String, Object> transDetailMap = (Map<String, Object>) entry.getValue();
                            XhsTransRecordNewSecondary secondary = xhsTransRecordMap.get(Long.parseLong(id));
                            if (secondary == null || secondary.getTranStatus() != 0) {
                                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不存在或状态异常，id:" + id);
                            }
                            if (secondary.getTranStatus() != TransferStatusEnum.WAIT.getStatus()) {
                                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "存在已处理的订单");
                            }
                            CustomerReserveAcct recordCustomerReserveAcct = customerReserveAcctService.getById(secondary.getCustomerReserveId());
                            if (recordCustomerReserveAcct == null) {
                                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
                            }
                            List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                            List<CustBillReqVo> billList = (List<CustBillReqVo>) transDetailMap.get("transBill");
                            BigDecimal rebateAmount = new BigDecimal("0");
                            BigDecimal agentRebateAmount = BigDecimal.ZERO;
                            BigDecimal agentProfit = BigDecimal.ZERO;
                            for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                                XhsTransRecordDetailNewSecondary transRecordDetail = new XhsTransRecordDetailNewSecondary();
                                BeanUtils.copyProperties(addTransDetail, transRecordDetail);
                                if (addTransDetail.getTranOutId() != null) {
                                    transRecordDetail.setTranOutId(Long.parseLong(addTransDetail.getTranOutId()));
                                }
                                if (addTransDetail.getTranId() != null) {
                                    transRecordDetail.setTranId(Long.parseLong(addTransDetail.getTranId()));
                                }
                                if (addTransDetail.getAgentRebatePolicy() != null) {
                                    transRecordDetail.setAgentRebatePolicy(addTransDetail.getAgentRebatePolicy());
                                }
                                transRecordDetail.setTranTime(new Date());
                                rebateAmount = rebateAmount.add(transRecordDetail.getRebateAmount());
                                if (addTransDetail.getTranOutId() != null) {
                                    UpdateTranDetailFrozenAmountReqVo updateTranDetail = new UpdateTranDetailFrozenAmountReqVo();
                                    updateTranDetail.setId(Long.parseLong(addTransDetail.getTranOutId()));
                                    updateTranDetail.setFrozenAmount(BigDecimal.ZERO);
                                    updateTranDetailList.add(updateTranDetail);
                                }
                                //查询查询广告账户后返
                                XhsRebateInfo advRebateInfo = this.queryAcctHistoryRebate(addTransDetail.getAdvertiserId(), DateUtils.strToDateTime(addTransDetail.getTranTime(), DateUtils.DATETIME_FORMAT));
                                //获取利润系数
                                BigDecimal profitCoefficient = this.getProfitCoefficient(addTransDetail.getCustomerReserveId());
                                BigDecimal afterPolicy = BigDecimal.ZERO;
                                if (advRebateInfo != null) {
                                    if (businessType.equals("BUSINESS_TO_BUSINESS")) {
                                        afterPolicy = advRebateInfo.getPublicAfter();
                                    } else {
                                        afterPolicy = advRebateInfo.getPrivateAfter();
                                    }
                                }
                                if (addTransDetail.getAgentRebateAmount() != null) {
                                    transRecordDetail.setAgentRebateTypeName(addTransDetail.getAgentRebateTypeName());
                                    transRecordDetail.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                    agentRebateAmount = agentRebateAmount.add(addTransDetail.getAgentRebateAmount());
                                    QueryAdvAcctRespVo queryAdvAcctRespVo = this.queryByAdvertiserId(String.valueOf(addTransDetail.getAdvertiserId()));
                                    XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(queryAdvAcctRespVo.getAgentId(), null, queryAdvAcctRespVo.getAdvertiserId());
                                    String agentRebateTypeName = rebateSecondInfo.getRebateType() != null ? CommonConstants.REBATE_TYPE_MAP.get(Long.valueOf(rebateSecondInfo.getRebateType())) : null;
                                    CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
                                    calculateAgentProfitReqVo.setTransactionAmount(addTransDetail.getAmount().toPlainString());
                                    calculateAgentProfitReqVo.setTranType(addTransDetail.getTranType());
                                    calculateAgentProfitReqVo.setPublic(ObjectUtil.equal(recordCustomerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS));
                                    calculateAgentProfitReqVo.setPaymentAmount(addTransDetail.getRebateAmount().toPlainString());
                                    calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
                                    calculateAgentProfitReqVo.setAgentRebateAmount(addTransDetail.getAgentRebateAmount());
                                    calculateAgentProfitReqVo.setRebatePoint(addTransDetail.getRebatePolicy().toPlainString());
                                    calculateAgentProfitReqVo.setRebateAfterPolicy(afterPolicy.toPlainString());
                                    calculateAgentProfitReqVo.setRebateTypeName(addTransDetail.getRebateTypeName());
                                    calculateAgentProfitReqVo.setAgentRebatePoint(rebateSecondInfo.getPublicPolicy().toPlainString());
                                    calculateAgentProfitReqVo.setAgentRebateAfterPolicy(rebateSecondInfo.getPublicAfter().toPlainString());
                                    calculateAgentProfitReqVo.setAgentRebateTypeName(agentRebateTypeName);
                                    BigDecimal profit = this.calculateAgentProfit(calculateAgentProfitReqVo);
                                    transRecordDetail.setAgentProfit(profit);
                                    agentProfit = agentProfit.add(profit);
                                    transRecordDetail.setAgentRebateTypeName(agentRebateTypeName);
                                    transRecordDetail.setRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getRebateAfterPolicy()));
                                    transRecordDetail.setAgentRebateAfterPolicy(new BigDecimal(calculateAgentProfitReqVo.getAgentRebateAfterPolicy()));
                                    transRecordDetail.setProfitCoefficient(calculateAgentProfitReqVo.getProfitCoefficient());
                                }
                                detailList.add(transRecordDetail);
                            }
                            secondary.setTranTime(new Date());
                            secondary.setRebateAmount(rebateAmount);
                            secondary.setAgentRebateAmount(agentRebateAmount);
                            secondary.setAgentProfit(agentProfit);
                            for (CustBillReqVo bill : billList) {
                                CustomerBill custBill = new CustomerBill();
                                BeanUtils.copyProperties(bill, custBill);
                                custBillList.add(custBill);
                            }
                            customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(secondary.getCustomerReserveId(), secondary.getRebateAmount().abs(), String.valueOf(secondary.getId()), ReserveTranType.REFUND_RESERVE.getCode());
                            //代理商资金账户
                            AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>()
                                    .eq(AgentReserveAcct::getAgentId, secondary.getAgentId()).eq(AgentReserveAcct::getDeleted, 1));
                            //执行代理商资金扣款逻辑
                            if (agentReserveAcct != null) {
                                AgentReserveAcct agentAcct = agentReserveAcctCalculateService.incrTotalAmount(agentReserveAcct.getId(), agentRebateAmount, String.valueOf(secondary.getId()), ReserveTranType.REFUND_RESERVE.getCode(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
                                if (agentGroupId != null) {
                                    StringBuilder agentGroupMsg = new StringBuilder("\n");
                                    agentGroupMsg.append("【端口备款余额变更通知】").append("\n");
                                    //发送端口备款账户变更通知
                                    agentGroupMsg.append("端口剩余备款：").append(agentAcct.getReserveAmount()).append("\n");

                                    SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                                    sendTextMsgReqVo.setTextContent(agentGroupMsg.toString());
                                    sendTextMsgReqVo.setConversationId(agentGroupId);
                                    sendTextMsgReqVo.setIp(clientIp);
                                    sendTextMsgReqVo.setGuid(guid);
                                    wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                                }
                            } else {
                                log.error("代理商资金账户不存在");
                            }
                            secondary.setTranStatus(reqVo.getTranStatus());
                            secondary.setTranVoucher(reqVo.getTranVoucher());
                            secondary.setReason(reqVo.getReason());
                            secondary.setUpdateBy(reqVo.getUserId());
                            updateTransRecordList.add(secondary);
                        }

                        customerBillMapper.insert(custBillList);
                        //释放详细冻结金额
                        if (!CollectionUtil.isEmpty(updateTranDetailList)) {
                            xhsTransRecordDetailNewSecondaryService.updateFrozenAmount(updateTranDetailList);
                        }
                        xhsTransRecordDetailNewSecondaryService.insert(detailList);
                        baseMapper.batchUpdate(updateTransRecordList);
                        for (XhsTransRecordNewSecondary completed : updateTransRecordList) {
                            afterCommit(() -> redisUtils.delete(String.format(
                                    RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, completed.getId())));
                        }

                        String url = reqVo.getTranVoucher().substring(2, reqVo.getTranVoucher().length() - 2);
                        String resultInclude = url.replace(baseConfig.tosVideoBucketDomain, "");
                        //发送微信消息 截图
                        Result<Map<String, Object>> uploadJsonResult = wechatFeignService.cdnC2cUpload(guid, resultInclude, clientIp);
                        if (uploadJsonResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && uploadJsonResult.getData() != null) {
                            Map<String, Object> uploadJson = uploadJsonResult.getData();
                            wechatFeignService.sendImage(guid, roomConversationId, (String) uploadJson.get("file_id"), (Integer) uploadJson.get("file_size"),
                                    (Integer) uploadJson.get("image_width"), (Integer) uploadJson.get("image_height"), (String) uploadJson.get("aes_key"), (String) uploadJson.get("file_md5"), clientIp, reqVo.getTranVoucher());
                        } else {
                            log.info("微信cdn图片上传失败！");
                        }
                        //发送备款账户变更通知
                        StringBuilder sb = new StringBuilder("\n");
                        sb.append("【资金账户余额变更】").append("\n");
                        sb.append("资金账户名称：").append(customerReserveAcct.getName()).append("\n");
                        sb.append("余额变更为：").append(customerReserveAcct.getActualAvailableAmount()).append("\n");

                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(sb.toString());
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                    }
                } else {
                    if (tranType == TransferTypeEnum.RECHARGE.getType()) {
                        List<Map<String, String>> advList = new ArrayList<>();
                        List<XhsTransRecordNewSecondary> updateTransRecordList = new ArrayList<>();
                        for (Map.Entry<String, Object> entry : batchMap.entrySet()) {
                            String id = entry.getKey();
                            Map<String, Object> transDetailMap = (Map<String, Object>) entry.getValue();
                            XhsTransRecordNewSecondary secondary = xhsTransRecordMap.get(Long.parseLong(id));

                            List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                            BigDecimal rebateAmount = BigDecimal.ZERO;
                            for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                                rebateAmount = rebateAmount.add(addTransDetail.getRebateAmount());
                            }
                            Map<String, String> aMap = new HashMap<>();
                            aMap.put("subAdvertiserId", secondary.getTranInAdvId());
                            aMap.put("subAdvertiserName", secondary.getTranInAdvName());
                            advList.add(aMap);
                            //更新冻结金额 = 冻结金额 - 充值金额
                            reserveAcctCalculateService.toFrozen(secondary.getCustomerReserveId(), rebateAmount.negate(), null, null, false);

                            //删除缓存
                            afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, secondary.getId())));
                            secondary.setTranTime(new Date());
                            secondary.setTranStatus(reqVo.getTranStatus());
                            secondary.setTranVoucher(reqVo.getTranVoucher());
                            secondary.setReason(reqVo.getReason());
                            secondary.setUpdateBy(reqVo.getUserId());
                            updateTransRecordList.add(secondary);
                        }
                        baseMapper.batchUpdate(updateTransRecordList);

                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(BuildMsgUtil.buildXhsRechargeFailMsg(advList, null));
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);
                        //  发送飞书消息
                        feishuMsgTemplateUtil.sendTransFailMsg(groupName, custName, reqVo.getCorporateId(), responsOpenUserId, reqVo.getReason(), TransferTypeEnum.RECHARGE);

                    } else if (tranType == TransferTypeEnum.REFUND.getType()) {
                        List<Map<String, String>> advList = new ArrayList<>();
                        List<UpdateTranDetailFrozenAmountReqVo> updateTranDetailList = new ArrayList<>();
                        List<XhsTransRecordNewSecondary> updateTransRecordList = new ArrayList<>();
                        for (Map.Entry<String, Object> entry : batchMap.entrySet()) {
                            String id = entry.getKey();
                            Map<String, Object> transDetailMap = (Map<String, Object>) entry.getValue();
                            XhsTransRecordNewSecondary secondary = xhsTransRecordMap.get(Long.parseLong(id));
                            List<AddXhsTransRecordDetailReqVo> tranDetailList = (List<AddXhsTransRecordDetailReqVo>) transDetailMap.get("transDetail");
                            for (AddXhsTransRecordDetailReqVo addTransDetail : tranDetailList) {
                                UpdateTranDetailFrozenAmountReqVo updateTranDetail = new UpdateTranDetailFrozenAmountReqVo();
                                updateTranDetail.setId(Long.parseLong(addTransDetail.getTranOutId()));
                                updateTranDetail.setFrozenAmount(BigDecimal.ZERO);
                                updateTranDetailList.add(updateTranDetail);
                            }
                            secondary.setTranTime(new Date());
                            secondary.setTranStatus(reqVo.getTranStatus());
                            secondary.setTranVoucher(reqVo.getTranVoucher());
                            secondary.setReason(reqVo.getReason());
                            secondary.setUpdateBy(reqVo.getUserId());

                            Map<String, String> aMap = new HashMap<>();
                            aMap.put("subAdvertiserId", secondary.getTranOutAdvId());
                            aMap.put("subAdvertiserName", secondary.getTranOutAdvName());
                            advList.add(aMap);
                            updateTransRecordList.add(secondary);
                            //删除缓存
                            afterCommit(() -> redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_REFUND_TRANS_DETAIL_KEY, secondary.getId())));
                        }


                        baseMapper.batchUpdate(updateTransRecordList);
                        //释放详细冻结金额
                        if (!CollectionUtil.isEmpty(updateTranDetailList)) {
                            xhsTransRecordDetailNewSecondaryService.updateFrozenAmount(updateTranDetailList);
                        }
                        SendTextMsgReqVo sendTextMsgReqVo =new SendTextMsgReqVo();
                        sendTextMsgReqVo.setTextContent(BuildMsgUtil.buildXhsRefundFailMsg(advList, null));
                        sendTextMsgReqVo.setConversationId(roomConversationId);
                        sendTextMsgReqVo.setIp(clientIp);
                        sendTextMsgReqVo.setGuid(guid);
                        sendTextMsgReqVo.setSenderName(senderName);
                        wechatFeignService.sendTextMsg(sendTextMsgReqVo);

                        //  发送飞书消息
                        feishuMsgTemplateUtil.sendTransFailMsg(groupName, custName, reqVo.getCorporateId(), responsOpenUserId, reqVo.getReason(), TransferTypeEnum.REFUND);

                    }
                }
                Set<String> originalBatchIds = xhsTransRecordMap.values().stream()
                        .map(XhsTransRecordNewSecondary::getBatchId).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
                for (String originalBatchId : originalBatchIds) {
                    afterCommit(() -> refreshTransactionCards(originalBatchId, reqVo.getCorporateId(), tranType));
                }
            }
            return true;
        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("继续交易更新卡片消息异常，异常信息：{}", ExceptionUtils.getStackTrace(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        } finally {
            // 4. 统一释放所有记录级锁
            for (String acquiredKey : acquiredLockKeys) {
                redissonClientTemplate.unlock(acquiredKey);
            }
            if(locked) {
                redissonClientTemplate.unlock(lockKey);
            }
        }
    }


    /** 单笔放行不重复冻结或记账，最终成功/失败仍使用原有处理链路。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateSingleCardMessage(String id, Long corporateId, String userId) {
        String lockKey = String.format(RedisKeyConstant.XHS_CHANGE_STATUS_LOCK_KEY, id);
        if (!redissonClientTemplate.tryLock(lockKey, java.util.concurrent.TimeUnit.SECONDS, 0, 10)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单正在处理中，请稍后再试");
        }
        try {
            XhsTransRecordNewSecondary secondary = baseMapper.selectForUpdate(Long.parseLong(id));
            if (secondary == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不存在");
            }
            validateOrderCorporate(secondary, corporateId);
            String confirmKey = String.format(RedisKeyConstant.XHS_SECONDARY_SINGLE_CONFIRM_MSG_KEY, id);
            Map<String, Object> context = (Map<String, Object>) redisUtils.getObj(confirmKey);
            if (context == null || !String.valueOf(corporateId).equals(String.valueOf(context.get("corporateId")))
                    || !String.valueOf(id).equals(String.valueOf(context.get("id")))) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "单笔确认缓存不存在或已失效，请联系管理员核对");
            }
            if (!Objects.equals(secondary.getTranType(), TransferTypeEnum.RECHARGE.getType())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "仅支持充值预警订单继续交易");
            }
            if (Objects.equals(secondary.getTranStatus(), TransferStatusEnum.WAIT.getStatus())
                    && Boolean.TRUE.equals(context.get("continued"))) {
                afterCommit(() -> cardSyncService.requestRefresh(secondary.getBatchId(), corporateId));
                return true;
            }
            if (!Objects.equals(secondary.getTranStatus(), TransferStatusEnum.WARN_WAIT.getStatus())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不是预警待处理状态，请刷新后重试");
            }
            List<Map<String, Object>> records = (List<Map<String, Object>>) context.get("transRecordArray");
            if (records == null || records.size() != 1 || !String.valueOf(id).equals(String.valueOf(records.get(0).get("id")))) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "单笔确认明细异常");
            }
            Map<String, Object> detail = (Map<String, Object>) redisUtils.getObj(
                    String.format(RedisKeyConstant.XHS_SECONDARY_RECHARGE_TRANS_DETAIL_KEY, id));
            if (detail == null || detail.get("transDetail") == null || detail.get("transBill") == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单明细缓存不存在，请联系管理员核对冻结金额");
            }
            // 复用飞书已有批量按钮页面，但该缓存仅包含当前订单，不使用原批次的明细。
            Map<String, Object> singleBatch = new HashMap<>(detail);
            singleBatch.put("tranType", TransferTypeEnum.RECHARGE.getType());
            singleBatch.put("singleOrderId", String.valueOf(id));
            singleBatch.put("originalBatchId", secondary.getBatchId());
            singleBatch.put("expectedTranStatus", TransferStatusEnum.WAIT.getStatus());
            singleBatch.put("batchMap", Collections.singletonMap(String.valueOf(id), detail));
            cacheRequired(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, id), singleBatch);

            if (!Boolean.TRUE.equals(context.get("confirmationCardSent"))) {
                String token = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                List<MessageGroupInfoRespVo> groups = messageGroupInfoService.getByMsgType(corporateId, "二代交易提醒");
                if (StringUtils.isBlank(token) || CollectionUtils.isEmpty(groups)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "飞书Token或二代交易提醒群未配置");
                }
                String domain = (String) context.get("agentDomain");
                if (StringUtils.isBlank(domain)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商域名未配置");
                }
                String prefix = "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=";
                Result<Boolean> sent = feiShuImFeignService.sendInteractiveTextAndTwoButtonMessage(
                        corporateId, token, groups.get(0).getGroupId(), "有一笔交易订单待确认", buildConfirmCardContent(context),
                        "交易失败", prefix + URLEncoder.encode(domain + "/#/transerror/" + id + "?platform=xhs", StandardCharsets.UTF_8),
                        "交易成功", prefix + URLEncoder.encode(domain + "/#/transuccess/" + id + "?platform=xhs", StandardCharsets.UTF_8),
                        true, String.valueOf(id), true);
                requireNotificationSuccess(sent, "飞书确认卡片发送失败，请稍后重试");
                context.put("confirmationCardSent", true);
                cacheRequired(confirmKey, context);
            }
            if (!Boolean.TRUE.equals(context.get("agentMessageSent")) && StringUtils.isNotBlank((String) context.get("agentGroupId"))) {
                SendTextMsgReqVo message = new SendTextMsgReqVo();
                message.setTextContent((String) context.get("agentWxMsg"));
                message.setConversationId((String) context.get("agentGroupId"));
                message.setGuid((String) context.get("guid"));
                message.setIp((String) context.get("clientIp"));
                requireNotificationSuccess(wechatFeignService.sendTextMsg(message), "代理商消息发送失败，请稍后重试");
                context.put("agentMessageSent", true);
                cacheRequired(confirmKey, context);
            }
            int updated = baseMapper.update(null, new LambdaUpdateWrapper<XhsTransRecordNewSecondary>()
                    .eq(XhsTransRecordNewSecondary::getId, id)
                    .eq(XhsTransRecordNewSecondary::getTranStatus, TransferStatusEnum.WARN_WAIT.getStatus())
                    .set(XhsTransRecordNewSecondary::getTranStatus, TransferStatusEnum.WAIT.getStatus())
                    .set(XhsTransRecordNewSecondary::getUpdateBy, userId).set(XhsTransRecordNewSecondary::getUpdateTime, new Date()));
            if (updated != 1) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单状态已变更，请刷新后重试");
            }
            context.put("continued", true);
            cacheRequired(confirmKey, context);
            afterCommit(() -> cardSyncService.requestRefresh(secondary.getBatchId(), corporateId));
            return true;
        } finally {
            redissonClientTemplate.unlock(lockKey);
        }
    }

    private void validateExecutionDetails(Map<String, Object> details, Integer targetStatus) {
        if (details == null || !(details.get("transDetail") instanceof List)
                || ((List<?>) details.get("transDetail")).isEmpty()
                || (Objects.equals(targetStatus, TransferStatusEnum.SUCCESS.getStatus())
                && (!(details.get("transBill") instanceof List) || ((List<?>) details.get("transBill")).isEmpty()))) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单明细缓存不存在或不完整，请联系管理员核对冻结金额");
        }
    }

    private void cacheRequired(String key, Object value) {
        if (!"OK".equals(redisUtils.setObj(key, value))) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易上下文保存失败，请稍后重试");
        }
    }

    private void markWarningsWaiting(List<Long> ids) {
        if (ids.isEmpty()) { return; }
        int updated = baseMapper.update(null, new LambdaUpdateWrapper<XhsTransRecordNewSecondary>()
                .in(XhsTransRecordNewSecondary::getId, ids)
                .eq(XhsTransRecordNewSecondary::getTranStatus, TransferStatusEnum.WARN_WAIT.getStatus())
                .set(XhsTransRecordNewSecondary::getTranStatus, TransferStatusEnum.WAIT.getStatus())
                .set(XhsTransRecordNewSecondary::getUpdateTime, new Date()));
        if (updated != ids.size()) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单状态已变更，请刷新后重试");
        }
    }

    private void validateOrderCorporate(XhsTransRecordNewSecondary order, Long corporateId) {
        AgentInfo agent = agentInfoMapper.selectById(order.getAgentId());
        if (corporateId == null || agent == null || !corporateId.equals(agent.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不属于当前公司");
        }
    }

    private void requireNotificationSuccess(Result<Boolean> result, String error) {
        if (result == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(result.getCode()) || !Boolean.TRUE.equals(result.getData())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), error);
        }
    }

    private String buildConfirmCardContent(Map<String, Object> context) {
        StringBuilder text = new StringBuilder("交易类型：充值\n所属平台：小红书\n所属代理商：")
                .append(context.get("agentName")).append("\n所属客户：").append(context.get("custName")).append("\n\n");
        List<Map<String, Object>> records = (List<Map<String, Object>>) context.get("transRecordArray");
        for (Map<String, Object> record : records) {
            text.append("子账户ID：").append(record.get("subAdvertiserId"))
                    .append("\n投放账户ID：").append(record.get("campaignAccountId"))
                    .append("\n账户名称：").append(record.get("subAdvertiserName"))
                    .append("\n邮箱：").append(record.get("email"))
                    .append("\n资金账户：").append(context.get("customerReserveName"))
                    .append("\n资金账户类型：").append("BUSINESS_TO_BUSINESS".equals(context.get("businessType")) ? "对公备款" : "对私备款")
                    .append("\n充值金额：").append(record.get("amount"))
                    .append("\n客户政策：").append(record.get("rebatePolicy")).append("(").append(record.get("rebateTypeName")).append(")")
                    .append("\n客户应付金额：").append(record.get("rebateAmount"))
                    .append("\n端口政策：").append(record.get("agentRebatePolicy")).append("(").append(record.get("agentRebateTypeName")).append(")")
                    .append("\n端口应付金额：").append(record.get("agentRebateAmount")).append("\n\n");
        }
        return text.toString();
    }

    private void refreshTransactionCards(String batchId, Long corporateId, Integer tranType) {
        if (Objects.equals(tranType, TransferTypeEnum.RECHARGE.getType())) {
            cardSyncService.requestRefresh(batchId, corporateId);
            return;
        }
        // 退款不使用充值预警上下文，保留其全部处理完后禁用原卡片的行为。
        if (StringUtils.isBlank(batchId) || baseMapper.selectCount(new LambdaQueryWrapper<XhsTransRecordNewSecondary>()
                .eq(XhsTransRecordNewSecondary::getBatchId, batchId)
                .eq(XhsTransRecordNewSecondary::getTranStatus, TransferStatusEnum.WAIT.getStatus())
                .eq(XhsTransRecordNewSecondary::getDeleted, BaseConstant.ENABLE)) > 0) {
            return;
        }
        String metadataKey = String.format(RedisKeyConstant.FEISHU_MESSAGE_CONTENT_KEY, batchId);
        Map<String, Object> metadata = (Map<String, Object>) redisUtils.getObj(metadataKey);
        if (metadata == null) { return; }
        String token = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (StringUtils.isBlank(token)) { throw new IllegalStateException("飞书Token不存在，退款卡片未更新"); }
        Map<String, Object> variables = JsonUtils.fromJsonMapDeserializer((String) metadata.get("templateVariable"), Map.class);
        variables.put("main_disable", true);
        variables.put("secondary_disable", true);
        Map<String, Object> data = new HashMap<>();
        data.put("template_id", metadata.get("templateId"));
        data.put("template_variable", variables);
        Map<String, Object> content = new HashMap<>();
        content.put("type", "template");
        content.put("data", data);
        UpdateMessageReqVo request = new UpdateMessageReqVo();
        request.setTenantAccessToken(token);
        request.setMessageId((String) metadata.get("messageId"));
        request.setContent(JsonUtils.toJson(content));
        requireNotificationSuccess(feiShuImFeignService.updateMessage(request), "退款卡片更新失败");
        redisUtils.delete(metadataKey);
        redisUtils.delete(String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, batchId));
    }

    private void afterCommit(Runnable action) {
        Runnable safeAction = () -> {
            try { action.run(); } catch (Exception e) { log.error("交易提交后清理缓存或更新卡片失败", e); }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { safeAction.run(); }
            });
        } else {
            safeAction.run();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateCardMessage(String id) {
        String lockKey = String.format(RedisKeyConstant.XHS_BATCH_CHANGE_STATUS_LOCK_KEY, id);
        if (!redissonClientTemplate.tryLock(lockKey, java.util.concurrent.TimeUnit.SECONDS, 0, 10)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作频繁，请稍后再试");
        }
        List<String> recordLocks = new ArrayList<>();
        try {
            String contextKey = String.format(RedisKeyConstant.XHS_SECONDARY_CONFIRM_MSG_KEY, id);
            Map<String, Object> context = (Map<String, Object>) redisUtils.getObj(contextKey);
            Map<String, Object> batch = (Map<String, Object>) redisUtils.getObj(
                    String.format(RedisKeyConstant.XHS_SECONDARY_BATCH_TRANS_DETAIL_KEY, id));
            if (context == null || batch == null || !(context.get("corporateId") instanceof Number)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "批次确认缓存不存在，请联系管理员核对");
            }
            Long corporateId = ((Number) context.get("corporateId")).longValue();
            Map<String, Object> details = (Map<String, Object>) batch.getOrDefault("allBatchMap", batch.get("batchMap"));
            if (CollectionUtils.isEmpty(details)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "批次明细为空");
            }
            List<String> ids = new ArrayList<>(details.keySet());
            Collections.sort(ids);
            List<Long> warningIds = new ArrayList<>();
            List<XhsTransRecordNewSecondary> toNotify = new ArrayList<>();
            Map<String, Map<String, Object>> singleContexts = new HashMap<>();
            boolean batchAlreadyNotified = Boolean.TRUE.equals(context.get("continued"));
            boolean legacyWarning = !context.containsKey("requiresWarningConfirmation");
            for (String orderId : ids) {
                String recordLock = String.format(RedisKeyConstant.XHS_CHANGE_STATUS_LOCK_KEY, orderId);
                if (!redissonClientTemplate.tryLock(recordLock, java.util.concurrent.TimeUnit.SECONDS, 0, 10)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单正在处理中，请稍后重试");
                }
                recordLocks.add(recordLock);
                XhsTransRecordNewSecondary order = baseMapper.selectForUpdate(Long.valueOf(orderId));
                if (order == null) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不存在，id:" + orderId);
                }
                validateOrderCorporate(order, corporateId);
                if (!id.equals(order.getBatchId()) || !Objects.equals(order.getTranType(), TransferTypeEnum.RECHARGE.getType())) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单与充值批次不匹配");
                }
                Map<String, Object> single = (Map<String, Object>) redisUtils.getObj(
                        String.format(RedisKeyConstant.XHS_SECONDARY_SINGLE_CONFIRM_MSG_KEY, orderId));
                if (single != null) { singleContexts.put(orderId, single); }
                boolean warning = Objects.equals(order.getTranStatus(), TransferStatusEnum.WARN_WAIT.getStatus());
                if (warning) { warningIds.add(order.getId()); }
                boolean legacyPending = legacyWarning && Objects.equals(order.getTranStatus(), TransferStatusEnum.WAIT.getStatus());
                if ((warning || legacyPending) && !batchAlreadyNotified
                        && (single == null || (!Boolean.TRUE.equals(single.get("agentMessageSent")) && !Boolean.TRUE.equals(single.get("continued"))))) {
                    toNotify.add(order);
                }
            }
            if (!toNotify.isEmpty() && StringUtils.isNotBlank((String) context.get("agentGroupId"))) {
                SendTextMsgReqVo message = new SendTextMsgReqVo();
                message.setGuid((String) context.get("guid"));
                message.setIp((String) context.get("clientIp"));
                message.setConversationId((String) context.get("agentGroupId"));
                message.setTextContent(buildAgentRechargeMessage(context, toNotify));
                requireNotificationSuccess(wechatFeignService.sendTextMsg(message), "代理商消息发送失败，请稍后重试");
                for (XhsTransRecordNewSecondary order : toNotify) {
                    Map<String, Object> single = singleContexts.get(String.valueOf(order.getId()));
                    if (single != null) {
                        single.put("agentMessageSent", true);
                        cacheRequired(String.format(RedisKeyConstant.XHS_SECONDARY_SINGLE_CONFIRM_MSG_KEY, order.getId()), single);
                    }
                }
            }
            markWarningsWaiting(warningIds);
            for (Long orderId : warningIds) {
                Map<String, Object> single = singleContexts.get(String.valueOf(orderId));
                if (single != null) {
                    single.put("continued", true);
                    cacheRequired(String.format(RedisKeyConstant.XHS_SECONDARY_SINGLE_CONFIRM_MSG_KEY, orderId), single);
                }
            }
            context.put("continued", true);
            cacheRequired(contextKey, context);
            afterCommit(() -> {
                cardSyncService.requestRefresh(id, corporateId);
                //卡片刷新为交易处理结果后，同步取消消息置顶，避免已处理单据长期挂在群置顶
                unpinCardMessage(id, corporateId);
            });
            return true;
        } finally {
            for (String recordLock : recordLocks) { redissonClientTemplate.unlock(recordLock); }
            redissonClientTemplate.unlock(lockKey);
        }
    }

    /** 取消卡片置顶失败只影响提醒效果，不阻断交易流程。 */
    private void unpinCardMessage(String id, Long corporateId) {
        try {
            Map<String, Object> card = (Map<String, Object>) redisUtils.getObj(
                    String.format(RedisKeyConstant.FEISHU_MESSAGE_CONTENT_KEY, id));
            String messageId = card == null ? null : (String) card.get("messageId");
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (StringUtils.isBlank(messageId) || StringUtils.isBlank(tenantAccessToken)) {
                log.warn("取消小红书二代卡片置顶跳过，缺少messageId或token，id:{},corporateId:{}", id, corporateId);
                return;
            }
            Result<Boolean> result = feiShuImFeignService.unpinMessage(tenantAccessToken, messageId);
            if (result == null || !result.successful()) {
                log.warn("取消小红书二代卡片置顶失败，id:{},messageId:{},result:{}", id, messageId, JsonUtils.toJson(result));
            }
        } catch (Exception e) {
            log.warn("取消小红书二代卡片置顶异常，id:{},corporateId:{}，异常信息：{}", id, corporateId, ExceptionUtils.getStackTrace(e));
        }
    }

    private String buildAgentRechargeMessage(Map<String, Object> context, List<XhsTransRecordNewSecondary> orders) {
        List<Map<String, Object>> records = (List<Map<String, Object>>) context.get("transRecordArray");
        StringBuilder text = new StringBuilder("\n【你有一个待处理订单】\n交易类型：【充值】\n");
        for (XhsTransRecordNewSecondary order : orders) {
            List<Map<String, Object>> matches = records == null ? Collections.emptyList() : records.stream()
                    .filter(record -> String.valueOf(order.getId()).equals(String.valueOf(record.get("id")))
                            || (record.get("id") == null && Objects.equals(order.getTranInAdvId(), record.get("subAdvertiserId"))))
                    .collect(Collectors.toList());
            if (matches.size() != 1 || matches.get(0).get("agentRebateAmount") == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "充值展示明细缺失或不唯一，请联系管理员核对");
            }
            Map<String, Object> record = matches.get(0);
            text.append("子账户ID：").append(record.get("subAdvertiserId"))
                    .append("\n投放账户ID：").append(record.get("campaignAccountId"))
                    .append("\n账户名称：").append(record.get("subAdvertiserName"))
                    .append("\n邮箱：").append(record.get("email"))
                    .append("\n充值金额：").append(record.get("amount"))
                    .append("\n应付金额：").append(record.get("agentRebateAmount")).append("\n\n");
        }
        return text.toString();
    }

    @Override
    public Page<QueryTransDetailRespVo> detailPage(SupplementOceanPageReqVo reqVo) {
        reqVo.setStartTime(StringUtils.isNotBlank(reqVo.getStartTime()) ? reqVo.getStartTime() + " 00:00:00" : null);
        reqVo.setEndTime(StringUtils.isNotBlank(reqVo.getEndTime()) ? reqVo.getEndTime() + " 23:59:59" : null);
        Page<QueryTransDetailRespVo> respVoPage = baseMapper.detailPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        //客户
        List<String> custIds = respVoPage.getRecords().stream().map(QueryTransDetailRespVo::getCustId).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custIds)) {
            return respVoPage;
        }
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIds);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, s -> Optional.ofNullable(s.getResponsId()).orElse("")));
        Map<String, String> custBusinessMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, s -> Optional.ofNullable(s.getBusinessId()).orElse("")));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().flatMap(respVo -> Stream.of(respVo.getResponsId(), respVo.getBusinessId())).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds) : Collections.EMPTY_LIST;
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        //资金账户
        List<String> customerReserveIds = respVoPage.getRecords().stream().map(QueryTransDetailRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
        Map<String, CustomerReserveAcct> reserveAcctMap = CollectionUtil.isNotEmpty(customerReserveIds) ? customerReserveAcctMapper.queryByIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity())) : Collections.EMPTY_MAP;

        respVoPage.getRecords().forEach(x -> {
            if (StringUtils.isNotBlank(x.getCustId())) {
                x.setCustName(custMap.get(x.getCustId()));
                String responsId = custResponseMap.get(x.getCustId());
                x.setResponsName(userMap.get(responsId));
                String deptId = userDeptMap.get(responsId);
                x.setDeptName(deptMap.get(deptId));
                x.setBusinessName(userMap.get(custBusinessMap.get(x.getCustId())));
            }
            CustomerReserveAcct customerReserveAcct = reserveAcctMap.get(x.getCustomerReserveId());
            if (customerReserveAcct != null) {
                x.setCustomerReserveName(customerReserveAcct.getName());
                x.setCustomerReserveType(ObjectUtil.equals(customerReserveAcct.getBusinessType(), "BUSINESS_TO_BUSINESS") ? "对公" : "对私");
            }
        });

        return respVoPage;
    }

    @Override
    public Map<String, List<GetAdvRechargeRespVo>> queryAdvRechagreList(List<String> advertiserIds, Long agentId) {
        Map<String, List<GetAdvRechargeRespVo>> resultMap = new HashMap<>();
        for (String advertiserId : advertiserIds) {
            List<GetAdvRechargeRespVo> list = baseMapper.queryByAdvId(advertiserId, agentId);
            if (!CollectionUtils.isEmpty(list)) {
                resultMap.put(advertiserId, list);
            }
        }
        return resultMap;
    }

    @Override
    public Map<String, Long> getTranStatusCount(List<String> advertiserIds) {
        if (CollectionUtil.isEmpty(advertiserIds)) {
            return Collections.EMPTY_MAP;
        }
        List<Map<String, Long>> list = this.baseMapper.getTranStatusCount(advertiserIds);
        if (CollectionUtil.isEmpty(list)) {
            return Collections.EMPTY_MAP;
        }
        return list.stream().collect(Collectors.toMap(x -> x.get("advertiserId") + "", x -> x.get("cnt")));
    }

    /**
     * 获取代理商返点（二代）
     *
     * @param agentId       代理商id
     * @param effectiveTime 指定时间的返点，为空时查当前返点
     * @return
     */
    public XhsRebateSecondInfo queryRebateInfoByAgent(Long agentId, Date effectiveTime, String subAdvertiserId) {
        //todo 需要精准匹配广告账户返点
        XhsRebateSecondInfo rebateInfo = new XhsRebateSecondInfo();
        rebateInfo.setRebateType(null);
        rebateInfo.setPublicPolicy(BigDecimal.ZERO);
        rebateInfo.setPublicAfter(BigDecimal.ZERO);
        rebateInfo.setPrivatePolicy(BigDecimal.ZERO);
        rebateInfo.setPrivateAfter(BigDecimal.ZERO);

        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, subAdvertiserId));
        if(xhsAdvertiserAcctInfo == null){
            return rebateInfo;
        }

        LambdaQueryWrapper<XhsRebateSecondInfo> queryWrapper = new LambdaQueryWrapper<XhsRebateSecondInfo>()
                .eq(XhsRebateSecondInfo::getAgentId, agentId)
                .eq(XhsRebateSecondInfo::getAdvertiserAcctInfoId, xhsAdvertiserAcctInfo.getId());

        if (effectiveTime == null) {
            //查询最新返点
            queryWrapper.eq(XhsRebateSecondInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE.getCode());
        } else {
            //历史指定时间返点
            queryWrapper.in(XhsRebateSecondInfo::getEffectiveStatusCode, Arrays.asList(EffectiveStatusEnum.IN_EFFECTIVE.getCode(), EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode()))
                    .le(XhsRebateSecondInfo::getEffectiveTime, effectiveTime)
                    .and(wrapper -> wrapper.ge(XhsRebateSecondInfo::getEndTime, effectiveTime).or().isNull(XhsRebateSecondInfo::getEndTime));
        }

        List<XhsRebateSecondInfo> rebateSecondInfoList = xhsRebateSecondInfoMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(rebateSecondInfoList)) {
            return rebateInfo;
        } else {
            return rebateSecondInfoList.get(0);
        }
    }


    public GetXhsRebateSecondInfoRespVo getRebateInfoByAgent(Long agentId, Date effectiveTime, String subAdvertiserId) {
        XhsRebateSecondInfo xhsRebateSecondInfo = queryRebateInfoByAgent(agentId, effectiveTime, subAdvertiserId);
        GetXhsRebateSecondInfoRespVo getXhsRebateSecondInfoRespVo = new GetXhsRebateSecondInfoRespVo();
        BeanUtils.copyProperties(xhsRebateSecondInfo, getXhsRebateSecondInfoRespVo);
        return getXhsRebateSecondInfoRespVo;
    }

    /**
     * 查询广告账户指定时间返点
     *
     * @param advertiserId
     * @param effectiveTime
     */
    public XhsRebateInfo queryAcctHistoryRebate(String advertiserId, Date effectiveTime) {
        XhsRebateInfo rebateInfo = new XhsRebateInfo();
        rebateInfo.setRebateType(null);
        rebateInfo.setPublicPolicy(BigDecimal.ZERO);
        rebateInfo.setPublicAfter(BigDecimal.ZERO);
        rebateInfo.setPrivatePolicy(BigDecimal.ZERO);
        rebateInfo.setPrivateAfter(BigDecimal.ZERO);

        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, advertiserId));
        if(xhsAdvertiserAcctInfo == null){
            return rebateInfo;
        }

        //返点
        List<XhsRebateInfo> xhsRebateInfoList = xhsRebateInfoMapper.selectList(new LambdaQueryWrapper<XhsRebateInfo>()
                .eq(XhsRebateInfo::getAdvertiserAcctInfoId, xhsAdvertiserAcctInfo.getId())
                .eq(XhsRebateInfo::getCustId, xhsAdvertiserAcctInfo.getCustId())
                .le(XhsRebateInfo::getEffectiveTime, effectiveTime)
                .and(wrapper -> wrapper.ge(XhsRebateInfo::getEndTime, effectiveTime).or().isNull(XhsRebateInfo::getEndTime)));


        if (CollectionUtil.isEmpty(xhsRebateInfoList)) {
            return rebateInfo;
        }
        return xhsRebateInfoList.get(0);
    }


    public GetXhsRebateInfoRespVo getAcctHistoryRebate(String advertiserId, Date effectiveTime) {
        XhsRebateInfo xhsRebateInfo = queryAcctHistoryRebate(advertiserId, effectiveTime);
        GetXhsRebateInfoRespVo getXhsRebateInfoRespVo = new GetXhsRebateInfoRespVo();
        BeanUtils.copyProperties(xhsRebateInfo, getXhsRebateInfoRespVo);
        return getXhsRebateInfoRespVo;
    }

    @Override
    public void test() {
        List<XhsTransRecordDetailNewSecondary> list = xhsTransRecordDetailNewSecondaryMapper.selectList(null);

        List<XhsTransRecordDetailNewSecondary> updateList = new ArrayList<>();
        XhsTransRecordDetailNewSecondary record = null;

        int index = 1;
        for (XhsTransRecordDetailNewSecondary newSecondary : list) {
            XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, newSecondary.getAdvertiserId()));
            if (xhsAdvertiserAcctInfo == null) {
                continue;
            }
            XhsRebateInfo advertiserAcctRebateInfo = this.queryAcctHistoryRebate(newSecondary.getAdvertiserId(), newSecondary.getTranTime());

            XhsRebateSecondInfo rebateSecondInfo = this.queryRebateInfoByAgent(newSecondary.getAgentId(), newSecondary.getTranTime(), newSecondary.getAdvertiserId());

            BigDecimal profitCoefficient = this.getProfitCoefficient(newSecondary.getCustomerReserveId());

            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(newSecondary.getCustomerReserveId());
            boolean isPublic = ObjectUtil.equals(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS);

            record = new XhsTransRecordDetailNewSecondary();
            record.setId(newSecondary.getId());
            record.setRebateAfterPolicy(RecordNewSecondaryCalculateUtil.selectRebateAfterPolicy(isPublic,
                    advertiserAcctRebateInfo == null ? null : advertiserAcctRebateInfo.getPublicAfter(),
                    advertiserAcctRebateInfo == null ? null : advertiserAcctRebateInfo.getPrivateAfter()));
            record.setAgentRebateAfterPolicy(rebateSecondInfo == null ? null : rebateSecondInfo.getPublicAfter());
            record.setProfitCoefficient(profitCoefficient);

            CalculateAgentProfitReqVo calculateAgentProfitReqVo = new CalculateAgentProfitReqVo();
            calculateAgentProfitReqVo.setTransactionAmount(newSecondary.getAmount().toPlainString());
            calculateAgentProfitReqVo.setTranType(newSecondary.getTranType());
            calculateAgentProfitReqVo.setPublic(isPublic);
            calculateAgentProfitReqVo.setPaymentAmount(newSecondary.getRebateAmount().toPlainString());
            calculateAgentProfitReqVo.setProfitCoefficient(profitCoefficient);
            calculateAgentProfitReqVo.setAgentRebateAmount(newSecondary.getAgentRebateAmount());
            calculateAgentProfitReqVo.setRebatePoint(newSecondary.getRebatePolicy().toPlainString());
            calculateAgentProfitReqVo.setRebateAfterPolicy(newSecondary.getRebateAfterPolicy().toPlainString());
            calculateAgentProfitReqVo.setRebateTypeName(newSecondary.getRebateTypeName());
            calculateAgentProfitReqVo.setAgentRebatePoint(newSecondary.getAgentRebatePolicy().toPlainString());
            calculateAgentProfitReqVo.setAgentRebateAfterPolicy(newSecondary.getAgentRebateAfterPolicy().toPlainString());
            calculateAgentProfitReqVo.setAgentRebateTypeName(newSecondary.getAgentRebateTypeName());

            BigDecimal agentProfit = this.calculateAgentProfit(calculateAgentProfitReqVo);
            record.setAgentProfit(agentProfit);

            updateList.add(record);
            log.info("================：{}---{}", list.size(), index);
            index++;
        }

        if (CollectionUtil.isNotEmpty(updateList)) {
            xhsTransRecordDetailNewSecondaryMapper.updateById(updateList);
        }
    }
}

package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportSupplementTransFailRecordVo;
import com.semple.manager.base.bean.vo.ImportSupplementTransRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.enums.OceanTransferCapitalTypeEnum;
import com.semple.manager.base.enums.OceanTransferStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/3/4 15:02
 * @description: 钱包补单
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WalletSupplementServiceImpl implements WalletSupplementService {

    private final RedisUtils redisUtils;

    private final SysUserMapper sysUserMapper;

    private final AcctTypeInfoMapper acctTypeInfoMapper;

    private final AcctTypeClassInfoMapper acctTypeClassInfoMapper;

    private final OneStopAuthInfoService oneStopAuthInfoService;

    private final AgentConfigInfoService agentConfigInfoService;

    private final WalletAcctInfoMapper walletAcctInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final WalletRebateInfoMapper walletRebateInfoMapper;

    private final RebateTypeMapper rebateTypeMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    private final CustomerReserveAcctService customerReserveAcctService;

    private final WalletTransRecordMapper walletTransRecordMapper;

    private final WalletTransRecordDetailMapper walletTransRecordDetailMapper;

    private final WalletTransRecordCapitalDetailMapper walletTransRecordCapitalDetailMapper;

    private final BaseConfig baseConfig;

    private final AgentInfoService accountInfoService;;

    private final AgentConfigInfoMapper agentConfigInfoMapper;

    private final FeiShuImFeignService feiShuImFeignService;

    private final ReserveAcctCalculateService reserveAcctCalculateService;


    private final RabbitTemplate rabbitTemplate;


    private final CustomerBillMapper customerBillMapper;


    @Override
    public EnterWalletOrderRespVo queryTransferInfo(QueryWalletTransferInfoReqVo reqVo) {
        EnterWalletOrderRespVo walletOrderRespVo = new EnterWalletOrderRespVo();

        Long count = walletTransRecordMapper.selectCount(new LambdaQueryWrapper<WalletTransRecord>().eq(WalletTransRecord::getTransNo, reqVo.getTransferSerial()));
        if (count > 0) {
            //转账编号是否重复录入
            walletOrderRespVo.setErrorType(2);
            return walletOrderRespVo;
        }

        //调用巨量接口 查询转账单详情
        List<QueryTargetWalletRecordRespVo> targetRecordRespVoList = this.sendForTransferDetail(reqVo.getAcctId(), reqVo.getTransferSerial());
        if (CollectionUtil.isEmpty(targetRecordRespVoList)) {
            //巨量接口未查询到转账记录
            walletOrderRespVo.setErrorType(1);
            return walletOrderRespVo;
        }

        //大钱包信息
        List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(targetRecordRespVoList.get(0).getAgentId(), "WALLET");
        if (CollectionUtil.isEmpty(agentConfigInfo)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "大钱包配置为空");
        }
        JSONObject jsonObject = new JSONObject(agentConfigInfo.get(0).getConfig());


        //已计算扣费的转账记录
        Map<String, BigDecimal> chargedMap = new HashMap<>();
        List<EnterWalletOrderTransferRecordRespVo> transferRecordList = new ArrayList<>();
        for (QueryTargetWalletRecordRespVo targetRecordRespVo : targetRecordRespVoList) {
            //根据每条转账单 查询交易明细
            transferRecordList.add(this.buildEnterOrderByRecord(targetRecordRespVo, chargedMap, jsonObject));
        }

        //任意一条的类型（批量订单都是同一种类型）
        String type = transferRecordList.get(0).getType();

        walletOrderRespVo.setType(TransferTypeEnum.getByName(type).getType());
        walletOrderRespVo.setTransferSerial(reqVo.getTransferSerial());
        walletOrderRespVo.setTransferRecordList(transferRecordList);
        return walletOrderRespVo;
    }

    /**
     * 根据转账单单条记录查询对应的交易信息
     * @param queryTargetRecord
     * @return
     */
    public EnterWalletOrderTransferRecordRespVo buildEnterOrderByRecord(QueryTargetWalletRecordRespVo queryTargetRecord, Map<String, BigDecimal> chargedMap,JSONObject jsonObject) {

        //大钱包信息
        Long mainWalletId = Long.valueOf(jsonObject.getString("walletId"));
        String mainWalletName = jsonObject.getString("walletName");
        //小钱包信息
        WalletAcctInfo walletAcctInfo = walletAcctInfoMapper.selectById(queryTargetRecord.getSubWalletId());

        //判断大小钱包是否匹配
        if (mainWalletId != queryTargetRecord.getMainWalletId() || walletAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未匹配到钱包信息");
        }


        //转账类型 1:充值（大钱包转账到小钱包） 2：退款（小钱包转账到大钱包）
        //todo 不知道是以哪个为视角，要等具体的充值单
        TransferTypeEnum typeEnum = ObjectUtil.equals(queryTargetRecord.getTransferDirection(), "TRANSFER_OUT") ? TransferTypeEnum.RECHARGE : TransferTypeEnum.REFUND;
        //客户id
        String custId = walletAcctInfo.getCustId();


        //所属客户
        CustomerInfo customerInfo = customerInfoMapper.selectById(custId);
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户信息未找到");
        }
        //负责人
        SysUser sysUser = customerInfo != null ? sysUserMapper.selectById(customerInfo.getResponsId()) : null;

        //转账记录
        EnterWalletOrderTransferRecordRespVo transferRecord = new EnterWalletOrderTransferRecordRespVo();
        transferRecord.setId(IdUtil.getSnowflake().nextId());
        transferRecord.setTransactionTime(queryTargetRecord.getTransferCreateTime());
        transferRecord.setType(typeEnum.getName());
        //充值找大钱包
        transferRecord.setTransferOutWalletName(typeEnum == TransferTypeEnum.RECHARGE ? mainWalletName : walletAcctInfo.getWalletName());
        transferRecord.setTransferOutWalletId(typeEnum == TransferTypeEnum.RECHARGE ? mainWalletId : walletAcctInfo.getWalletId());
        //退款找小钱包
        transferRecord.setTransferIntoWalletName(typeEnum == TransferTypeEnum.REFUND ? mainWalletName : walletAcctInfo.getWalletName());
        transferRecord.setTransferIntoWalletId(typeEnum == TransferTypeEnum.REFUND ? mainWalletId : walletAcctInfo.getWalletId());
        transferRecord.setAmount(queryTargetRecord.getTransferAmount().divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP).setScale(2, RoundingMode.HALF_UP).toPlainString());
        //transferRecord.setCapitalType(OceanTransferCapitalTypeEnum.getByType(queryTargetRecord.getCapitalType()).getName());
        transferRecord.setCustName(customerInfo.getCustName());
        transferRecord.setCustId(customerInfo.getId());
        transferRecord.setResponName(sysUser != null ? sysUser.getUserName() : null);
        transferRecord.setTransferStatus(OceanTransferStatusEnum.getByType(queryTargetRecord.getTransferStatus()).getName());
        transferRecord.setAgentId(walletAcctInfo.getAgentId());
        //小钱包id 用于前端标记是哪条充值记录记录
        transferRecord.setSubWalletId(queryTargetRecord.getSubWalletId());
        //查询明细项
        List<EnterWalletOrderTransactionDetailsRespVo> transactionDetailList = this.buildDetails(typeEnum, custId,null, queryTargetRecord.getSubWalletId(), transferRecord, chargedMap);
        transferRecord.setChildren(transactionDetailList);
        transferRecord.setTransferCapitalRecordList(queryTargetRecord.getTransferCapitalRecordList());
        return transferRecord;
    }

    /**
     * 请求 转账-查询转账单信息（代理） 接口，查询转账详情
     * @param accountId 代理商账户id，acct_type_info表acct_id
     * @param transferSerial 转账单号
     * @return
     */
    public List<QueryTargetWalletRecordRespVo> sendForTransferDetail(Long accountId, String transferSerial) {

        if (true) {
            String redisKey = "wallet:transferSerial:" + transferSerial;
            if (!redisUtils.exists(redisKey)) {
                return null;
            }
            return jsonToTargetRecordRespVo(new JSONObject(redisUtils.get(redisKey)), 100005L);
        }

        //accid 获取数据库 agenid
        List<AcctTypeInfo> acctTypeInfoList = acctTypeInfoMapper.selectList(new LambdaQueryWrapper<AcctTypeInfo>().eq(AcctTypeInfo::getAcctId, accountId));
        if (CollectionUtil.isEmpty(acctTypeInfoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商信息获取失败");
        }

        //获取账户分类
        AcctTypeInfo acctTypeInfo = acctTypeInfoList.get(0);
        AcctTypeClassInfo acctTypeClassInfo = acctTypeClassInfoMapper.selectById(acctTypeInfo.getAcctClassTypeId());
        if (acctTypeClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取账户分类信息失败");
        }

        //千川、ad的token key
        String tokenKey = null;
        //千川、ad的配置类型
        String authTypeCode = null;
        String acctTypeClassName = acctTypeClassInfo.getAcctTypeClassName();
        if ("巨量千川".equals(acctTypeClassName)) {
            tokenKey = RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY;
            authTypeCode = BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else if ("巨量广告".equals(acctTypeClassName) || "信息流".equals(acctTypeClassName) || "本地推".equals(acctTypeClassName)) {
            tokenKey = RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY;
            authTypeCode = BaseConstant.AGENT_TYPE_OCEAN_AD;
        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "暂不支持的账户分类类型：" + acctTypeClassName);
        }

        //根据数据库agenid获取授权用户id
        List<OneStopAuthInfoRespVo> authInfoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(acctTypeInfo.getAgentId(), authTypeCode);
        if (CollectionUtils.isEmpty(authInfoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取授权人信息失败");
        }

        String accountOwner = authInfoList.get(0).getAccountOwnerId();
        String accessTokenKey = String.format(tokenKey, acctTypeInfo.getAgentId(), accountOwner);

        String accessToken = null;
        if (redisUtils.exists(accessTokenKey)) {
            accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        } else {
            log.error("调用巨量查询转账单信息时，获取巨量千川token失败，key:{}", accessTokenKey);
            throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
        }

        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", accessToken);
        long uuid = IdUtil.getSnowflake().nextId();
        //接口文档地址 https://open.oceanengine.com/labels/7/docs/1799669496440960?origin=left_nav
        String url = "https://api.oceanengine.com/open_api/v3.0/cg_transfer/wallet/transfer/detail/?biz_request_no=" + uuid + "&account_id=" + accountId + "&transfer_serial=" + transferSerial + "&account_type=AGENT";
        String result = null;
        try {
            result = HttpClientUtils.doGet(url, header);
        } catch (IOException e) {
            e.printStackTrace();
        }
        JSONObject resultJson = new JSONObject(result);
        int code = resultJson.getInt("code");
        String message = resultJson.getString("message");
        if (code == 40000 && ObjectUtil.equal(message, "转账单不存在")) {
            return null;
        }
        if (code != 0) {
            //请求失败
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "查询交易记录异常 " + code + "：" + message);
        }
        return jsonToTargetRecordRespVo(resultJson, acctTypeInfo.getAgentId());
    }

    /**
     * 解析接口返回json
     * @param resultJson
     * @return
     */
    public List<QueryTargetWalletRecordRespVo> jsonToTargetRecordRespVo(JSONObject resultJson, Long agentId) {
        JSONObject dataJson = resultJson.getJSONObject("data");
        if (dataJson == null) {
            return Collections.EMPTY_LIST;
        }

        String transferSerial = dataJson.getString("transfer_serial");
        //转账方向
        String transferDirection = dataJson.getString("transfer_direction");
        //转账创建时间
        String transferCreateTime = dataJson.getString("transfer_create_time");
        //账户信息列表
        JSONArray jsonArray = dataJson.getJSONArray("transfer_wallet_record_list");

        List<QueryTargetWalletRecordRespVo> retList = new ArrayList<>();
        QueryTargetWalletRecordRespVo targetRecordRespVo = null;
        List<TransferCapital> transferCapitalRecordList = null;
        TransferCapital transferCapital = null;
        JSONObject walletObject = null;
        JSONObject capitalObject = null;
        for (int i = 0; i < jsonArray.length(); i++) {
            walletObject = jsonArray.getJSONObject(i);
            targetRecordRespVo = new QueryTargetWalletRecordRespVo();
            targetRecordRespVo.setTransferSerial(transferSerial);
            targetRecordRespVo.setTransferDirection(transferDirection);
            targetRecordRespVo.setTransferCreateTime(transferCreateTime);
            targetRecordRespVo.setMainWalletId(Long.valueOf(walletObject.getString("main_wallet_id")));
            targetRecordRespVo.setSubWalletId(Long.valueOf(walletObject.getString("sub_wallet_id")));
            targetRecordRespVo.setTransferAmount(walletObject.getBigDecimal("transfer_amount"));
            targetRecordRespVo.setTransferStatus(walletObject.getString("transfer_status"));
            targetRecordRespVo.setAgentId(agentId);

            JSONArray array = walletObject.getJSONArray("transfer_capital_record_list");
            transferCapitalRecordList = new ArrayList<>();
            for (int j = 0; j < array.length(); j++) {
                transferCapital = new TransferCapital();
                capitalObject = array.getJSONObject(j);
                transferCapital.setCapitalType(capitalObject.getString("capital_type"));
                transferCapital.setTransferAmount(capitalObject.getBigDecimal("transfer_amount"));
                transferCapital.setTransferStatus(capitalObject.getString("transfer_status"));
                transferCapital.setFailReason(capitalObject.getString("fail_reason"));
                transferCapitalRecordList.add(transferCapital);
            }
            targetRecordRespVo.setTransferCapitalRecordList(transferCapitalRecordList);

            retList.add(targetRecordRespVo);
        }
        return retList;
    }

    /**
     * 构建交易明细
     * @param typeEnum 交易类型 {@link TransferTypeEnum}
     * @param custId 客户id
     * @param subWalletId 小钱包id
     * @param transferRecord 转账记录
     * @return
     */
    public List<EnterWalletOrderTransactionDetailsRespVo> buildDetails(TransferTypeEnum typeEnum, String custId,String reserveAcctId, Long subWalletId, EnterWalletOrderTransferRecordRespVo transferRecord, Map<String, BigDecimal> chargedMap) {
        List<EnterWalletOrderTransactionDetailsRespVo> list = new ArrayList<>();
        List<TransactionDetailsPointReqVo> pointInfoList = null;
        EnterWalletOrderTransactionDetailsRespVo detailsRespVo = null;
        //交易金额
        BigDecimal tradeAmount = new BigDecimal(transferRecord.getAmount());
        //===============充值场景===============
        if (typeEnum == TransferTypeEnum.RECHARGE) {
            detailsRespVo = new EnterWalletOrderTransactionDetailsRespVo();
            detailsRespVo.setId(IdUtil.getSnowflake().nextId());
            detailsRespVo.setType(typeEnum.getName());
            detailsRespVo.setWalletId(transferRecord.getTransferIntoWalletId());
            detailsRespVo.setWalletName(transferRecord.getTransferIntoWalletName());
            detailsRespVo.setTransactionAmount(transferRecord.getAmount());

            //查询小钱包对应返点
            WalletRebateInfo walletRebateInfo = this.queryWalletRebateInfo(subWalletId);

            //查询客户的资金账户（对公、对私）
            if(StringUtils.isBlank(custId) && !StringUtils.isBlank(reserveAcctId)){
               CustomerReserveAcct customerReserveAcct =  customerReserveAcctMapper.selectById(reserveAcctId);
               if (customerReserveAcct == null){
                   throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
               }
                //返点 金额相关信息
                pointInfoList = new ArrayList<>();
                //返点
                BigDecimal rebatePoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? walletRebateInfo.getPublicPolicy() : walletRebateInfo.getPrivatePolicy();
                pointInfoList.add(this.buildPointInfo(rebatePoint.toPlainString(), rebateTypeMapper.selectById(walletRebateInfo.getRebateTypeId()).getRebateTypeName(), customerReserveAcct.getName(), customerReserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
            }else if (!StringUtils.isBlank(custId) && StringUtils.isBlank(reserveAcctId)){
                List<CustomerReserveAcct> reserveAcctList = customerReserveAcctMapper.selectList(new LambdaQueryWrapper<CustomerReserveAcct>().eq(CustomerReserveAcct::getCustId, custId));
                if (CollectionUtil.isEmpty(reserveAcctList)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
                }
                //返点 金额相关信息
                pointInfoList = new ArrayList<>();
                for (CustomerReserveAcct customerReserveAcct : reserveAcctList) {
                    //返点
                    BigDecimal rebatePoint = ObjectUtil.equal(customerReserveAcct.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) ? walletRebateInfo.getPublicPolicy() : walletRebateInfo.getPrivatePolicy();
                    pointInfoList.add(this.buildPointInfo(rebatePoint.toPlainString(), rebateTypeMapper.selectById(walletRebateInfo.getRebateTypeId()).getRebateTypeName(), customerReserveAcct.getName(), customerReserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
                }
            }
            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, walletRebateInfo);

            detailsRespVo.setRelationTransNo(null);
            list.add(detailsRespVo);
            return list;
        }

        //===============退款场景===============
        //查询小钱包对应的支付记录+已退款金额
        List<GetWalletRechargeRespVo> respVoList = walletTransRecordMapper.queryByWalletId(subWalletId);
        //多笔转账记录场景处理，对逻辑里已进行扣减的转账金额进行处理
        if (CollectionUtil.isNotEmpty(chargedMap) && CollectionUtil.isNotEmpty(respVoList)) {
            respVoList.forEach(x -> {
                if (chargedMap.containsKey(x.getId())) {
                    x.setRefundAmount(x.getRefundAmount().add(chargedMap.get(x.getId())));
                }
            });
        }
        //过滤已全退，只查询在交易时间之前
        respVoList = respVoList.stream().filter(x -> x.getAmount().compareTo(x.getRefundAmount()) > 0 && x.getTranTime().before(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT))).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(respVoList) && typeEnum.getType() == TransferTypeEnum.REFUND.getType()) {
            //没查到交易记录时 退款场景直接返回null，转账时需要返回一条充值信息
            return Collections.EMPTY_LIST;
        }

        //查到交易记录就处理
        if (CollectionUtil.isNotEmpty(respVoList)) {
            //按交易时倒序
            Collections.sort(respVoList, Comparator.comparing(GetWalletRechargeRespVo::getTranTime).reversed());

            //过滤逻辑 这里获取最新一条可退单记录，只取和最新记录相同资金账户id的记录，就是保证统一，最新一条是对公就都是对公，最新一条是对私就都是对私
            String customerReserveId = respVoList.get(0).getCustomerReserveId();
            respVoList = respVoList.stream().filter(x -> ObjectUtil.equals(x.getCustomerReserveId(), customerReserveId)).collect(Collectors.toList());

            //遍历充值记录，计算充值记录可退款金额正好满足退款金额的数据索引
            int index = -1;
            BigDecimal amount = BigDecimal.ZERO;
            GetWalletRechargeRespVo walletRechargeRespVo = null;
            for (int i = 0; i < respVoList.size(); i++) {
                walletRechargeRespVo = respVoList.get(i);
                //每笔充值记录的剩余可退金额
                amount = amount.add(walletRechargeRespVo.getAmount().subtract(walletRechargeRespVo.getRefundAmount()));
                if (amount.compareTo(tradeAmount) >= 0) {
                    //这里做处理 金额会正好到达预期金额
                    walletRechargeRespVo.setAmount(walletRechargeRespVo.getAmount().subtract(amount.subtract(tradeAmount)));
                    index = i;
                    break;
                }
            }
            respVoList = index != -1 ? respVoList.subList(0, index + 1) : respVoList;

            for (GetWalletRechargeRespVo respVo : respVoList) {
                detailsRespVo = new EnterWalletOrderTransactionDetailsRespVo();
                detailsRespVo.setId(IdUtil.getSnowflake().nextId());
                detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
                detailsRespVo.setWalletId(transferRecord.getTransferOutWalletId());
                detailsRespVo.setWalletName(transferRecord.getTransferOutWalletName());
                //交易金额
                detailsRespVo.setTransactionAmount(respVo.getAmount().subtract(respVo.getRefundAmount()).toPlainString());

                pointInfoList = new ArrayList<>();
                pointInfoList.add(this.buildPointInfo(respVo.getRebatePolicy().toPlainString(), respVo.getRebateTypeName(), respVo.getCustomerReserveName(), respVo.getCustomerReserveId(), new BigDecimal(detailsRespVo.getTransactionAmount())));
                //返点信息
                detailsRespVo.setPointInfoList(pointInfoList);

                detailsRespVo.setAgentName(respVo.getAgentName());
                detailsRespVo.setAcctTypeName(respVo.getAcctTypeName());
                detailsRespVo.setAcctTypeId(respVo.getAcctTypeId());
                detailsRespVo.setRelationTransNo(respVo.getTransNo());
                list.add(detailsRespVo);

                //已扣减的记录进行缓存<记录id,扣减金额>
                chargedMap.put(respVo.getId(), chargedMap.containsKey(respVo.getId()) ? chargedMap.get(respVo.getId()).add(new BigDecimal(detailsRespVo.getTransactionAmount())) : new BigDecimal(detailsRespVo.getTransactionAmount()));

            }
        }

        list.forEach(x -> {
            x.setTransactionAmount(new BigDecimal(x.getTransactionAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        });

        return list;
    }

    @Override
    public List<EnterWalletOrderTransactionDetailsRespVo> findFillInfo(TransactionWalletDetailsReqVo transactionDetailsReqVo) {

        CustomerReserveAcct reserveAcct = customerReserveAcctMapper.selectById(transactionDetailsReqVo.getFundAccountId());
        if (reserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到资金账户");
        }

        //查询钱包返点详情
        WalletRebateInfo walletRebateInfo = this.queryWalletRebateInfo(transactionDetailsReqVo.getWalletId());
        WalletAcctInfo walletAcctInfo = walletAcctInfoMapper.selectOne(new LambdaQueryWrapper<WalletAcctInfo>().eq(WalletAcctInfo::getWalletId, transactionDetailsReqVo.getWalletId()));
        if (walletRebateInfo == null || walletAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到对应钱包信息");
        }

        List<TransactionDetailsPointReqVo> pointInfoList = null;

        List<EnterWalletOrderTransactionDetailsRespVo> detailsList = new ArrayList<>();
        EnterWalletOrderTransactionDetailsRespVo detailsRespVo = null;
        for (TransactionDetailsPointReqVo point : transactionDetailsReqVo.getPointReqVoList()) {
            detailsRespVo = new EnterWalletOrderTransactionDetailsRespVo();
            detailsRespVo.setId(IdUtil.getSnowflake().nextId());
            //交易类型
            detailsRespVo.setType(TransferTypeEnum.REFUND.getName());
            //钱包
            detailsRespVo.setWalletId(walletAcctInfo.getWalletId());
            detailsRespVo.setWalletName(walletAcctInfo.getWalletName());
            //交易金额
            detailsRespVo.setTransactionAmount(new BigDecimal(point.getAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());

            pointInfoList = new ArrayList<>();
            pointInfoList.add(this.buildPointInfo(point.getRebatePoint(), point.getRebateTypeName(), reserveAcct.getName(), reserveAcct.getId(), new BigDecimal(detailsRespVo.getTransactionAmount())));

            //返点信息
            detailsRespVo.setPointInfoList(pointInfoList);

            //填充信息
            fillAccInfo(detailsRespVo, walletRebateInfo);

            detailsList.add(detailsRespVo);
        }

        return detailsList;
    }

    /**
     * 根据钱包id，查询钱包返点详情
     * @param walletId 钱包账户id {@link WalletAcctInfo#getWalletId()}
     */
    private WalletRebateInfo queryWalletRebateInfo(Long walletId) {
        WalletAcctInfo walletAcctInfo = walletAcctInfoMapper.selectOne(new LambdaQueryWrapper<WalletAcctInfo>().eq(WalletAcctInfo::getWalletId, walletId));
        if (walletAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "钱包不存在");
        }
        List<WalletRebateInfo> walletRebateInfos = walletRebateInfoMapper.selectList(new LambdaQueryWrapper<WalletRebateInfo>().eq(WalletRebateInfo::getWalletId, walletAcctInfo.getId())
                .eq(WalletRebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE));
        if (CollectionUtil.isEmpty(walletRebateInfos)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到钱包账户返点信息");
        }

        return walletRebateInfos.get(0);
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
        //返点政策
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
     * @param walletRebateInfo 钱包返点信息
     */
    private void fillAccInfo(EnterWalletOrderTransactionDetailsRespVo detailsRespVo, WalletRebateInfo walletRebateInfo) {
        detailsRespVo.setAgentName(agentInfoMapper.selectById(walletRebateInfo.getAgentId()).getAgentName());
//        detailsRespVo.setAcctTypeId(walletRebateInfo.getAcctTypeId());
//        detailsRespVo.setAcctTypeName(acctTypeInfoMapper.selectById(walletRebateInfo.getAcctTypeId()).getAcctTypeName());
    }

    @Override
    @Transactional
    public Boolean saveTransRecord(SaveWalletTransRecordReqVo param) {

        QueryWalletTransferInfoReqVo reqVo = new QueryWalletTransferInfoReqVo();
        reqVo.setAcctId(param.getAcctId());
        reqVo.setTransferSerial(param.getTransferSerial());

        EnterWalletOrderRespVo enterWalletOrderRespVo = this.queryTransferInfo(reqVo);
        if (enterWalletOrderRespVo == null || enterWalletOrderRespVo.getErrorType() != null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易记录表已存在同转账编号的交易记录");
        }

        for (EnterWalletOrderTransferRecordRespVo transferRecordRespVo : enterWalletOrderRespVo.getTransferRecordList()) {
            //目标账户id
            Long subWalletId = transferRecordRespVo.getSubWalletId();

            //参数转换
            paramFitter(param, enterWalletOrderRespVo.getType(), subWalletId);

            //执行数据入库
            this.executeSaveRecord(transferRecordRespVo, param, enterWalletOrderRespVo.getType());
        }
        return true;
    }

    /**
     * 执行保存
     * @param transferRecord 转账记录
     * @param param 入参
     * @param type 交易类型 {@link TransferTypeEnum}
     */
    public void executeSaveRecord(EnterWalletOrderTransferRecordRespVo transferRecord, SaveWalletTransRecordReqVo param, Integer type) {

        List<EnterWalletOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();

        if (!ObjectUtil.equals(transferRecord.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_SUCCESS.getName())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "转账记录状态异常");
        }

        //交易金额
        BigDecimal amount = new BigDecimal(transferRecord.getAmount());
        //资金账户变更金额
        BigDecimal changeAmount = amount;

        if (type == TransferTypeEnum.RECHARGE.getType()) {
            //===============充值场景===============

            //交易明细
            EnterWalletOrderTransactionDetailsRespVo detailsRespVo = transactionDetailList.get(0);

            if (StringUtils.isBlank(transferRecord.getCustName()) || CollectionUtil.isEmpty(detailsRespVo.getPointInfoList())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单信息不完整，请补充后再补录该订单");
            }
            if (detailsRespVo.getPointInfoList().size() > 1 && StringUtils.isBlank(param.getFundAccountId())) {
                //未选择资金账户
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单信息不完整，请补充后再补录该订单");
            }
            //返点信息 只有一个资金账户就是默认取，有2个就是用户选择
            TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().size() == 1 ? detailsRespVo.getPointInfoList().get(0) :
                    detailsRespVo.getPointInfoList().stream().collect(Collectors.toMap(TransactionDetailsPointReqVo::getFundAccountId, Function.identity())).get(param.getFundAccountId());
            //前端传入的动态返点政策
            pointReqVo.setRebatePoint(param.getRebatePoint());
            //根据传入返点，重新计算实付金额
            pointReqVo.setPaymentAmount(ReturnPointUtil.getPostReturnAmount(pointReqVo.getRebateTypeName(), new BigDecimal(pointReqVo.getRebatePoint()), amount).toPlainString());

            //充值 资金账户用户自己选的时候 这里把选定的值放进去，后面会用
            detailsRespVo.getPointInfoList().clear();
            detailsRespVo.getPointInfoList().add(pointReqVo);

        } else if (type == TransferTypeEnum.REFUND.getType()) {
            //===============退款场景===============

            //是否正常订单（可以查询到交易明细就是正常单）
            if (CollectionUtil.isEmpty(transactionDetailList) && param.getTransactionDetailsReqVo() == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未补充退款单");
            }
            if (CollectionUtil.isEmpty(transactionDetailList)) {
                transactionDetailList = new ArrayList<>();
            }
            //补录信息
            if (param.getTransactionDetailsReqVo() != null) {
                transactionDetailList.addAll(this.findFillInfo(param.getTransactionDetailsReqVo()));
            }
            //判断明细交易金额 == 交易金额
            BigDecimal transactionAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getTransactionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (transactionAmount.compareTo(amount) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "明细中的交易金额相加需等于交易记录的交易金额");
            }

            //退款的实际到账金额取支付金额相加
            changeAmount = transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            changeAmount = changeAmount.abs();

        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "不支持转账类型");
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
            uuid = changeReserveAcct(fundAccountId,param.getTransferSerial(),transferRecord.getCustId(), changeAmount, type, pointInfo);
        }

        //2.保存交易记录和交易记录详情 返回交易记录id 此时转账记录的金额就是转账单金额（转账只算差额）
        String recordId = saveRecords(param.getTransferSerial(), type, transferRecord, getRemainAmount(fundAccountId), String.valueOf(param.getAcctId()));

        //开启改变资金账户余额
        if (ObjectUtil.equals(param.getChangeFundAccount(), 1)) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, String.valueOf(recordId));
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, recordId);
            customerBillMapper.update(customerBillUpdateWrapper);
        }
    }

    /**
     * 校验数据有效性（同一笔单（子单），退款记录的广告账户和资金账户应该是唯一）
     * @param transactionDetailList
     * @return
     */
    public boolean checkDataValidation(List<EnterWalletOrderTransactionDetailsRespVo> transactionDetailList) {
        long walletIdCount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(EnterWalletOrderTransactionDetailsRespVo::getWalletId).distinct().count();
        Long fundAccountIdCount = transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> x.getPointInfoList().get(0).getFundAccountId()).distinct().count();
        return walletIdCount == 1 && fundAccountIdCount == 1;
    }

    /**
     * 返回资金账户的剩余金额
     * @param fundAccountId 资金账户id
     * @return
     */
    public BigDecimal getRemainAmount(String fundAccountId){
        //剩余金额 （账户余额-垫款已用-已冻结）
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(fundAccountId);
        return customerReserveAcct.getActualAvailableAmount();
    }

    /**
     * 参数适配
     * @param param
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param subWalletId 子钱包id
     */
    public void paramFitter(SaveWalletTransRecordReqVo param, Integer type, Long subWalletId) {
        param.setFundAccountId(null);
        param.setRebatePoint(null);
        param.setTransactionDetailsReqVo(null);
        if (CollectionUtil.isNotEmpty(param.getPointReqVoListMap()) && param.getPointReqVoListMap().containsKey(subWalletId)) {
            List<TransactionDetailsPointReqVo> pointReqVoList = param.getPointReqVoListMap().get(subWalletId);
            if (type == TransferTypeEnum.RECHARGE.getType()) {
                //充值场景 填充资金账户ID
                param.setFundAccountId(pointReqVoList.get(0).getFundAccountId());
                //填充返点
                param.setRebatePoint(pointReqVoList.get(0).getRebatePoint());
            } else {

                //前端校验 这里必须是退款的记录

                //钱包ID去重数量
                List<Long> walletIds = pointReqVoList.stream().map(TransactionDetailsPointReqVo::getWalletId).distinct().collect(Collectors.toList());
                //资金账户ID去重数量
                List<String> fundAccountIds = pointReqVoList.stream().map(TransactionDetailsPointReqVo::getFundAccountId).distinct().collect(Collectors.toList());
                if (walletIds.size() != 1 || fundAccountIds.size() != 1) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据异常，补入退款记录钱包ID或资金账户ID不唯一");
                }

                pointReqVoList.forEach(x -> {
                    x.setFundAccountId(null);
                    x.setAdvertiserId(null);
                });

                TransactionWalletDetailsReqVo transactionDetailsReqVo = new TransactionWalletDetailsReqVo();
                transactionDetailsReqVo.setWalletId(walletIds.get(0));
                transactionDetailsReqVo.setFundAccountId(fundAccountIds.get(0));
                transactionDetailsReqVo.setPointReqVoList(pointReqVoList);

                param.setTransactionDetailsReqVo(transactionDetailsReqVo);
            }
        }
    }


    /**
     * 资金账户余额变更
     * @param fundAccountId 资金账户id
     * @param amount 变更金额（正数）
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param pointInfo 返点相关信息
     */
    public String changeReserveAcct(String fundAccountId,String transferSerial,String custId, BigDecimal amount, Integer type, TransactionDetailsPointReqVo pointInfo) {
        //这里自己生成uuid作为transNo，后面根据这个uuid来更新真正的uuid
        String uuid = String.valueOf(IdUtil.getSnowflake().nextId());
        //交易类型
        String tranType = type == TransferTypeEnum.RECHARGE.getType() ? ReserveTranType.ADV_RECHARGE.getCode() : type == TransferTypeEnum.REFUND.getType() ? ReserveTranType.REFUND_RESERVE.getCode() : ReserveTranType.TRANS_RESERVE.getCode();

        //充值需计算返点后金额，退款转账是在外面就已经计算好了
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            amount = ReturnPointUtil.getPostReturnAmount(pointInfo.getRebateTypeName(), new BigDecimal(pointInfo.getRebatePoint()), amount);
        }
        if (type != TransferTypeEnum.RECHARGE.getType()) {
            //===============资金账户加钱===============
            customerReserveAcctService.updateIncrTotalAmount(fundAccountId, amount, uuid, tranType);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount);
            customerBill.setTranId(uuid);
            customerBill.setTranNo(transferSerial);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_WALLET_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_WALLET_ORDER_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //查询备款账户可用金额
            GetReserveAmoutRespVo reserveAmount = reserveAcctCalculateService.getActualEffectiveAmount(fundAccountId);
            if (reserveAmount.getAvailableAmout().compareTo(amount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户余额不足，该笔充值单无法补录");
            }
            //===============资金账户扣钱===============
            customerReserveAcctService.updateReduceTotalAmount(fundAccountId, amount, uuid, tranType,Boolean.TRUE);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount.negate());
            customerBill.setTranId(uuid);
            customerBill.setTranNo(transferSerial);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_WALLET_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_WALLET_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        return uuid;
    }

    /**
     * 保存转账记录、转账明细 (转账记录的金额就是转账单金额（转账场景只算差额）)
     * @param transferSerial 交易编号
     * @param type 交易类型 {@link TransferTypeEnum}
     * @param transferRecord 支付记录
     * @param remainAmount 资金账户剩余金额
     * @param acctId 实际代理商id acct_type_info表acct_id
     */
    @Override
    public String saveRecords(String transferSerial, int type, EnterWalletOrderTransferRecordRespVo transferRecord, BigDecimal remainAmount, String acctId) {
        List<EnterWalletOrderTransactionDetailsRespVo> transactionDetailList = transferRecord.getChildren();
        String tranNo = transferSerial;

        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterWalletOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        TransactionDetailsPointReqVo pointReqVo = detailsRespVo.getPointInfoList().get(0);

        //转账记录
        WalletTransRecord transRecord = new WalletTransRecord();
        transRecord.setCustId(transferRecord.getCustId());
        transRecord.setAgentId(transferRecord.getAgentId());
        transRecord.setAcctTypeName(detailsRespVo.getAcctTypeName());
        transRecord.setAcctTypeId(detailsRespVo.getAcctTypeId());
        //代理商id acct_type_info表acct_id
        transRecord.setAcctId(acctId);
        transRecord.setTransNo(tranNo);
        transRecord.setTranVoucher(null);
        //交易金额
        transRecord.setAmount(new BigDecimal(transferRecord.getAmount()));
        //返点后金额 转账场景取退款记录实付金额
        if (type == TransferTypeEnum.TRANS.getType()) {
            transRecord.setRebateAmount(transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            transRecord.setRebateAmount(transactionDetailList.stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        transRecord.setRemainAmount(remainAmount);
        //充值时 返点政策和返点类型才赋值，因为关联的多条充值单返点和类型可能不同
        if (type == TransferTypeEnum.RECHARGE.getType()) {
            transRecord.setRebatePolicy(new BigDecimal(pointReqVo.getRebatePoint()));
            transRecord.setRebateTypeName(pointReqVo.getRebateTypeName());
        }
        transRecord.setCustomerReserveId(pointReqVo.getFundAccountId());

        transRecord.setTranInWalletId(transferRecord.getTransferIntoWalletId());
        transRecord.setTranInWalletName(transferRecord.getTransferIntoWalletName());
        transRecord.setTranOutWalletId(transferRecord.getTransferOutWalletId());
        transRecord.setTranOutWalletName(transferRecord.getTransferOutWalletName());
        transRecord.setTranType(type);
        transRecord.setTranTime(DateUtil.parse(transferRecord.getTransactionTime(), DateUtils.DATETIME_FORMAT));
        transRecord.setTranStatus(TransferStatusEnum.SUCCESS.getStatus());
        transRecord.setOrderType(2);
        walletTransRecordMapper.insert(transRecord);

        //保存转账明细记录
        List<WalletTransRecordDetail> transRecordDetailList = new ArrayList<>();
        WalletTransRecordDetail transRecordDetail = null;
        for (EnterWalletOrderTransactionDetailsRespVo respVo : transactionDetailList) {
            //返点、实付金额相关
            TransactionDetailsPointReqVo point = respVo.getPointInfoList().get(0);

            transRecordDetail = new WalletTransRecordDetail();
            transRecordDetail.setId(null);
            transRecordDetail.setCustId(transRecord.getCustId());
            transRecordDetail.setWalletId(respVo.getWalletId());
            transRecordDetail.setWalletName(respVo.getWalletName());
            transRecordDetail.setAcctTypeName(respVo.getAcctTypeName());
            transRecordDetail.setAcctTypeId(respVo.getAcctTypeId());
            transRecordDetail.setCustomerReserveName(point.getFundAccount());
            transRecordDetail.setCustomerReserveId(point.getFundAccountId());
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
            transRecordDetail.setTranOutId(respVo.getRelationTransNo());
            transRecordDetail.setTranId(transRecord.getId());
            transRecordDetail.setTranType(ObjectUtil.equal(respVo.getType(), TransferTypeEnum.RECHARGE.getName()) ? TransferTypeEnum.RECHARGE.getType() : TransferTypeEnum.REFUND.getType());
            transRecordDetail.setTranTime(transRecord.getTranTime());
            transRecordDetailList.add(transRecordDetail);
        }
        walletTransRecordDetailMapper.insert(transRecordDetailList);


        //保存资金类型记录
        List<WalletTransRecordCapitalDetail> capitalDetailList = new ArrayList<>();
        WalletTransRecordCapitalDetail capitalDetail = null;
        for (TransferCapital transferCapital : transferRecord.getTransferCapitalRecordList()) {
            capitalDetail = new WalletTransRecordCapitalDetail();
            capitalDetail.setAmount(transferCapital.getTransferAmount());
            capitalDetail.setTranCapitalType(transferCapital.getCapitalType());
            capitalDetail.setTranId(transRecord.getId());
            capitalDetail.setTranInWalletId(transferRecord.getTransferIntoWalletId());
            capitalDetail.setTranInWalletName(transferRecord.getTransferIntoWalletName());
            capitalDetail.setTranOutWalletId(transferRecord.getTransferOutWalletId());
            capitalDetail.setTranOutWalletName(transferRecord.getTransferOutWalletName());
            capitalDetail.setTranType(type);
            capitalDetail.setTranTime(transRecord.getTranTime());
            capitalDetail.setTranStatus(ObjectUtil.equal(transferCapital.getTransferStatus(), OceanTransferStatusEnum.TRANSFER_SUCCESS.getType()) ? TransferStatusEnum.SUCCESS.getStatus() : TransferStatusEnum.FAIL.getStatus());
            capitalDetail.setReason(transferCapital.getFailReason());
            capitalDetailList.add(capitalDetail);
        }
        walletTransRecordCapitalDetailMapper.insert(capitalDetailList);

        return transRecord.getId();
    }

    /**
     * 获取交易记录里的返点信息
     * @param type
     * @param transactionDetailList
     * @return
     */
    public TransactionDetailsPointReqVo getPointInfo(int type, List<EnterWalletOrderTransactionDetailsRespVo> transactionDetailList) {
        //交易明细里的一些账户分类信息，转账的时候取退款广告账户
        EnterWalletOrderTransactionDetailsRespVo detailsRespVo = type == TransferTypeEnum.RECHARGE.getType() ? transactionDetailList.get(0) : transactionDetailList.stream().filter(x -> ObjectUtil.equal(x.getType(), TransferTypeEnum.REFUND.getName())).findAny().get();
        //交易明细的返点信息
        return detailsRespVo.getPointInfoList().get(0);
    }


    @Override
    public void importSupplementExcel(String userId, Long corporateId, String fileName) {
        try {
            // 判断文件是否存在
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportSupplementTransRecordVo> importSupplementTransRecordVoList = ExcelUtils.readExcel(inputStream, ImportSupplementTransRecordVo.class, 1);
            if (CollectionUtils.isEmpty(importSupplementTransRecordVoList)) {
                return;
            }
            if (importSupplementTransRecordVoList.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }
            //队列排队处理导入
            Map<String,Object> importMap = new HashMap<>();
            importMap.put("userId", userId);
            importMap.put("corporateId", corporateId);
            importMap.put("fileName", fileName);
            importMap.put("importSupplementTransRecordVoList", JsonUtils.toJson(importSupplementTransRecordVoList));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_WALLET_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_WALLET_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
        }catch (BaseServiceException e){
            throw e;
        }catch (IOException e) {
            log.error("导入文件异常:", e);
        }
    }


    @Override
    public void doImportSupplementExcel(List<ImportSupplementTransRecordVo> importSupplementTransRecordVoList, String userId, Long corporateId, String fileName) {
        try{
            //去空格
            importSupplementTransRecordVoList.forEach(x -> TrimFieldsUtil.trimStringFields(x));

            //资金账户id
            List<String> customerReserveIdList = importSupplementTransRecordVoList.stream().map(ImportSupplementTransRecordVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, String> customerReserveMap = customerReserveAcctMapper.selectBatchIds(customerReserveIdList).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, CustomerReserveAcct::getCustId));

            //客户id
            List<String> custIdList = importSupplementTransRecordVoList.stream().map(ImportSupplementTransRecordVo::getCustId).distinct().collect(Collectors.toList());
            Set<String> custIdSet = customerInfoMapper.selectBatchIds(custIdList).stream().map(CustomerInfo::getId).collect(Collectors.toSet());

            //转账编号
            List<String> transNoList = importSupplementTransRecordVoList.stream().map(ImportSupplementTransRecordVo::getTransNo).distinct().collect(Collectors.toList());
            //<转账编号,转账记录id>
            Map<String, String> tranRecordMap = walletTransRecordMapper.selectList(new LambdaQueryWrapper<WalletTransRecord>().in(WalletTransRecord::getTransNo, transNoList)).stream().collect(Collectors.toMap(WalletTransRecord::getTransNo, WalletTransRecord::getId));

            //公司下的代理商
            List<Long> agentIds = accountInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, GlobalConstant.PLATFORM_OCEAN_ID);
            List<AgentConfigInfo> agentConfigInfos = agentConfigInfoMapper.selectList(new LambdaQueryWrapper<AgentConfigInfo>().in(AgentConfigInfo::getAgentId, agentIds).eq(AgentConfigInfo::getConfigTypeCode, "WALLET"));
            if (CollectionUtil.isEmpty(agentConfigInfos)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前公司下没有配置大钱包");
            }

            //大钱包信息
            Map<String, String> mainWalletMap = agentConfigInfos.stream().map(x -> new JSONObject(x.getConfig()))
                    .collect(Collectors.toMap(x -> x.getString("walletId"), x -> x.getString("walletName")));
            //子钱包信息
            Map<String, WalletAcctInfo> childrenWalletMap = walletAcctInfoMapper.selectList(new LambdaQueryWrapper<WalletAcctInfo>()
                    .in(WalletAcctInfo::getAgentId, agentIds)).stream().collect(Collectors.toMap(x -> String.valueOf(x.getWalletId()), x->x));
            if (CollectionUtil.isEmpty(childrenWalletMap)) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前公司下没有子钱包");
            }

            //失败记录
            List<ExportSupplementTransFailRecordVo> failRecordVoList = new ArrayList<>();
            for (ImportSupplementTransRecordVo transRecordVo : importSupplementTransRecordVoList) {
                if (StringUtils.isAnyBlank(transRecordVo.getTransNo(), transRecordVo.getTranOutAdvName(), transRecordVo.getTranOutAdvId(), transRecordVo.getTranInAdvName(), transRecordVo.getTranInAdvId(),
                        transRecordVo.getTranType(), transRecordVo.getTotalAmount(), transRecordVo.getPrepayGeneralAmount(), transRecordVo.getCreditBrandAmount(), transRecordVo.getTranSuccessTime(),
                        transRecordVo.getCustId(), transRecordVo.getCustomerReserveId(), transRecordVo.getChangeFundAccount())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                if (tranRecordMap.containsKey(transRecordVo.getTransNo())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "转账编号存在重复"));
                    continue;
                }
                if (!Arrays.asList("加款", "退款").contains(transRecordVo.getTranType())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "转账类型不存在"));
                    continue;
                }
                Long agentId = null;
                //充值-（大钱包-转出方，子钱包转入方）
                if (ObjectUtil.equals(transRecordVo.getTranType(), "加款")) {
                    if (!mainWalletMap.containsKey(transRecordVo.getTranOutAdvId()) || !ObjectUtil.equals(mainWalletMap.get(transRecordVo.getTranOutAdvId()), transRecordVo.getTranOutAdvName())) {
                        failRecordVoList.add(this.buildFailRecord(transRecordVo, "转出方信息有误"));
                        continue;
                    }
                    if (!childrenWalletMap.containsKey(transRecordVo.getTranInAdvId()) || !ObjectUtil.equals(childrenWalletMap.get(transRecordVo.getTranInAdvId()).getWalletName(), transRecordVo.getTranInAdvName())) {
                        failRecordVoList.add(this.buildFailRecord(transRecordVo, "转入方信息有误"));
                        continue;
                    }
                    agentId = childrenWalletMap.get(transRecordVo.getTranInAdvId()).getAgentId();
                }
                //退款-（大钱包-转入方，子钱包转出方）
                if (ObjectUtil.equals(transRecordVo.getTranType(), "退款")) {
                    if (!mainWalletMap.containsKey(transRecordVo.getTranInAdvId()) || !ObjectUtil.equals(mainWalletMap.get(transRecordVo.getTranInAdvId()), transRecordVo.getTranInAdvName())) {
                        failRecordVoList.add(this.buildFailRecord(transRecordVo, "转入方信息有误"));
                        continue;
                    }
                    if (!childrenWalletMap.containsKey(transRecordVo.getTranOutAdvId()) || !ObjectUtil.equals(childrenWalletMap.get(transRecordVo.getTranOutAdvId()).getWalletName(), transRecordVo.getTranOutAdvName())) {
                        failRecordVoList.add(this.buildFailRecord(transRecordVo, "转出方信息有误"));
                        continue;
                    }
                    agentId = childrenWalletMap.get(transRecordVo.getTranOutAdvId()).getAgentId();
                }
                if (!transRecordVo.getTotalAmount().matches("-?\\d+(\\.\\d+)?") || new BigDecimal(transRecordVo.getTotalAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "转账总金额必须大于0"));
                    continue;
                }
                if (!transRecordVo.getPrepayGeneralAmount().matches("-?\\d+(\\.\\d+)?") || new BigDecimal(transRecordVo.getPrepayGeneralAmount()).compareTo(BigDecimal.ZERO) < 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "预付金额不能小于0"));
                    continue;
                }
                if (!transRecordVo.getCreditBrandAmount().matches("-?\\d+(\\.\\d+)?") || new BigDecimal(transRecordVo.getCreditBrandAmount()).compareTo(BigDecimal.ZERO) < 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "授信金额不能小于0"));
                    continue;
                }
                if (new BigDecimal(transRecordVo.getTotalAmount()).compareTo(new BigDecimal(transRecordVo.getPrepayGeneralAmount()).add(new BigDecimal(transRecordVo.getCreditBrandAmount()))) != 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "总金额必须等于预付金额+授信金额"));
                    continue;
                }
                if (!isValidDateTime(transRecordVo.getTranSuccessTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "转账成功时间格式不符"));
                    continue;
                }
                if (!custIdSet.contains(transRecordVo.getCustId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "客户id不存在"));
                    continue;
                }
                if (!customerReserveMap.containsKey(transRecordVo.getCustomerReserveId()) || !ObjectUtil.equals(customerReserveMap.get(transRecordVo.getCustomerReserveId()), transRecordVo.getCustId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户id和客户不匹配"));
                    continue;
                }
                if (!Arrays.asList("是", "否").contains(transRecordVo.getChangeFundAccount())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "是否增减资金账户余额填写错误"));
                    continue;
                }
                transRecordVo.setAgentId(agentId);
                transRecordVo.setChangeFundAccount(ObjectUtil.equals(transRecordVo.getChangeFundAccount(), "是") ? "1" : "0");

                try {
                    //执行入库操作
                    WalletSupplementService proxy = (WalletSupplementService) AopContext.currentProxy();
                    proxy.extendSupplementTransSave(transRecordVo);
                } catch (Exception e) {
                    e.printStackTrace();
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {
                String savePath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/";
                File saveFile = new File(savePath + saveFileName);
                FileOutputStream outputStream = new FileOutputStream(saveFile);
                ExcelUtils.writeExcel(failRecordVoList, ExportSupplementTransFailRecordVo.class, outputStream);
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
            content.append("文件总数量: ").append(importSupplementTransRecordVoList.size()).append("\n");
            content.append("上传成功: ").append(importSupplementTransRecordVoList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "钱包交易记录导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("钱包交易记录导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }

    /**
     * 构建失败记录
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportSupplementTransFailRecordVo buildFailRecord(ImportSupplementTransRecordVo recordVo, String failReason) {
        ExportSupplementTransFailRecordVo exportSupplementTransFailRecordVo = BeanUtil.copyProperties(recordVo, ExportSupplementTransFailRecordVo.class);
        exportSupplementTransFailRecordVo.setFailReason(failReason);
        return exportSupplementTransFailRecordVo;
    }

    /**
     * 校验字符串是否符合指定的日期时间格式 yyyy-MM-dd HH:mm:ss
     * @param dateStr 要校验的字符串
     * @return 如果字符串符合格式返回true，否则返回false
     */
    public static boolean isValidDateTime(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try {
            LocalDateTime.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }


    /**
     * 写入录入的订单信息
     * @param transRecordVo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void extendSupplementTransSave(ImportSupplementTransRecordVo transRecordVo) {

        TransferTypeEnum typeEnum = ObjectUtil.equals(transRecordVo.getTranType(), "加款") ? TransferTypeEnum.RECHARGE : TransferTypeEnum.REFUND;
        String subWalletId = typeEnum == TransferTypeEnum.RECHARGE ? transRecordVo.getTranInAdvId() : transRecordVo.getTranOutAdvId();

        EnterWalletOrderTransferRecordRespVo transferRecord = new EnterWalletOrderTransferRecordRespVo();
        transferRecord.setCustId(transRecordVo.getCustId());
        transferRecord.setAgentId(transRecordVo.getAgentId());
        transferRecord.setAmount(transRecordVo.getTotalAmount());
        transferRecord.setTransferIntoWalletId(Long.valueOf(transRecordVo.getTranInAdvId()));
        transferRecord.setTransferIntoWalletName(transRecordVo.getTranInAdvName());
        transferRecord.setTransferOutWalletId(Long.valueOf(transRecordVo.getTranOutAdvId()));
        transferRecord.setTransferOutWalletName(transRecordVo.getTranOutAdvName());
        transferRecord.setTransactionTime(transRecordVo.getTranSuccessTime());
        transferRecord.setChildren(this.buildDetails(typeEnum, null,transRecordVo.getCustomerReserveId(), Long.valueOf(subWalletId), transferRecord, new HashMap<>()));

        if (CollectionUtil.isEmpty(transferRecord.getChildren())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "没有可用于退款的充值单");
        }

        //实际交易金额 充值时就是交易金额
        BigDecimal changeAmount = new BigDecimal(transRecordVo.getTotalAmount());

        //退款时 金额校验
        if (typeEnum == TransferTypeEnum.REFUND) {
            //判断明细交易金额 == 交易金额
            BigDecimal transactionAmount = transferRecord.getChildren().stream().map(x -> new BigDecimal(x.getTransactionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (transactionAmount.compareTo(new BigDecimal(transferRecord.getAmount())) != 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "明细中的交易金额相加需等于交易记录的交易金额");
            }

            //退款的实际到账金额取支付金额相加
            changeAmount = transferRecord.getChildren().stream().map(x -> new BigDecimal(x.getPointInfoList().get(0).getPaymentAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            changeAmount = changeAmount.abs();
        }

        Map<String, BigDecimal> amountMap = new HashMap<>();
        amountMap.put(OceanTransferCapitalTypeEnum.PREPAY_GENERAL.getType(), new BigDecimal(transRecordVo.getPrepayGeneralAmount()));
        amountMap.put(OceanTransferCapitalTypeEnum.CREDIT_GENERAL.getType(), new BigDecimal(transRecordVo.getCreditBrandAmount()));

        List<TransferCapital> transferCapitalRecordList = new ArrayList<>();
        TransferCapital transferCapital = null;
        for (Map.Entry<String, BigDecimal> entry : amountMap.entrySet()) {
            if (entry.getValue().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            transferCapital = new TransferCapital();
            transferCapital.setCapitalType(entry.getKey());
            transferCapital.setTransferAmount(entry.getValue());
            transferCapital.setTransferStatus(OceanTransferStatusEnum.TRANSFER_SUCCESS.getType());
            transferCapitalRecordList.add(transferCapital);
        }
        transferRecord.setTransferCapitalRecordList(transferCapitalRecordList);

        String uuid = null;
        //开启改变资金账户余额
        if (ObjectUtil.equals(transRecordVo.getChangeFundAccount(), "1")) {
            //1.变更资金账户余额，返回uuid(唯一值，和id类型)  此时资金账户的交易金额就是真实变更金额（转账只算差额）
            TransactionDetailsPointReqVo pointInfo = getPointInfo(typeEnum.getType(), transferRecord.getChildren());
            uuid = changeReserveAcct(transRecordVo.getCustomerReserveId(),transRecordVo.getTransNo(),transferRecord.getCustId(), changeAmount, typeEnum.getType(), pointInfo);
        }

        //2.保存交易记录和交易记录详情 返回交易记录id 此时转账记录的金额就是转账单金额（转账只算差额）
        WalletSupplementService proxy = (WalletSupplementService) AopContext.currentProxy();
        String recordId = proxy.saveRecords(transRecordVo.getTransNo(), typeEnum.getType(), transferRecord, getRemainAmount(transRecordVo.getCustomerReserveId()), null);

        //开启改变资金账户余额
        if (ObjectUtil.equals(transRecordVo.getChangeFundAccount(), "1")) {
            //3.更新交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, String.valueOf(recordId));
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, recordId);
            customerBillMapper.update(customerBillUpdateWrapper);
        }
    }



}

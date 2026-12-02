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
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.service.ocean.TransRecordSecondaryService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.ReturnPointUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.TransRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.req.TransRecordSecondaryReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 二代交易记录 服务实现类
 *
 * @author zengzhewen
 * @since 2025-07-18
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransRecordSecondaryServiceImpl extends ServiceImpl<TransRecordSecondaryMapper, TransRecordSecondary> implements TransRecordSecondaryService {
    private final AgentInfoMapper agentInfoMapper;

    private final CustomerInfoMapper customersMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    private final BaseConfig baseConfig;

    private final SysUserMapper sysUserMapper;

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;


    private final RabbitTemplate rabbitTemplate;


    private final CustomerBillMapper customerBillMapper;

    /**
     * 二代订单对应资金变更记录的交易编号前缀
     */
    private static final String PREFIX = "se";

    /**
     * 巨量行业信息
     */
    private static final Map<String, Map<String, List<String>>> OCEAN_MAP = new HashMap<String, Map<String, List<String>>>() {{
        put("ad", new HashMap<String, List<String>>() {{
            put("industry", Arrays.asList("竞价一类,竞价二类,竞价三类,竞价四类,竞价五类,竞价六类,竞价七类,竞价八类,竞价九类,竞价十类,汽车竞价一类,汽车竞价二类,汽车竞价三类".split(",")));
            put("systemTag", Arrays.asList("自运营,走量,收量".split(",")));
        }});
        put("千川", new HashMap<String, List<String>>() {{
            put("industry", Arrays.asList("通用分类".split(",")));
            put("systemTag", Arrays.asList("白牌自运营,白牌走量,白牌收量,品牌自运营,品牌走量,品牌收量".split(",")));
        }});
        put("本地推", new HashMap<String, List<String>>() {{
            put("industry", Arrays.asList("竞价一类,竞价二类,竞价三类,竞价四类,竞价五类,竞价六类,竞价七类,竞价八类,竞价九类,竞价十类,汽车竞价一类,汽车竞价二类,汽车竞价三类".split(",")));
            put("systemTag", Arrays.asList("自运营,走量,收量".split(",")));
        }});
    }};


    @Override
    public boolean saveRecord(TransRecordSecondaryReqVo param) {
        this.paramVerification(param);

        AgentInfo agentInfo = agentInfoMapper.selectById(param.getAgentId());
        if (agentInfo == null || !ObjectUtil.equal(agentInfo.getCorporateId(), param.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不属于当前公司");
        }
        if ((ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_OCEAN_ID) || ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) && agentInfo.getAgentType() != 2) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "巨量、小红书平台代理商只能是二级");
        }

        CustomerInfo customerInfo = customersMapper.selectById(param.getCustId());
        if (customerInfo == null || !ObjectUtil.equal(customerInfo.getCorporateId(), param.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户不属于当前公司");
        }

        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(param.getCustomerReserveId());
        if (customerReserveAcct == null || !ObjectUtil.equal(customerReserveAcct.getCustId(), customerInfo.getId())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不属于该客户");
        }

        //执行保存
        return this.executeSaveRecord(param);
    }

    @Override
    public Page<TransRecordSecondaryPageRespVo> pageList(TransRecordSecondaryPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);
        Page<TransRecordSecondary> secondaryPage = baseMapper.pageList(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(secondaryPage.getRecords())) {
            return new Page<>(param.getPageIndex(), param.getPageSize());
        }

        List<String> custIds = secondaryPage.getRecords().stream().map(TransRecordSecondary::getCustId).distinct().collect(Collectors.toList());
        List<String> customerReserveIds = secondaryPage.getRecords().stream().map(TransRecordSecondary::getCustomerReserveId).distinct().collect(Collectors.toList());
        List<Long> agentIds = secondaryPage.getRecords().stream().map(TransRecordSecondary::getAgentId).distinct().collect(Collectors.toList());
        List<String> createByIds = secondaryPage.getRecords().stream().map(TransRecordSecondary::getCreateBy).distinct().collect(Collectors.toList());

        Map<String, String> custInfoMap = CollectionUtil.isNotEmpty(custIds) ? customersMapper.selectBatchIds(custIds).stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName)) : Collections.EMPTY_MAP;
        Map<String, String> customerReserveMap = CollectionUtil.isNotEmpty(customerReserveIds) ? customerReserveAcctMapper.queryByIds(customerReserveIds).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, CustomerReserveAcct::getName)) : Collections.EMPTY_MAP;
        Map<Long, String> agentMap = CollectionUtil.isNotEmpty(agentIds) ? agentInfoMapper.selectBatchIds(agentIds).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName)) : Collections.EMPTY_MAP;
        Map<String, String> userMap = CollectionUtil.isNotEmpty(createByIds) ? sysUserMapper.selectBatchIds(createByIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName)) : Collections.EMPTY_MAP;

        List<TransRecordSecondaryPageRespVo> pageRespVoList = BeanUtil.copyToList(secondaryPage.getRecords(), TransRecordSecondaryPageRespVo.class);
        for (TransRecordSecondaryPageRespVo respVo : pageRespVoList) {
            respVo.setTranTypeName(ObjectUtil.equal(respVo.getTranType(), 1) ? "充值" : "退款");
            respVo.setAgentName(agentMap.get(respVo.getAgentId()));
            respVo.setCustName(custInfoMap.get(respVo.getCustId()));
            respVo.setCustomerReserveName(customerReserveMap.get(respVo.getCustomerReserveId()));
            respVo.setCreatedName(userMap.get(respVo.getCreateBy()));
        }

        Page<TransRecordSecondaryPageRespVo> retPage = new Page<>(param.getPageIndex(), param.getPageSize());
        retPage.setTotal(secondaryPage.getTotal());
        retPage.setRecords(pageRespVoList);
        return retPage;
    }

    @Override
    public boolean executeSaveRecord(TransRecordSecondaryReqVo param) {
        //计算返点后金额
        BigDecimal amount = ReturnPointUtil.getPostReturnAmount(param.getRebateTypeName(), param.getRebatePolicy(), param.getTranAmount());

        //开启改变资金账户余额
        String uuid = null;
        if (ObjectUtil.equal(param.getChangeReserve(), 1)) {
            //1、变更资金账户余额，返回uuid(唯一值，和id类型)
            uuid = this.changeReserveAcct(param.getCustomerReserveId(),param.getCustId(),param.getPlatformId(), amount, param.getTranType());
        }

        //2、保存二代交易记录
        TransRecordSecondary transRecordSecondary = BeanUtil.copyProperties(param, TransRecordSecondary.class);
        transRecordSecondary.setRebateAmount(ObjectUtil.equal(param.getTranType(), 1) ? amount.negate() : amount);
        transRecordSecondary.setCreateBy(param.getUserId());
        baseMapper.insert(transRecordSecondary);

        if (ObjectUtil.equal(param.getChangeReserve(), 1)) {
            //3.更新二代交易记录id到资金变更记录里
            LambdaUpdateWrapper<CustomerReserveAcctTranDetail> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper.eq(CustomerReserveAcctTranDetail::getTranNo, uuid);
            lambdaUpdateWrapper.set(CustomerReserveAcctTranDetail::getTranNo, PREFIX + transRecordSecondary.getId());
            customerReserveAcctTranDetailMapper.update(lambdaUpdateWrapper);

            //4.更新资金变更记录id
            LambdaUpdateWrapper<CustomerBill> customerBillUpdateWrapper = new LambdaUpdateWrapper<>();
            customerBillUpdateWrapper.eq(CustomerBill::getTranId, uuid);
            customerBillUpdateWrapper.set(CustomerBill::getTranId, PREFIX + transRecordSecondary.getId());
            customerBillUpdateWrapper.set(CustomerBill::getTranNo, PREFIX + transRecordSecondary.getId());
            customerBillMapper.update(customerBillUpdateWrapper);
        }
        return true;
    }


    /**
     * 资金账户余额变更
     * @param fundAccountId 资金账户id
     * @param amount 计算返点后的金额
     * @param type
     * @return
     */
    public String changeReserveAcct(String fundAccountId,String custId,String platformId, BigDecimal amount, Integer type) {
        //这里自己生成uuid作为transNo，后面根据这个uuid来更新真正的uuid
        String uuid = String.valueOf(IdUtil.getSnowflake().nextId());
        //交易类型
        String tranType = type == TransferTypeEnum.RECHARGE.getType() ? ReserveTranType.ADV_RECHARGE.getCode() : ReserveTranType.REFUND_RESERVE.getCode();


        if (type == TransferTypeEnum.REFUND.getType()) {
            //退款
            //===============资金账户加钱===============
            reserveAcctCalculateService.incrTotalAmount(fundAccountId, amount, uuid, tranType);
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount);
            customerBill.setTranId(uuid);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_SECOND_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_SECOND_ORDER_INCRE.getCode());
            customerBill.setPlatformId(platformId);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //充值
            //查询备款账户可用金额
            GetReserveAmoutRespVo reserveAmount = reserveAcctCalculateService.getActualEffectiveAmount(fundAccountId);
            if (reserveAmount.getAvailableAmout().compareTo(amount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法录入二代订单 资金账户余额不足");
            }
            //===============资金账户扣钱===============
            reserveAcctCalculateService.reduceTotalAmount(fundAccountId, amount, uuid, tranType, Boolean.FALSE);
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(custId);
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount.negate());
            customerBill.setTranId(uuid);
            customerBill.setReserveFundId(fundAccountId);
            customerBill.setTranContent(BillType.SUPPLEMENT_SECOND_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.SUPPLEMENT_SECOND_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(platformId);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        return uuid;
    }

    /**
     * 参数校验
     * @param param
     */
    public void paramVerification(TransRecordSecondaryReqVo param) {
        if (!param.getAccountId().matches("^[a-zA-Z0-9]+$")) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户ID只能是数字和字母");
        }
        if (param.getTranAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易金额只能为正数");
        }
        if (param.getRebatePolicy().compareTo(BigDecimal.ZERO) < 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "返点政策不能为负数");
        }
        if (ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_OCEAN_ID)) {
            if (StringUtils.isBlank(param.getAcctTypeName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不能为空");
            }
            if (StringUtils.isBlank(param.getIndustryClassName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "行业分类不能为空");
            }
            if (StringUtils.isBlank(param.getSystemTagName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "系统标签不能为空");
            }
        } else if (ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_KUAISHOU_ID)) {
            if (StringUtils.isBlank(param.getAcctTypeName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户分类不能为空");
            }
        } else if (ObjectUtil.equal(param.getPlatformId(), GlobalConstant.PLATFORM_TENCENT_ID)) {
            if (StringUtils.isBlank(param.getIndustryClassName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "行业分类不能为空");
            }
            if (StringUtils.isBlank(param.getIndustryPlatformName())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "行业平台不能为空");
            }
        }

        if (param.getTranTime().after(new Date())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "交易时间不能在当前时间之前");
        }

        //校验特殊字段
        String errorInfo = this.checkSpecialField(param.getPlatformId(), param.getAcctTypeName(), param.getIndustryClassName(), param.getIndustryPlatformName(), param.getSystemTagName());
        if (StringUtils.isNotBlank(errorInfo)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), errorInfo);
        }
    }

    @Override
    public void importExcel(String userId, Long corporateId, String fileName, String platformId) {
        try {
            //广告账户上传接口地址
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());

            if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
                List <ImportTransRecordSecondaryByOceanRespVo> importList = ExcelUtils.readExcel(inputStream, ImportTransRecordSecondaryByOceanRespVo.class, 1);

                if (CollectionUtils.isEmpty(importList)) {
                    throw new BaseServiceException(ExceptionEnum.FILE_EMPTY_ERROR);
                }

                //操作时间正序
                importList = importList.stream().sorted(Comparator.comparing(ImportTransRecordSecondaryByOceanRespVo::getTranTime)).collect(Collectors.toList());
                if (importList.size() > 2000) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
                }
                //队列排队处理导入
                Map<String,Object> importMap = new HashMap<>();
                importMap.put("userId", userId);
                importMap.put("corporateId", corporateId);
                importMap.put("fileName", fileName);
                importMap.put("platformId", platformId);
                importMap.put("importList", JsonUtils.toJson(importList));
                rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
            } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                List<ImportTransRecordSecondaryByKwaiRespVo> importList = ExcelUtils.readExcel(inputStream, ImportTransRecordSecondaryByKwaiRespVo.class, 1);

                if (CollectionUtils.isEmpty(importList)) {
                    throw new BaseServiceException(ExceptionEnum.FILE_EMPTY_ERROR);
                }
                //操作时间正序
                importList = importList.stream().sorted(Comparator.comparing(ImportTransRecordSecondaryByKwaiRespVo::getTranTime)).collect(Collectors.toList());
                if (importList.size() > 2000) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
                }
                //队列排队处理导入
                Map<String,Object> importMap = new HashMap<>();
                importMap.put("userId", userId);
                importMap.put("corporateId", corporateId);
                importMap.put("fileName", fileName);
                importMap.put("platformId", platformId);
                importMap.put("importList", JsonUtils.toJson(importList));
                rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
            } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
                List<ImportTransRecordSecondaryByTencentRespVo> importList = ExcelUtils.readExcel(inputStream, ImportTransRecordSecondaryByTencentRespVo.class, 1);

                if (CollectionUtils.isEmpty(importList)) {
                    throw new BaseServiceException(ExceptionEnum.FILE_EMPTY_ERROR);
                }
                //操作时间正序
                importList = importList.stream().sorted(Comparator.comparing(ImportTransRecordSecondaryByTencentRespVo::getTranTime)).collect(Collectors.toList());
                if (importList.size() > 2000) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
                }
                //队列排队处理导入
                Map<String,Object> importMap = new HashMap<>();
                importMap.put("userId", userId);
                importMap.put("corporateId", corporateId);
                importMap.put("fileName", fileName);
                importMap.put("platformId", platformId);
                importMap.put("importList", JsonUtils.toJson(importList));
                rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
            } else {
                List<ImportTransRecordSecondaryCommonRespVo> importList = ExcelUtils.readExcel(inputStream, ImportTransRecordSecondaryCommonRespVo.class, 1);

                if (CollectionUtils.isEmpty(importList)) {
                    throw new BaseServiceException(ExceptionEnum.FILE_EMPTY_ERROR);
                }
                //操作时间正序
                importList = importList.stream().sorted(Comparator.comparing(ImportTransRecordSecondaryCommonRespVo::getTranTime)).collect(Collectors.toList());
                if (importList.size() > 2000) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
                }
                //队列排队处理导入
                Map<String,Object> importMap = new HashMap<>();
                importMap.put("userId", userId);
                importMap.put("corporateId", corporateId);
                importMap.put("fileName", fileName);
                importMap.put("platformId", platformId);
                importMap.put("importList", JsonUtils.toJson(importList));
                rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_EXCHANGE, RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_ROUTING_KEY, JsonUtils.toJson(importMap));
            }
        }catch (BaseServiceException e){
            throw e;
        }catch (IOException e) {
            log.error("导入文件异常:", e);
        }
    }

    @Override
    public void doImportOceanExcel(List<ImportTransRecordSecondaryByOceanRespVo> importList, String userId, Long corporateId, String fileName, String platformId) {
        try{
            //去空格
            importList.forEach(x -> TrimFieldsUtil.trimStringFields(x));
            //代理商信息
            Map<String, AgentInfo> agentInfoMap = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                    .eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getPlatformId, platformId)).stream().collect(Collectors.toMap(AgentInfo::getAgentName, Function.identity()));
            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customersMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getId, Function.identity()));
            //资金账户
            List<String> customerReserveIdList = importList.stream().map(ImportTransRecordSecondaryByOceanRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = customerReserveAcctMapper.selectBatchIds(customerReserveIdList).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

            //失败记录
            List<ExportSecondaryOrderFailRecordVo> failRecordVoList = new ArrayList<>();
            TransRecordSecondaryReqVo transRecordSecondaryReqVo = null;

            List<ImportTransRecordSecondaryRespVo> list = BeanUtil.copyToList(importList, ImportTransRecordSecondaryRespVo.class);

            for (ImportTransRecordSecondaryRespVo transRecordVo : list) {
                if (org.apache.commons.lang3.StringUtils.isAnyBlank(transRecordVo.getTranTime(), transRecordVo.getTranType(), transRecordVo.getAgentName(), transRecordVo.getCustId(), transRecordVo.getCustomerReserveId(),
                        transRecordVo.getAccountId(), transRecordVo.getTranAmount(), transRecordVo.getRebateTypeName(), transRecordVo.getRebatePolicy(), transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                //处理差异字段
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) && StringUtils.isAnyBlank(transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getSystemTagName()))
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID) && StringUtils.isBlank(transRecordVo.getAcctTypeName())
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID) && StringUtils.isAnyBlank(transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }

                if (!isValidDate(transRecordVo.getTranTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易时间格式异常"));
                    continue;
                }
                if (!Arrays.asList("充值", "退款").contains(transRecordVo.getTranType())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易类型填写错误"));
                    continue;
                }
                if (!agentInfoMap.containsKey(transRecordVo.getAgentName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属代理商不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(agentInfoMap.get(transRecordVo.getAgentName()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不属于当前公司");
                }
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) && agentInfoMap.get(transRecordVo.getAgentName()).getAgentType() == 1) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "巨量、小红书平台代理商只能是二级"));
                    continue;
                }
                if (!customerInfoMap.containsKey(transRecordVo.getCustId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属客户不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(customerInfoMap.get(transRecordVo.getCustId()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户不属于当前公司");
                }
                if (!customerReserveAcctMap.containsKey(transRecordVo.getCustomerReserveId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户ID不存在"));
                    continue;
                }

                String custId = transRecordVo.getCustId();
                String custIdByReserveAcct = customerReserveAcctMap.get(transRecordVo.getCustomerReserveId()).getCustId();
                if (!Objects.equals(custId, custIdByReserveAcct)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不属于当前客户"));
                    continue;
                }
                if (!transRecordVo.getAccountId().matches("^[a-zA-Z0-9]+$")) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "账户ID只能是数字和字母"));
                    continue;
                }

                //校验特殊字段
                String errorInfo = this.checkSpecialField(platformId, transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName(), transRecordVo.getSystemTagName());
                if (StringUtils.isNotBlank(errorInfo)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, errorInfo));
                    continue;
                }

                if (new BigDecimal(transRecordVo.getTranAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易金额不能小于0"));
                    continue;
                }
                if (!Arrays.asList("返点-现金点", "返点-货点", "服务费-总金额", "服务费-充值金额").contains(transRecordVo.getRebateTypeName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点类型填写错误"));
                    continue;
                }
                if (new BigDecimal(transRecordVo.getRebatePolicy()).compareTo(BigDecimal.ZERO) < 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点政策不能小于0"));
                    continue;
                }
                if (!Arrays.asList("是", "否").contains(transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "是否增减资金账户余额填写错误"));
                    continue;
                }

                try {
                    transRecordSecondaryReqVo = new TransRecordSecondaryReqVo();
                    transRecordSecondaryReqVo.setPlatformId(platformId);
                    transRecordSecondaryReqVo.setCorporateId(corporateId);
                    transRecordSecondaryReqVo.setTranType(ObjectUtil.equal(transRecordVo.getTranType(), "充值") ? 1 : 2);
                    transRecordSecondaryReqVo.setAgentId(agentInfoMap.get(transRecordVo.getAgentName()).getId());
                    transRecordSecondaryReqVo.setCustId(transRecordVo.getCustId());
                    transRecordSecondaryReqVo.setCustomerReserveId(transRecordVo.getCustomerReserveId());
                    transRecordSecondaryReqVo.setAccountId(transRecordVo.getAccountId());
                    transRecordSecondaryReqVo.setAccountName(transRecordVo.getAccountName());
                    transRecordSecondaryReqVo.setTranTime(DateUtil.parseDateTime(transRecordVo.getTranTime()));
                    transRecordSecondaryReqVo.setTranAmount(new BigDecimal(transRecordVo.getTranAmount()));
                    transRecordSecondaryReqVo.setRebateTypeName(transRecordVo.getRebateTypeName());
                    transRecordSecondaryReqVo.setRebatePolicy(new BigDecimal(transRecordVo.getRebatePolicy()));
                    transRecordSecondaryReqVo.setRemark(transRecordVo.getRemark());
                    transRecordSecondaryReqVo.setChangeReserve(ObjectUtil.equal(transRecordVo.getChangeReserve(), "是") ? 1 : 0);
                    transRecordSecondaryReqVo.setAcctTypeName(transRecordVo.getAcctTypeName());
                    transRecordSecondaryReqVo.setIndustryClassName(transRecordVo.getIndustryClassName());
                    transRecordSecondaryReqVo.setIndustryPlatformName(transRecordVo.getIndustryPlatformName());
                    transRecordSecondaryReqVo.setSystemTagName(transRecordVo.getSystemTagName());
                    transRecordSecondaryReqVo.setUserId(userId);

                    // 通过代理对象调用方法
                    TransRecordSecondaryService proxy = (TransRecordSecondaryService) AopContext.currentProxy();
                    proxy.executeSaveRecord(transRecordSecondaryReqVo);
                } catch (Exception e) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {

                //动态忽略字段
                List<String> excludeFields = new ArrayList<>();
                if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
                    excludeFields = Arrays.asList("industryPlatformName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                    excludeFields = Arrays.asList("industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,systemTagName".split(","));
                }

                uploadUrl = this.uploadExcel(failRecordVoList, ExportSecondaryOrderFailRecordVo.class, excludeFields);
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
            content.append("文件总数量: ").append(importList.size()).append("\n");
            content.append("上传成功: ").append(importList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "二代订单导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("二代订单导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }


    @Override
    public void doImportKwaiExcel(List<ImportTransRecordSecondaryByKwaiRespVo> importList, String userId, Long corporateId, String fileName, String platformId) {
        try{
            //去空格
            importList.forEach(x -> TrimFieldsUtil.trimStringFields(x));
            //代理商信息
            Map<String, AgentInfo> agentInfoMap = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                    .eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getPlatformId, platformId)).stream().collect(Collectors.toMap(AgentInfo::getAgentName, Function.identity()));
            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customersMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getId, Function.identity()));
            //资金账户
            List<String> customerReserveIdList = importList.stream().map(ImportTransRecordSecondaryByKwaiRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = customerReserveAcctMapper.selectBatchIds(customerReserveIdList).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

            //失败记录
            List<ExportSecondaryOrderFailRecordVo> failRecordVoList = new ArrayList<>();
            TransRecordSecondaryReqVo transRecordSecondaryReqVo = null;

            List<ImportTransRecordSecondaryRespVo> list = BeanUtil.copyToList(importList, ImportTransRecordSecondaryRespVo.class);

            for (ImportTransRecordSecondaryRespVo transRecordVo : list) {
                if (org.apache.commons.lang3.StringUtils.isAnyBlank(transRecordVo.getTranTime(), transRecordVo.getTranType(), transRecordVo.getAgentName(), transRecordVo.getCustId(), transRecordVo.getCustomerReserveId(),
                        transRecordVo.getAccountId(), transRecordVo.getTranAmount(), transRecordVo.getRebateTypeName(), transRecordVo.getRebatePolicy(), transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                //处理差异字段
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) && StringUtils.isAnyBlank(transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getSystemTagName()))
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID) && StringUtils.isBlank(transRecordVo.getAcctTypeName())
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID) && StringUtils.isAnyBlank(transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }

                if (!isValidDate(transRecordVo.getTranTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易时间格式异常"));
                    continue;
                }
                if (!Arrays.asList("充值", "退款").contains(transRecordVo.getTranType())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易类型填写错误"));
                    continue;
                }
                if (!agentInfoMap.containsKey(transRecordVo.getAgentName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属代理商不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(agentInfoMap.get(transRecordVo.getAgentName()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不属于当前公司");
                }
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) && agentInfoMap.get(transRecordVo.getAgentName()).getAgentType() == 1) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "巨量、小红书平台代理商只能是二级"));
                    continue;
                }
                if (!customerInfoMap.containsKey(transRecordVo.getCustId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属客户不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(customerInfoMap.get(transRecordVo.getCustId()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户不属于当前公司");
                }
                if (!customerReserveAcctMap.containsKey(transRecordVo.getCustomerReserveId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户ID不存在"));
                    continue;
                }

                String custId = transRecordVo.getCustId();
                String custIdByReserveAcct = customerReserveAcctMap.get(transRecordVo.getCustomerReserveId()).getCustId();
                if (!Objects.equals(custId, custIdByReserveAcct)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不属于当前客户"));
                    continue;
                }
                if (!transRecordVo.getAccountId().matches("^[a-zA-Z0-9]+$")) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "账户ID只能是数字和字母"));
                    continue;
                }

                //校验特殊字段
                String errorInfo = this.checkSpecialField(platformId, transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName(), transRecordVo.getSystemTagName());
                if (StringUtils.isNotBlank(errorInfo)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, errorInfo));
                    continue;
                }

                if (new BigDecimal(transRecordVo.getTranAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易金额不能小于0"));
                    continue;
                }
                if (!Arrays.asList("返点-现金点", "返点-货点", "服务费-总金额", "服务费-充值金额").contains(transRecordVo.getRebateTypeName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点类型填写错误"));
                    continue;
                }
                if (new BigDecimal(transRecordVo.getRebatePolicy()).compareTo(BigDecimal.ZERO) < 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点政策不能小于0"));
                    continue;
                }
                if (!Arrays.asList("是", "否").contains(transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "是否增减资金账户余额填写错误"));
                    continue;
                }

                try {
                    transRecordSecondaryReqVo = new TransRecordSecondaryReqVo();
                    transRecordSecondaryReqVo.setPlatformId(platformId);
                    transRecordSecondaryReqVo.setCorporateId(corporateId);
                    transRecordSecondaryReqVo.setTranType(ObjectUtil.equal(transRecordVo.getTranType(), "充值") ? 1 : 2);
                    transRecordSecondaryReqVo.setAgentId(agentInfoMap.get(transRecordVo.getAgentName()).getId());
                    transRecordSecondaryReqVo.setCustId(transRecordVo.getCustId());
                    transRecordSecondaryReqVo.setCustomerReserveId(transRecordVo.getCustomerReserveId());
                    transRecordSecondaryReqVo.setAccountId(transRecordVo.getAccountId());
                    transRecordSecondaryReqVo.setAccountName(transRecordVo.getAccountName());
                    transRecordSecondaryReqVo.setTranTime(DateUtil.parseDateTime(transRecordVo.getTranTime()));
                    transRecordSecondaryReqVo.setTranAmount(new BigDecimal(transRecordVo.getTranAmount()));
                    transRecordSecondaryReqVo.setRebateTypeName(transRecordVo.getRebateTypeName());
                    transRecordSecondaryReqVo.setRebatePolicy(new BigDecimal(transRecordVo.getRebatePolicy()));
                    transRecordSecondaryReqVo.setRemark(transRecordVo.getRemark());
                    transRecordSecondaryReqVo.setChangeReserve(ObjectUtil.equal(transRecordVo.getChangeReserve(), "是") ? 1 : 0);
                    transRecordSecondaryReqVo.setAcctTypeName(transRecordVo.getAcctTypeName());
                    transRecordSecondaryReqVo.setIndustryClassName(transRecordVo.getIndustryClassName());
                    transRecordSecondaryReqVo.setIndustryPlatformName(transRecordVo.getIndustryPlatformName());
                    transRecordSecondaryReqVo.setSystemTagName(transRecordVo.getSystemTagName());
                    transRecordSecondaryReqVo.setUserId(userId);

                    // 通过代理对象调用方法
                    TransRecordSecondaryService proxy = (TransRecordSecondaryService) AopContext.currentProxy();
                    proxy.executeSaveRecord(transRecordSecondaryReqVo);
                } catch (Exception e) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {

                //动态忽略字段
                List<String> excludeFields = new ArrayList<>();
                if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
                    excludeFields = Arrays.asList("industryPlatformName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                    excludeFields = Arrays.asList("industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,systemTagName".split(","));
                }

                uploadUrl = this.uploadExcel(failRecordVoList, ExportSecondaryOrderFailRecordVo.class, excludeFields);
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
            content.append("文件总数量: ").append(importList.size()).append("\n");
            content.append("上传成功: ").append(importList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "二代订单导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("二代订单导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }



    @Override
    public void doImportTencentExcel(List<ImportTransRecordSecondaryByTencentRespVo> importList, String userId, Long corporateId, String fileName, String platformId) {
        try{
            //去空格
            importList.forEach(x -> TrimFieldsUtil.trimStringFields(x));
            //代理商信息
            Map<String, AgentInfo> agentInfoMap = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                    .eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getPlatformId, platformId)).stream().collect(Collectors.toMap(AgentInfo::getAgentName, Function.identity()));
            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customersMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getId, Function.identity()));
            //资金账户
            List<String> customerReserveIdList = importList.stream().map(ImportTransRecordSecondaryByTencentRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = customerReserveAcctMapper.selectBatchIds(customerReserveIdList).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

            //失败记录
            List<ExportSecondaryOrderFailRecordVo> failRecordVoList = new ArrayList<>();
            TransRecordSecondaryReqVo transRecordSecondaryReqVo = null;

            List<ImportTransRecordSecondaryRespVo> list = BeanUtil.copyToList(importList, ImportTransRecordSecondaryRespVo.class);

            for (ImportTransRecordSecondaryRespVo transRecordVo : list) {
                if (org.apache.commons.lang3.StringUtils.isAnyBlank(transRecordVo.getTranTime(), transRecordVo.getTranType(), transRecordVo.getAgentName(), transRecordVo.getCustId(), transRecordVo.getCustomerReserveId(),
                        transRecordVo.getAccountId(), transRecordVo.getTranAmount(), transRecordVo.getRebateTypeName(), transRecordVo.getRebatePolicy(), transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                //处理差异字段
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) && StringUtils.isAnyBlank(transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getSystemTagName()))
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID) && StringUtils.isBlank(transRecordVo.getAcctTypeName())
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID) && StringUtils.isAnyBlank(transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }

                if (!isValidDate(transRecordVo.getTranTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易时间格式异常"));
                    continue;
                }
                if (!Arrays.asList("充值", "退款").contains(transRecordVo.getTranType())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易类型填写错误"));
                    continue;
                }
                if (!agentInfoMap.containsKey(transRecordVo.getAgentName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属代理商不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(agentInfoMap.get(transRecordVo.getAgentName()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不属于当前公司");
                }
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) && agentInfoMap.get(transRecordVo.getAgentName()).getAgentType() == 1) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "巨量、小红书平台代理商只能是二级"));
                    continue;
                }
                if (!customerInfoMap.containsKey(transRecordVo.getCustId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属客户不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(customerInfoMap.get(transRecordVo.getCustId()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户不属于当前公司");
                }
                if (!customerReserveAcctMap.containsKey(transRecordVo.getCustomerReserveId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户ID不存在"));
                    continue;
                }

                String custId = transRecordVo.getCustId();
                String custIdByReserveAcct = customerReserveAcctMap.get(transRecordVo.getCustomerReserveId()).getCustId();
                if (!Objects.equals(custId, custIdByReserveAcct)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不属于当前客户"));
                    continue;
                }
                if (!transRecordVo.getAccountId().matches("^[a-zA-Z0-9]+$")) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "账户ID只能是数字和字母"));
                    continue;
                }

                //校验特殊字段
                String errorInfo = this.checkSpecialField(platformId, transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName(), transRecordVo.getSystemTagName());
                if (StringUtils.isNotBlank(errorInfo)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, errorInfo));
                    continue;
                }

                if (new BigDecimal(transRecordVo.getTranAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易金额不能小于0"));
                    continue;
                }
                if (!Arrays.asList("返点-现金点", "返点-货点", "服务费-总金额", "服务费-充值金额").contains(transRecordVo.getRebateTypeName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点类型填写错误"));
                    continue;
                }
                if (new BigDecimal(transRecordVo.getRebatePolicy()).compareTo(BigDecimal.ZERO) < 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点政策不能小于0"));
                    continue;
                }
                if (!Arrays.asList("是", "否").contains(transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "是否增减资金账户余额填写错误"));
                    continue;
                }

                try {
                    transRecordSecondaryReqVo = new TransRecordSecondaryReqVo();
                    transRecordSecondaryReqVo.setPlatformId(platformId);
                    transRecordSecondaryReqVo.setCorporateId(corporateId);
                    transRecordSecondaryReqVo.setTranType(ObjectUtil.equal(transRecordVo.getTranType(), "充值") ? 1 : 2);
                    transRecordSecondaryReqVo.setAgentId(agentInfoMap.get(transRecordVo.getAgentName()).getId());
                    transRecordSecondaryReqVo.setCustId(transRecordVo.getCustId());
                    transRecordSecondaryReqVo.setCustomerReserveId(transRecordVo.getCustomerReserveId());
                    transRecordSecondaryReqVo.setAccountId(transRecordVo.getAccountId());
                    transRecordSecondaryReqVo.setAccountName(transRecordVo.getAccountName());
                    transRecordSecondaryReqVo.setTranTime(DateUtil.parseDateTime(transRecordVo.getTranTime()));
                    transRecordSecondaryReqVo.setTranAmount(new BigDecimal(transRecordVo.getTranAmount()));
                    transRecordSecondaryReqVo.setRebateTypeName(transRecordVo.getRebateTypeName());
                    transRecordSecondaryReqVo.setRebatePolicy(new BigDecimal(transRecordVo.getRebatePolicy()));
                    transRecordSecondaryReqVo.setRemark(transRecordVo.getRemark());
                    transRecordSecondaryReqVo.setChangeReserve(ObjectUtil.equal(transRecordVo.getChangeReserve(), "是") ? 1 : 0);
                    transRecordSecondaryReqVo.setAcctTypeName(transRecordVo.getAcctTypeName());
                    transRecordSecondaryReqVo.setIndustryClassName(transRecordVo.getIndustryClassName());
                    transRecordSecondaryReqVo.setIndustryPlatformName(transRecordVo.getIndustryPlatformName());
                    transRecordSecondaryReqVo.setSystemTagName(transRecordVo.getSystemTagName());
                    transRecordSecondaryReqVo.setUserId(userId);

                    // 通过代理对象调用方法
                    TransRecordSecondaryService proxy = (TransRecordSecondaryService) AopContext.currentProxy();
                    proxy.executeSaveRecord(transRecordSecondaryReqVo);
                } catch (Exception e) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {

                //动态忽略字段
                List<String> excludeFields = new ArrayList<>();
                if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
                    excludeFields = Arrays.asList("industryPlatformName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                    excludeFields = Arrays.asList("industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,systemTagName".split(","));
                }

                uploadUrl = this.uploadExcel(failRecordVoList, ExportSecondaryOrderFailRecordVo.class, excludeFields);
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
            content.append("文件总数量: ").append(importList.size()).append("\n");
            content.append("上传成功: ").append(importList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "二代订单导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("二代订单导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }


    @Override
    public void doImportCommonExcel(List<ImportTransRecordSecondaryCommonRespVo> importList, String userId, Long corporateId, String fileName, String platformId) {
        try{
            //去空格
            importList.forEach(x -> TrimFieldsUtil.trimStringFields(x));
            //代理商信息
            Map<String, AgentInfo> agentInfoMap = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                    .eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getPlatformId, platformId)).stream().collect(Collectors.toMap(AgentInfo::getAgentName, Function.identity()));
            //客户信息
            Map<String, CustomerInfo> customerInfoMap = customersMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                    .eq(CustomerInfo::getCorporateId, corporateId)).stream().collect(Collectors.toMap(CustomerInfo::getId, Function.identity()));
            //资金账户
            List<String> customerReserveIdList = importList.stream().map(ImportTransRecordSecondaryCommonRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Map<String, CustomerReserveAcct> customerReserveAcctMap = customerReserveAcctMapper.selectBatchIds(customerReserveIdList).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, Function.identity()));

            //失败记录
            List<ExportSecondaryOrderFailRecordVo> failRecordVoList = new ArrayList<>();
            TransRecordSecondaryReqVo transRecordSecondaryReqVo = null;

            List<ImportTransRecordSecondaryRespVo> list = BeanUtil.copyToList(importList, ImportTransRecordSecondaryRespVo.class);

            for (ImportTransRecordSecondaryRespVo transRecordVo : list) {
                if (org.apache.commons.lang3.StringUtils.isAnyBlank(transRecordVo.getTranTime(), transRecordVo.getTranType(), transRecordVo.getAgentName(), transRecordVo.getCustId(), transRecordVo.getCustomerReserveId(),
                        transRecordVo.getAccountId(), transRecordVo.getTranAmount(), transRecordVo.getRebateTypeName(), transRecordVo.getRebatePolicy(), transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }
                //处理差异字段
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) && StringUtils.isAnyBlank(transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getSystemTagName()))
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID) && StringUtils.isBlank(transRecordVo.getAcctTypeName())
                        || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID) && StringUtils.isAnyBlank(transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "存在字段为空"));
                    continue;
                }

                if (!isValidDate(transRecordVo.getTranTime())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易时间格式异常"));
                    continue;
                }
                if (!Arrays.asList("充值", "退款").contains(transRecordVo.getTranType())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易类型填写错误"));
                    continue;
                }
                if (!agentInfoMap.containsKey(transRecordVo.getAgentName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属代理商不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(agentInfoMap.get(transRecordVo.getAgentName()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不属于当前公司");
                }
                if ((ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID) || ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) && agentInfoMap.get(transRecordVo.getAgentName()).getAgentType() == 1) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "巨量、小红书平台代理商只能是二级"));
                    continue;
                }
                if (!customerInfoMap.containsKey(transRecordVo.getCustId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "所属客户不存在"));
                    continue;
                }
                if (!ObjectUtil.equal(customerInfoMap.get(transRecordVo.getCustId()).getCorporateId(), corporateId)) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户不属于当前公司");
                }
                if (!customerReserveAcctMap.containsKey(transRecordVo.getCustomerReserveId())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户ID不存在"));
                    continue;
                }

                String custId = transRecordVo.getCustId();
                String custIdByReserveAcct = customerReserveAcctMap.get(transRecordVo.getCustomerReserveId()).getCustId();
                if (!Objects.equals(custId, custIdByReserveAcct)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "资金账户不属于当前客户"));
                    continue;
                }
                if (!transRecordVo.getAccountId().matches("^[a-zA-Z0-9]+$")) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "账户ID只能是数字和字母"));
                    continue;
                }

                //校验特殊字段
                String errorInfo = this.checkSpecialField(platformId, transRecordVo.getAcctTypeName(), transRecordVo.getIndustryClassName(), transRecordVo.getIndustryPlatformName(), transRecordVo.getSystemTagName());
                if (StringUtils.isNotBlank(errorInfo)) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, errorInfo));
                    continue;
                }

                if (new BigDecimal(transRecordVo.getTranAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "交易金额不能小于0"));
                    continue;
                }
                if (!Arrays.asList("返点-现金点", "返点-货点", "服务费-总金额", "服务费-充值金额").contains(transRecordVo.getRebateTypeName())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点类型填写错误"));
                    continue;
                }
                if (new BigDecimal(transRecordVo.getRebatePolicy()).compareTo(BigDecimal.ZERO) < 0) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "返点政策不能小于0"));
                    continue;
                }
                if (!Arrays.asList("是", "否").contains(transRecordVo.getChangeReserve())) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, "是否增减资金账户余额填写错误"));
                    continue;
                }

                try {
                    transRecordSecondaryReqVo = new TransRecordSecondaryReqVo();
                    transRecordSecondaryReqVo.setPlatformId(platformId);
                    transRecordSecondaryReqVo.setCorporateId(corporateId);
                    transRecordSecondaryReqVo.setTranType(ObjectUtil.equal(transRecordVo.getTranType(), "充值") ? 1 : 2);
                    transRecordSecondaryReqVo.setAgentId(agentInfoMap.get(transRecordVo.getAgentName()).getId());
                    transRecordSecondaryReqVo.setCustId(transRecordVo.getCustId());
                    transRecordSecondaryReqVo.setCustomerReserveId(transRecordVo.getCustomerReserveId());
                    transRecordSecondaryReqVo.setAccountId(transRecordVo.getAccountId());
                    transRecordSecondaryReqVo.setAccountName(transRecordVo.getAccountName());
                    transRecordSecondaryReqVo.setTranTime(DateUtil.parseDateTime(transRecordVo.getTranTime()));
                    transRecordSecondaryReqVo.setTranAmount(new BigDecimal(transRecordVo.getTranAmount()));
                    transRecordSecondaryReqVo.setRebateTypeName(transRecordVo.getRebateTypeName());
                    transRecordSecondaryReqVo.setRebatePolicy(new BigDecimal(transRecordVo.getRebatePolicy()));
                    transRecordSecondaryReqVo.setRemark(transRecordVo.getRemark());
                    transRecordSecondaryReqVo.setChangeReserve(ObjectUtil.equal(transRecordVo.getChangeReserve(), "是") ? 1 : 0);
                    transRecordSecondaryReqVo.setAcctTypeName(transRecordVo.getAcctTypeName());
                    transRecordSecondaryReqVo.setIndustryClassName(transRecordVo.getIndustryClassName());
                    transRecordSecondaryReqVo.setIndustryPlatformName(transRecordVo.getIndustryPlatformName());
                    transRecordSecondaryReqVo.setSystemTagName(transRecordVo.getSystemTagName());
                    transRecordSecondaryReqVo.setUserId(userId);

                    // 通过代理对象调用方法
                    TransRecordSecondaryService proxy = (TransRecordSecondaryService) AopContext.currentProxy();
                    proxy.executeSaveRecord(transRecordSecondaryReqVo);
                } catch (Exception e) {
                    failRecordVoList.add(this.buildFailRecord(transRecordVo, e.getMessage()));
                }
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {

                //动态忽略字段
                List<String> excludeFields = new ArrayList<>();
                if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
                    excludeFields = Arrays.asList("industryPlatformName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                    excludeFields = Arrays.asList("industryClassName,industryPlatformName,systemTagName".split(","));
                } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
                    excludeFields = Arrays.asList("acctTypeName,systemTagName".split(","));
                }

                uploadUrl = this.uploadExcel(failRecordVoList, ExportSecondaryOrderFailRecordVo.class, excludeFields);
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
            content.append("文件总数量: ").append(importList.size()).append("\n");
            content.append("上传成功: ").append(importList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "二代订单导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("二代订单导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }

    /**
     * 校验特殊字段
     * @param platformId
     * @param acctTypeName
     * @param industryClassName
     * @param industryPlatformName
     * @param systemTagName
     * @return 校验成功时返回null，不通过时返回错误信息
     */
    public String checkSpecialField(String platformId, String acctTypeName, String industryClassName, String industryPlatformName, String systemTagName) {
        if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
            if (!OCEAN_MAP.containsKey(acctTypeName)) {
                return "账户分类信息不符";
            }
            if (!OCEAN_MAP.get(acctTypeName).get("industry").contains(industryClassName)) {
                return "行业分类信息不符";
            }
            if (!OCEAN_MAP.get(acctTypeName).get("systemTag").contains(systemTagName)) {
                return "系统标签信息不符";
            }
        } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
            if (!Arrays.asList("磁力金牛,快手信息流".split(",")).contains(acctTypeName)) {
                return "账户分类信息不符";
            }
        } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
            if (!Arrays.asList("内循环,外循环".split(",")).contains(industryClassName)) {
                return "行业分类信息不符";
            }
            if (!Arrays.asList("K6端口,腾易端口".split(",")).contains(industryPlatformName)) {
                return "行业平台信息不符";
            }
        }
        return null;
    }


    /**
     * 构建失败记录
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportSecondaryOrderFailRecordVo buildFailRecord(ImportTransRecordSecondaryRespVo recordVo, String failReason) {
        ExportSecondaryOrderFailRecordVo exportXhsTransFailRecordVo = BeanUtil.copyProperties(recordVo, ExportSecondaryOrderFailRecordVo.class);
        exportXhsTransFailRecordVo.setFailReason(failReason);
        return exportXhsTransFailRecordVo;
    }


    /**
     * 生成excel上传到服务器
     *
     * @param list
     * @param clazz
     * @param <T>
     * @return
     */
    public <T> String uploadExcel(List<T> list, Class clazz, List<String> excludeFields) {
        String savePath = baseConfig.customerDownloadPath.concat("file").concat(File.separator).concat("downloadfile").concat(File.separator).concat("transrecord").concat(File.separator);
        File directory = new File(savePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String saveFileName = savePath + System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(saveFileName);
        try {
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcelWithIngore(list, clazz, outputStream, excludeFields);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String objectKey = "transRecord".concat(File.separator).concat(saveFileName);
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, saveFileName, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出二代订单异常:", e);
        }
        return null;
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSupplementOrder(Long id, String platformId) {
        TransRecordSecondary transRecord = baseMapper.selectById(id);
        if (transRecord == null || !ObjectUtil.equal(transRecord.getPlatformId(), platformId)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "订单不存在");
        }

        if (transRecord.getChangeReserve() == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "旧的历史订单不支持删除");
        }

        TransRecordSecondaryService proxy = (TransRecordSecondaryService) AopContext.currentProxy();


        // 1、不改变时资金余额时，删除记录就行
        if (transRecord.getChangeReserve() == 0) {
            //删除交易记录、交易明细
            return proxy.deleteByRecordId(id);
        }

        // 2、判断资金账户是否被删
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(new LambdaQueryWrapper<CustomerReserveAcctTranDetail>()
                .eq(CustomerReserveAcctTranDetail::getTranNo, PREFIX + transRecord.getId()));
        if (customerReserveAcctTranDetail == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到相关资金变更记录，无法删除");
        }

        // 3、金额为0时不处理（转账时才有这种情况）
        if (customerReserveAcctTranDetail.getTranAmount().compareTo(BigDecimal.ZERO) == 0) {
            //删除交易记录、交易明细
            return proxy.deleteByRecordId(id);
        }

        // 4、判断资金账户是否被删
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(transRecord.getCustomerReserveId());
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单对应的资金账户不存在，无法删除");
        }

        //交易金额
        // “正数”时为退款单|转账退回  ——>  需要进行扣款操作
        // “负数”时为充值单|转账扣除  ——>  需要进行加款操作
        BigDecimal tranAmount = customerReserveAcctTranDetail.getTranAmount();

        // 5、进行实际加款或者扣款
        if (tranAmount.compareTo(BigDecimal.ZERO) > 0) {

            // 6、进行扣款操作时，需要判断资金账户余额够不够

            //资金账户可用金额
            GetReserveAmoutRespVo actualEffectiveAmount = reserveAcctCalculateService.getActualEffectiveAmount(customerReserveAcct.getId());
            //可用金额（垫款不可用时，可用总金额减去垫款额度）
            BigDecimal effectiveAmount = actualEffectiveAmount.getIsAvailableAdvances() ? actualEffectiveAmount.getAvailableAmout() : actualEffectiveAmount.getAvailableAmout().subtract(actualEffectiveAmount.getAvailableAdvances());
            if (effectiveAmount.compareTo(tranAmount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "该订单对应的资金账户余额不足，无法删除");
            }

            //实际扣款
            reserveAcctCalculateService.reduceTotalAmount(customerReserveAcct.getId(), tranAmount, String.valueOf(id), ReserveTranType.REMOVE_ORDER.getCode(), false);
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(tranAmount.abs());
            customerBill.setTruthAmount(tranAmount);
            customerBill.setTranId(String.valueOf(id));
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_INCRE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_INCRE.getCode());
            customerBill.setPlatformId(platformId);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        } else {
            //实际加款
            reserveAcctCalculateService.incrTotalAmount(customerReserveAcct.getId(), tranAmount.abs(), String.valueOf(id), ReserveTranType.REMOVE_ORDER.getCode());
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(tranAmount.abs());
            customerBill.setTruthAmount(tranAmount.abs());
            customerBill.setTranId(String.valueOf(id));
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_REDUCE.getDesc());
            customerBill.setTranCode(BillType.DELETE_SUPPLEMENT_SECOND_ORDER_REDUCE.getCode());
            customerBill.setPlatformId(platformId);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }

        //删除交易记录、交易明细
        return proxy.deleteByRecordId(id);
    }

    @Override
    public Boolean deleteByRecordId(Long id) {
        int b = baseMapper.deleteById(id);
        return b > 0;
    }

}

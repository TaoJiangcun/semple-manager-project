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
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.WalletSecondAcctInfoService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.ocean.WalletSecondAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.ExportSecondaryOrderFailRecordVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryByOceanRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportWalletSecondFailRecordVo;
import com.semple.manager.base.vo.resp.ocean.ImportWalletSecondAcctInfoRespVo;
import com.semple.manager.base.vo.resp.ocean.WalletSecondAcctInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 巨量二代钱包 服务实现类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletSecondAcctInfoServiceImpl extends ServiceImpl<WalletSecondAcctInfoMapper, WalletSecondAcctInfo> implements WalletSecondAcctInfoService {

    private final AgentInfoMapper agentInfoMapper;

    private final WalletSecondAcctTypeRelationMapper walletSecondAcctTypeRelationMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final SysDeptMapper sysDeptMapper;

    private final RebateTypeMapper rebateTypeMapper;

    private final BaseConfig baseConfig;

    private final RabbitTemplate rabbitTemplate;

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    /**
     * 系统标签
     */
    public static final Map<Integer, String> TAG_MAP = new HashMap<Integer, String>() {{
        put(1, "品牌");
        put(2, "白牌");
    }};

    /**
     * 账户类型
     */
    public static final Map<Integer, String> ACCT_TYPE_MAP = new HashMap<Integer, String>() {{
        put(1, "巨量千川");
        put(2, "巨量广告");
        put(3, "巨量本地推");
    }};


    @Override
    public boolean saveWallet(WalletSecondAcctInfo param) {

        Long aLong = baseMapper.selectCount(new LambdaQueryWrapper<WalletSecondAcctInfo>().eq(WalletSecondAcctInfo::getWalletId, param.getWalletId()));
        if (aLong > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "钱包id重复");
        }

        AgentInfo agentInfo = agentInfoMapper.selectById(param.getAgentId());
        if (agentInfo == null || agentInfo.getAgentType() != 2 || !ObjectUtil.equal(agentInfo.getPlatformId(),GlobalConstant.PLATFORM_OCEAN_ID)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "代理商须为巨量二级代理商");
        }

        List<WalletSecondAcctTypeRelation> typeRelationList = param.getAcctTypeList().stream().map(x -> {
            WalletSecondAcctTypeRelation typeRelation = new WalletSecondAcctTypeRelation();
            typeRelation.setWalletId(param.getWalletId());
            typeRelation.setAcctTypeId(x);
            return typeRelation;
        }).collect(Collectors.toList());

        baseMapper.insert(param);
        walletSecondAcctTypeRelationMapper.insert(typeRelationList);

        return true;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeWallet(Long id) {
        WalletSecondAcctInfo walletSecondAcctInfo = baseMapper.selectById(id);
        if (walletSecondAcctInfo == null) {
            return false;
        }
        baseMapper.deleteById(id);
        walletSecondAcctTypeRelationMapper.delete(new LambdaQueryWrapper<WalletSecondAcctTypeRelation>().eq(WalletSecondAcctTypeRelation::getWalletId, walletSecondAcctInfo.getWalletId()));

        return true;
    }


    @Override
    public Page<WalletSecondAcctInfoRespVo> pageList(WalletSecondAcctInfoPageReqVo param) {
        Page<WalletSecondAcctInfoRespVo> respVoPage = baseMapper.queryPage(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        List<Long> agentIds = respVoPage.getRecords().stream().map(WalletSecondAcctInfoRespVo::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, String> agentMap = agentInfoMapper.selectBatchIds(agentIds).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName));

        List<String> custIds = respVoPage.getRecords().stream().map(WalletSecondAcctInfoRespVo::getCustId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custIds)) {
            return respVoPage;
        }
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIds);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds) : Collections.EMPTY_LIST;
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        //钱包-账户类型列表
        List<Long> walletIds = respVoPage.getRecords().stream().map(WalletSecondAcctInfoRespVo::getWalletId).collect(Collectors.toList());
        Map<Long, List<Integer>> walletAcctMap = walletSecondAcctTypeRelationMapper.selectList(new LambdaQueryWrapper<WalletSecondAcctTypeRelation>().in(WalletSecondAcctTypeRelation::getWalletId, walletIds)).stream().collect(Collectors.groupingBy(WalletSecondAcctTypeRelation::getWalletId, Collectors.mapping(WalletSecondAcctTypeRelation::getAcctTypeId, Collectors.toList())));

        //返点类型
        List<Long> rebateTypeIds = respVoPage.getRecords().stream().map(WalletSecondAcctInfoRespVo::getRebateTypeId).collect(Collectors.toList());
        Map<Long, String> rebateTypeMap = CollectionUtil.isNotEmpty(rebateTypeIds) ? rebateTypeMapper.selectBatchIds(rebateTypeIds).stream().collect(Collectors.toMap(RebateType::getId, RebateType::getRebateTypeName)) : Collections.EMPTY_MAP;

        respVoPage.getRecords().forEach(x -> {
            x.setAgentName(agentMap.get(x.getAgentId()));
            x.setTagNames(TAG_MAP.get(x.getTag()));
            x.setAcctTypeNames(walletAcctMap.get(x.getWalletId()).stream().map(w -> ACCT_TYPE_MAP.get(w)).collect(Collectors.joining(",")));
            x.setRebateTypeName(rebateTypeMap.get(x.getRebateTypeId()));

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
    public void importExcel(String userId, Long corporateId, String fileName) {
        try {
            //广告账户上传接口地址
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());

            List<ImportTransRecordSecondaryByOceanRespVo> importList = ExcelUtils.readExcel(inputStream, ImportTransRecordSecondaryByOceanRespVo.class, 1);

            if (CollectionUtils.isEmpty(importList)) {
                throw new BaseServiceException(ExceptionEnum.FILE_EMPTY_ERROR);
            }

            //操作时间正序
            importList = importList.stream().sorted(Comparator.comparing(ImportTransRecordSecondaryByOceanRespVo::getTranTime)).collect(Collectors.toList());
            if (importList.size() > 2000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传2000条记录");
            }
            //队列排队处理导入
            Map<String, Object> importMap = new HashMap<>();
            importMap.put("userId", userId);
            importMap.put("corporateId", corporateId);
            importMap.put("fileName", fileName);
            importMap.put("importList", JsonUtils.toJson(importList));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_WALLET_SECONDARY_ACCT_INFO_EXCHANGE, RabbitMqConstant.IMPORT_WALLET_SECONDARY_ACCT_INFO_ROUTING_KEY, JsonUtils.toJson(importMap));
        } catch (BaseServiceException e) {
            throw e;
        } catch (
                IOException e) {
            log.error("导入文件异常:", e);
        }
    }

    @Override
    public void doImportExcel(List<ImportWalletSecondAcctInfoRespVo> importList, String userId, Long corporateId, String fileName) {
        try {
            //去空格
            importList.forEach(x -> TrimFieldsUtil.trimStringFields(x));

            List<String> custNames = importList.stream().map(ImportWalletSecondAcctInfoRespVo::getCustName).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
            Map<String, String> customerMap = CollectionUtil.isNotEmpty(custNames) ? customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                            .in(CustomerInfo::getCustName, custNames)
                            .eq(CustomerInfo::getCorporateId, corporateId))
                    .stream().collect(Collectors.toMap(CustomerInfo::getCustName, CustomerInfo::getId, (x1, x2) -> x1)) : Collections.EMPTY_MAP;

            List<String> agentNames = importList.stream().map(ImportWalletSecondAcctInfoRespVo::getAgentName).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
            Map<String, Long> agentInMap = CollectionUtil.isNotEmpty(custNames) ? agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                            .in(AgentInfo::getAgentName, agentNames)
                            .eq(AgentInfo::getPlatformId, GlobalConstant.PLATFORM_OCEAN_ID)
                            .eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getAgentType, 2))
                    .stream().collect(Collectors.toMap(AgentInfo::getAgentName, AgentInfo::getId)) : Collections.EMPTY_MAP;

            //已存在的二代钱包id
            Set<Long> walletSecondIdSet = baseMapper.selectList(new LambdaQueryWrapper<WalletSecondAcctInfo>().select(WalletSecondAcctInfo::getWalletId)).stream().map(WalletSecondAcctInfo::getWalletId).collect(Collectors.toSet());

            Map<String, Integer> tagNameMap = TAG_MAP.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getValue,
                            Map.Entry::getKey
                    ));

            Map<String, Integer> acctNameMap = ACCT_TYPE_MAP.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getValue,
                            Map.Entry::getKey
                    ));

            List<ExportWalletSecondFailRecordVo> failRecordVoList = new ArrayList<>();
            List<WalletSecondAcctInfo> walletSecondAcctInfoList = new ArrayList<>();
            WalletSecondAcctInfo walletSecondAcctInfo = null;
            List<WalletSecondAcctTypeRelation> walletSecondAcctTypeRelationList = new ArrayList<>();
            WalletSecondAcctTypeRelation walletSecondAcctTypeRelation = null;
            for (ImportWalletSecondAcctInfoRespVo respVo : importList) {

                Long wallerId = Long.valueOf(respVo.getWalletId());

                if (StringUtils.isAnyBlank(respVo.getWalletId(), respVo.getWalletName(), respVo.getCustName(), respVo.getAgentName(), respVo.getTag(), respVo.getAcctType())) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "存在字段为空"));
                    continue;
                }
                if (!NumberUtil.isNumber(respVo.getWalletId())) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "钱包ID格式不正确"));
                    continue;
                }
                if (!customerMap.containsKey(respVo.getCustName())) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "未查询到此客户"));
                    continue;
                }
                if (!agentInMap.containsKey(respVo.getAgentName())) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "未找到当前二级代理商"));
                    continue;
                }
                if (!ACCT_TYPE_MAP.values().contains(respVo.getAcctType())) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "未查询到账户分类"));
                    continue;
                }
                if (!TAG_MAP.values().contains(respVo.getTag())) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "未查询到系统标签"));
                    continue;
                }
                if (!walletSecondIdSet.add(wallerId)) {
                    failRecordVoList.add(this.buildFailRecord(respVo, "钱包id重复"));
                    continue;
                }
                walletSecondAcctInfo = new WalletSecondAcctInfo();
                walletSecondAcctInfo.setWalletId(wallerId);
                walletSecondAcctInfo.setWalletName(respVo.getWalletName());
                walletSecondAcctInfo.setCustId(customerMap.get(respVo.getCustName()));
                walletSecondAcctInfo.setAgentId(agentInMap.get(respVo.getAgentName()));
                walletSecondAcctInfo.setTag(tagNameMap.get(respVo.getTag()));
                walletSecondAcctInfoList.add(walletSecondAcctInfo);

                walletSecondAcctTypeRelation = new WalletSecondAcctTypeRelation();
                walletSecondAcctTypeRelation.setWalletId(wallerId);
                walletSecondAcctTypeRelation.setAcctTypeId(acctNameMap.get(respVo.getAcctType()));
                walletSecondAcctTypeRelationList.add(walletSecondAcctTypeRelation);
            }

            if (CollectionUtil.isNotEmpty(walletSecondAcctInfoList)) {
                baseMapper.insert(walletSecondAcctInfoList);
                walletSecondAcctTypeRelationMapper.insert(walletSecondAcctTypeRelationList);
            }

            String uploadUrl = " ";
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {
                uploadUrl = this.uploadExcel(failRecordVoList, ExportSecondaryOrderFailRecordVo.class);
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
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "二代钱包导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("二代钱包导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        } catch (Exception e) {
            log.error("导入文件异常:", e);
        }
    }

    /**
     * 构建失败记录
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportWalletSecondFailRecordVo buildFailRecord(ImportWalletSecondAcctInfoRespVo recordVo, String failReason) {
        ExportWalletSecondFailRecordVo exportXhsTransFailRecordVo = BeanUtil.copyProperties(recordVo, ExportWalletSecondFailRecordVo.class);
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
    public <T> String uploadExcel(List<T> list, Class clazz) {
        String savePath = baseConfig.customerDownloadPath.concat("file").concat(File.separator).concat("downloadfile").concat(File.separator).concat("transrecord").concat(File.separator);
        File directory = new File(savePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String saveFileName = savePath + System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(saveFileName);
        try {
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(list, clazz, outputStream);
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

    @Override
    public List<QueryTxWalletInfoRespVo> findListByCustId(String custId, Long agentId) {
        return baseMapper.findListByCustId(custId, agentId);
    }
}

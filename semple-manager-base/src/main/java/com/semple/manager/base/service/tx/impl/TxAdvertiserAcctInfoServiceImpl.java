package com.semple.manager.base.service.tx.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.tx.*;
import com.semple.manager.base.bean.vo.ExportImportTxAdvertiserAcctFailRecordVo;
import com.semple.manager.base.bean.vo.ImportTxAdvertiserAcctRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.tx.*;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.tx.TxAdvertiserAcctInfoService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.tx.AddTxAdvAcctReqVo;
import com.semple.manager.base.vo.req.tx.TxQueryBatchAdvAcctReqVo;
import com.semple.manager.base.vo.req.tx.TxUpdateBatchAdvAcctInfoReqVo;
import com.semple.manager.base.vo.req.tx.UpdateTxAdvAcctReqVo;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxAdvAcctRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.tx.TxBatchUpdateSelectRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


/**
 * @author feilong
 * @date 2025年08月12日 10:30
 * @description
 */
@Slf4j
@Service
public class TxAdvertiserAcctInfoServiceImpl extends ServiceImpl<TxAdvertiserAcctInfoMapper, TxAdvertiserAcctInfo> implements TxAdvertiserAcctInfoService {

    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private TxIndustryClassInfoMapper txIndustryClassInfoMapper;
    @Autowired
    private TxAdvertiserAcctRebateInfoMapper txAdvertiserAcctRebateInfoMapper;
    @Autowired
    private TxRebateInfoMapper txRebateInfoMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private AgentInfoService agentInfoService;
    @Autowired
    private FeiShuImFeignService feiShuImFeignService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private TxAdvertiserAcctEditRecordMapper txAdvertiserAcctEditRecordMapper;
    @Autowired
    private TxAdvertiserAcctEditRecordDetailMapper txAdvertiserAcctEditRecordDetailMapper;

    @Override
    public Boolean addAdvAcct(AddTxAdvAcctReqVo advReqVo, String userId, Long corporateId) {
        TxAdvertiserAcctInfo txAdvertiserAcctInfo = new TxAdvertiserAcctInfo();
        txAdvertiserAcctInfo.setAdvertiserId(advReqVo.getAdvertiserId());
        // 获取代理商信息
        AgentInfo agentInfo = agentInfoMapper.selectById(advReqVo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商信息不存在");
        }
        // 代理商必须属于请求头指定的当前公司，避免跨公司关联广告账户。
        if (!ObjectUtil.equal(agentInfo.getCorporateId(), corporateId)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "当前代理商不属于本公司");
        }
        // 获取客户信息
        CustomerInfo customerInfo = customerInfoMapper.selectById(advReqVo.getCustId());
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前客户信息不存在");
        }
        // 客户必须属于请求头指定的当前公司，保证账户、代理商和客户公司范围一致。
        if (!ObjectUtil.equal(customerInfo.getCorporateId(), corporateId)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "当前客户不属于本公司");
        }
        TxIndustryClassInfo txIndustryClassInfo = txIndustryClassInfoMapper.selectById(advReqVo.getIndustryClassId());
        if (txIndustryClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "未获取到行业分类信息");
        }
        //验证广告账户id是否存在
        if (baseMapper.selectByAdvertiserIdAndCorporateId(advReqVo.getAdvertiserId(), corporateId) != null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id已存在");
        }
        txAdvertiserAcctInfo.setAdvertiserName(advReqVo.getAdvertiserName());
        txAdvertiserAcctInfo.setCustId(advReqVo.getCustId());
        txAdvertiserAcctInfo.setAgentId(advReqVo.getAgentId());
        txAdvertiserAcctInfo.setDistributionMode(advReqVo.getDistributionMode());
        txAdvertiserAcctInfo.setFirstIndustry(advReqVo.getFirstIndustry());
        txAdvertiserAcctInfo.setSecondIndustry(advReqVo.getSecondIndustry());
        txAdvertiserAcctInfo.setIndustryClassId(advReqVo.getIndustryClassId());
        txAdvertiserAcctInfo.setCreateBy(userId);
        txAdvertiserAcctInfo.setUpdateBy(userId);
        this.save(txAdvertiserAcctInfo);
        return this.saveAdvertiserAcctRebateInfo(txAdvertiserAcctInfo);
    }

    @Override
    public Boolean delAdvertiserAcctInfo(Long id, String userId) {
        // 将广告账户返点设置为过期
        LambdaUpdateWrapper<TxAdvertiserAcctRebateInfo> txAdvertiserAcctRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        txAdvertiserAcctRebateInfoLambdaUpdateWrapper.eq(TxAdvertiserAcctRebateInfo::getAdvAcctId, id)
                .isNull(TxAdvertiserAcctRebateInfo::getEndTime)
                .set(TxAdvertiserAcctRebateInfo::getEndTime, new Date())
                .set(TxAdvertiserAcctRebateInfo::getUpdateBy, 1);
        txAdvertiserAcctRebateInfoMapper.update(txAdvertiserAcctRebateInfoLambdaUpdateWrapper);
        LambdaUpdateWrapper<TxAdvertiserAcctInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TxAdvertiserAcctInfo::getId, id)
                .set(TxAdvertiserAcctInfo::getUpdateBy, userId)
                .set(TxAdvertiserAcctInfo::getDeleted, 0);
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateById(UpdateTxAdvAcctReqVo reqVo, String userId) {
        TxAdvertiserAcctInfo txAdvertiserAcctInfo = this.getById(reqVo.getId());
        if (txAdvertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "广告账户不存在");
        }
        TxAdvertiserAcctInfo updateTxAdvertiserAcctInfo = new TxAdvertiserAcctInfo();
        BeanUtils.copyProperties(txAdvertiserAcctInfo, updateTxAdvertiserAcctInfo);
        // 更新数据
        updateTxAdvertiserAcctInfo.setCustId(reqVo.getCustId());
        updateTxAdvertiserAcctInfo.setUpdateBy(userId);
        updateTxAdvertiserAcctInfo.setDistributionMode(reqVo.getDistributionMode());
        updateTxAdvertiserAcctInfo.setIndustryClassId(reqVo.getIndustryClassId());
        updateTxAdvertiserAcctInfo.setFirstIndustry(reqVo.getFirstIndustry());
        updateTxAdvertiserAcctInfo.setSecondIndustry(reqVo.getSecondIndustry());
        this.updateById(updateTxAdvertiserAcctInfo);
        List<TxAdvertiserAcctInfo> advList = new ArrayList<>();
        advList.add(updateTxAdvertiserAcctInfo);
        // 判断所属客户，行业分类是否发生变化，如果发生变化，查看返点是否发生变化
        if (!txAdvertiserAcctInfo.getCustId().equals(reqVo.getCustId()) || !txAdvertiserAcctInfo.getIndustryClassId().equals(reqVo.getIndustryClassId())) {
            this.saveAdvertiserAcctRebateInfo(updateTxAdvertiserAcctInfo);
        }
        //检查返点是否匹配到
        this.checkRebate(advList);
        return true;
    }

    @Override
    public Page<QueryTxAdvAcctRespVo> findPage(Long corporateId, String custId, String advertiserName, Integer pageIndex, Integer pageSize) {
        Page<QueryTxAdvAcctRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, custId, advertiserName);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }
        page.getRecords().forEach(x -> {
            QueryTxRebateInfoRespVo queryTxRebateInfoRespVo = txRebateInfoMapper.queryRebateInfo(x.getAgentId(), x.getCustId(), x.getIndustryClassId());
            if (queryTxRebateInfoRespVo != null) {
                x.setRebateTypeName(queryTxRebateInfoRespVo.getRebateTypeDesc());
                x.setPublicPolicy(queryTxRebateInfoRespVo.getPublicPolicy());
                x.setPublicAfter(queryTxRebateInfoRespVo.getPublicAfter());
                x.setPrivatePolicy(queryTxRebateInfoRespVo.getPrivatePolicy());
                x.setPrivateAfter(queryTxRebateInfoRespVo.getPrivateAfter());
            }
        });
        return page;
    }

    @Override
    public Page<TxBatchUpdateSelectRespVo> queryAdvList(Long corporateId, TxQueryBatchAdvAcctReqVo reqVo) {
        return baseMapper.batchUpdateSelect(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), corporateId, reqVo);
    }

    @Override
    public void importExcel(String createUser, Long corporateId, String fileName) {
        try {
            // 判断文件是否存在
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportTxAdvertiserAcctRecordVo> importTxAdvertiserAcctRecordVos = ExcelUtils.readExcel(inputStream, ImportTxAdvertiserAcctRecordVo.class, 2);
            if (CollectionUtils.isEmpty(importTxAdvertiserAcctRecordVos)) {
                return;
            }
            if (importTxAdvertiserAcctRecordVos.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }
            //队列排队处理导入
            Map<String,Object> importMap = new HashMap<>();
            importMap.put("createUser", createUser);
            importMap.put("corporateId", corporateId);
            importMap.put("fileName", fileName);
            importMap.put("importTxAdvertiserAcctRecordVos", JsonUtils.toJson(importTxAdvertiserAcctRecordVos));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_TX_ADV_ACCT_EXCHANGE, RabbitMqConstant.IMPORT_TX_ADV_ACCT_ROUTING_KEY, JsonUtils.toJson(importMap));
        }catch (BaseServiceException e){
            throw e;
        }catch (IOException e) {
            log.error("导入腾讯广告账户文件异常:", e);
        }
    }

    @Override
    public void doImportExcel(List<ImportTxAdvertiserAcctRecordVo> importTxAdvertiserAcctRecordVos, String createUser, Long corporateId, String fileName) {
        List<ExportImportTxAdvertiserAcctFailRecordVo> exportImportTxAdvertiserAcctFailRecordVos = new ArrayList<>();
        try{
            // 判断同一excel中的账户id不能重复
            List<String> repeatAdvertiserId = importTxAdvertiserAcctRecordVos.stream().collect(Collectors.groupingBy(ImportTxAdvertiserAcctRecordVo::getAdvertiserId)).entrySet().stream().filter(m -> m.getValue().size() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
            List<TxAdvertiserAcctInfo> txAdvertiserAcctInfoArrayList = new ArrayList<>();
            for (ImportTxAdvertiserAcctRecordVo importTxAdvertiserAcctRecordVo : importTxAdvertiserAcctRecordVos) {
                // 判断账户id是否为空
                if (StringUtils.isEmpty(importTxAdvertiserAcctRecordVo.getAdvertiserId())) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "账户id不可为空"));
                    continue;
                }
                if (repeatAdvertiserId.contains(importTxAdvertiserAcctRecordVo.getAdvertiserId())) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "exel中存在相同账户id"));
                    continue;
                }
                // 判断账户id是否被添加
                TxAdvertiserAcctInfo existingTxAdvertiserAcctInfo = baseMapper.selectByAdvertiserIdAndCorporateId(
                        Long.valueOf(importTxAdvertiserAcctRecordVo.getAdvertiserId().trim()), corporateId);
                if (existingTxAdvertiserAcctInfo != null) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "账户id已存在"));
                    continue;
                }
                // 获取代理商信息
                AgentInfo agentInfo = agentInfoService.queryByCorporateIdAgentName(corporateId, GlobalConstant.PLATFORM_TENCENT_ID, importTxAdvertiserAcctRecordVo.getAgentName());
                if (agentInfo == null) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "未匹配到代理商信息"));
                    continue;
                }
                // 获取客户信息
                QueryWrapper<CustomerInfo> customerInfoQueryWrapper = new QueryWrapper<>();
                customerInfoQueryWrapper.eq("t.deleted", 1)
                        .eq("t.cust_name", importTxAdvertiserAcctRecordVo.getCustName().trim())
                        .eq("t.corporate_id", corporateId);
                List<CustomerInfo> customerInfos = customerInfoMapper.findInternalCustomerInfoList(customerInfoQueryWrapper);
                if (CollectionUtils.isEmpty(customerInfos)) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "未匹配到客户信息"));
                    continue;
                }
                if (customerInfos.size() > 1) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "匹配到" + customerInfos.size() + "个客户"));
                    continue;
                }
                if (!StringUtils.hasLength(importTxAdvertiserAcctRecordVo.getAdvertiserName())) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "账户名称不可为空"));
                    continue;
                }
                if(!StringUtils.hasLength(importTxAdvertiserAcctRecordVo.getIndustryClassName())){
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "行业分类不可为空"));
                    continue;
                }
                TxIndustryClassInfo txIndustryClassInfo = txIndustryClassInfoMapper.queryIndustryClassByName(agentInfo.getId(),importTxAdvertiserAcctRecordVo.getIndustryClassName());
                if (txIndustryClassInfo == null) {
                    exportImportTxAdvertiserAcctFailRecordVos.add(this.setImportFailRecord(importTxAdvertiserAcctRecordVo, "行业分类不存在"));
                    continue;
                }
                // 保存数据
                TxAdvertiserAcctInfo txAdvertiserAcctInfo = new TxAdvertiserAcctInfo();
                txAdvertiserAcctInfo.setAdvertiserId(Long.valueOf(importTxAdvertiserAcctRecordVo.getAdvertiserId().trim()));
                txAdvertiserAcctInfo.setAgentId(agentInfo.getId());
                txAdvertiserAcctInfo.setDistributionMode(importTxAdvertiserAcctRecordVo.getDistributionMode());
                txAdvertiserAcctInfo.setCustId(customerInfos.get(0).getId());
                txAdvertiserAcctInfo.setIndustryClassId(txIndustryClassInfo.getId());
                txAdvertiserAcctInfo.setFirstIndustry(importTxAdvertiserAcctRecordVo.getFirstIndustry());
                txAdvertiserAcctInfo.setSecondIndustry(importTxAdvertiserAcctRecordVo.getSecondIndustry());
                txAdvertiserAcctInfo.setAdvertiserName(importTxAdvertiserAcctRecordVo.getAdvertiserName().trim());
                txAdvertiserAcctInfo.setCreateBy(createUser);
                txAdvertiserAcctInfo.setUpdateBy(createUser);
                txAdvertiserAcctInfoArrayList.add(txAdvertiserAcctInfo);
            }
            if (!txAdvertiserAcctInfoArrayList.isEmpty()) {
                txAdvertiserAcctInfoArrayList.forEach(advertiserAcctInfo -> {
                    this.save(advertiserAcctInfo);
                    this.saveAdvertiserAcctRebateInfo(advertiserAcctInfo);
                });
            }
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/txAdImportFailRecord/";
            File saveFile = new File(savePath + saveFileName);
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportImportTxAdvertiserAcctFailRecordVos, ExportImportTxAdvertiserAcctFailRecordVo.class, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "txAdImportFailRecord".concat("/").concat(saveFileName);
            String allPath = baseConfig.customerDownloadPath + "file/downloadfile/txAdImportFailRecord/" + saveFileName;
            FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
            // 发送飞书消息
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (!StringUtils.hasLength(tenantAccessToken)) {
                log.error("获取租户token失败{}", tenantAccessToken);
                return;
            }
            // 获取飞书消息接收人
            LambdaQueryWrapper<SysUser> sysUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
            sysUserLambdaQueryWrapper.eq(SysUser::getDeleted, 1)
                    .eq(SysUser::getId, createUser);
            SysUser sysUser = sysUserMapper.selectOne(sysUserLambdaQueryWrapper);
            if (sysUser == null) {
                log.error("获取用户信息失败{}", createUser);
                return;
            }
            StringBuilder content = new StringBuilder();
            content.append("文件名称: ").append(saveFileName).append("\n");
            content.append("文件总数量: ").append(importTxAdvertiserAcctRecordVos.size()).append("\n");
            content.append("上传成功: ").append(importTxAdvertiserAcctRecordVos.size() - exportImportTxAdvertiserAcctFailRecordVos.size()).append("\n");
            content.append("上传失败: ").append(exportImportTxAdvertiserAcctFailRecordVos.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "腾讯广告账户导入结果通知", content.toString(), "下载失败明细", tosVideoBucketDomain.concat(objectKey), false);
            log.info("广告账户导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }

    // 保存广告账户，返点信息
    private boolean saveAdvertiserAcctRebateInfo(TxAdvertiserAcctInfo adv) {
        QueryTxRebateInfoRespVo queryTxRebateInfoRespVo = txRebateInfoMapper.queryRebateInfo(adv.getAgentId(), adv.getCustId(), adv.getIndustryClassId());
        // 修改上一条广告账户返点信息为失效
        LambdaUpdateWrapper<TxAdvertiserAcctRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(TxAdvertiserAcctRebateInfo::getAdvAcctId, adv.getId()).eq(TxAdvertiserAcctRebateInfo::getDeleted, 1).isNull(TxAdvertiserAcctRebateInfo::getEndTime)
                .set(TxAdvertiserAcctRebateInfo::getEndTime, new Date());
        txAdvertiserAcctRebateInfoMapper.update(rebateInfoLambdaUpdateWrapper);
        if (queryTxRebateInfoRespVo == null) {
            return false;
        }
        //增加一条历史返点变更记录
        TxAdvertiserAcctRebateInfo txAdvertiserAcctRebateInfo = new TxAdvertiserAcctRebateInfo();
        txAdvertiserAcctRebateInfo.setAdvAcctId(adv.getId());
        txAdvertiserAcctRebateInfo.setCustId(adv.getCustId());
        txAdvertiserAcctRebateInfo.setAdvertiserName(adv.getAdvertiserName());
        txAdvertiserAcctRebateInfo.setAdvertiserId(adv.getAdvertiserId());
        txAdvertiserAcctRebateInfo.setAgentId(adv.getAgentId());
        txAdvertiserAcctRebateInfo.setDistributionMode(adv.getDistributionMode());
        txAdvertiserAcctRebateInfo.setFirstIndustry(adv.getFirstIndustry());
        txAdvertiserAcctRebateInfo.setSecondIndustry(adv.getSecondIndustry());
        txAdvertiserAcctRebateInfo.setIndustryClassId(queryTxRebateInfoRespVo.getIndustryClassId());
        txAdvertiserAcctRebateInfo.setRebateTypeId(queryTxRebateInfoRespVo.getRebateTypeId());
        txAdvertiserAcctRebateInfo.setRebateId(queryTxRebateInfoRespVo.getId());
        txAdvertiserAcctRebateInfo.setPublicPolicy(queryTxRebateInfoRespVo.getPublicPolicy());
        txAdvertiserAcctRebateInfo.setPublicAfter(queryTxRebateInfoRespVo.getPublicAfter());
        txAdvertiserAcctRebateInfo.setPrivatePolicy(queryTxRebateInfoRespVo.getPrivatePolicy());
        txAdvertiserAcctRebateInfo.setPrivateAfter(queryTxRebateInfoRespVo.getPrivateAfter());
        txAdvertiserAcctRebateInfo.setCreateBy(adv.getUpdateBy());
        txAdvertiserAcctRebateInfo.setUpdateBy(adv.getUpdateBy());
        return txAdvertiserAcctRebateInfoMapper.insert(txAdvertiserAcctRebateInfo) == 1;
    }

    private void checkRebate(List<TxAdvertiserAcctInfo> advList) {
        List<TxAdvertiserAcctInfo> acctList = new ArrayList<>();
        for (TxAdvertiserAcctInfo adv : advList) {
            //获取生效中的返点
            if (txRebateInfoMapper.queryRebateInfo(adv.getAgentId(), adv.getCustId(), adv.getIndustryClassId()) == null) {
                acctList.add(adv);
            }
        }
        log.info("未查询到返点集合：{}", JsonUtils.toJson(acctList));
        if (!CollectionUtils.isEmpty(acctList)) {
            String custId = acctList.get(0).getCustId();
            //查询客户负责人
            CustomerInfo custInfo = customerInfoMapper.selectById(custId);
            if (custInfo != null) {
                SysUser sysUser = sysUserMapper.selectById(custInfo.getResponsId());
                if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, sysUser.getCorporateId()))) {
                    String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, sysUser.getCorporateId()));
                    String title = "腾讯广告账户未匹配到返点";
                    StringBuilder msg = new StringBuilder();
                    for (TxAdvertiserAcctInfo advInfo : acctList) {
                        msg.append("账户名称：").append(advInfo.getAdvertiserName()).append("\n");
                        msg.append("账户ID：").append(advInfo.getAdvertiserId()).append("\n");
                        msg.append("所属客户：").append(custInfo.getCustName()).append("\n");
                    }
                    msg.append("请及时为账户设置返点，防止客户无法通过小助手进行充值");
                    Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(sysUser.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), title, msg.toString(), false);
                    log.info("广告账户未匹配到返点时发送飞书消息，结果：{}", JsonUtils.toJson(feishuResult));
                } else {
                    log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", sysUser.getCorporateId());
                }
            }
        }
    }

    private ExportImportTxAdvertiserAcctFailRecordVo setImportFailRecord(ImportTxAdvertiserAcctRecordVo importTxAdvertiserAcctRecordVo, String desc) {
        ExportImportTxAdvertiserAcctFailRecordVo exportImportTxAdvertiserAcctFailRecordVo = new ExportImportTxAdvertiserAcctFailRecordVo();
        exportImportTxAdvertiserAcctFailRecordVo.setCustName(importTxAdvertiserAcctRecordVo.getCustName());
        exportImportTxAdvertiserAcctFailRecordVo.setAgentName(importTxAdvertiserAcctRecordVo.getAgentName());
        exportImportTxAdvertiserAcctFailRecordVo.setAdvertiserId(importTxAdvertiserAcctRecordVo.getAdvertiserId());
        exportImportTxAdvertiserAcctFailRecordVo.setAdvertiserName(importTxAdvertiserAcctRecordVo.getAdvertiserName());
        exportImportTxAdvertiserAcctFailRecordVo.setFirstIndustry(importTxAdvertiserAcctRecordVo.getFirstIndustry());
        exportImportTxAdvertiserAcctFailRecordVo.setSecondIndustry(importTxAdvertiserAcctRecordVo.getSecondIndustry());
        exportImportTxAdvertiserAcctFailRecordVo.setDistributionMode(importTxAdvertiserAcctRecordVo.getDistributionMode());
        exportImportTxAdvertiserAcctFailRecordVo.setIndustryClassName(importTxAdvertiserAcctRecordVo.getIndustryClassName());
        exportImportTxAdvertiserAcctFailRecordVo.setDesc(desc);
        return exportImportTxAdvertiserAcctFailRecordVo;
    }


    @Override
    public Map<String, GetAdvertiserInfoRespVo> queryByAdvId(List<Long> advertiserIds, Long corporateId, int tranType) {
        List<GetAdvertiserInfoRespVo> advList = baseMapper.queryByAdvId(advertiserIds, corporateId);
        Map<String, GetAdvertiserInfoRespVo> resultMap = new HashMap<>();
        for (GetAdvertiserInfoRespVo adv : advList) {
            resultMap.put(adv.getAdvertiserId(), adv);
        }
        return resultMap;
    }

    @Override
    public List<TxAdvertiserAcctInfo> querySelectList(String custId, Long agentId) {
        List<TxAdvertiserAcctInfo> txAdvertiserAcctInfoList = baseMapper.selectList(new LambdaQueryWrapper<TxAdvertiserAcctInfo>()
                .select(TxAdvertiserAcctInfo::getAdvertiserId, TxAdvertiserAcctInfo::getAdvertiserName)
                .eq(TxAdvertiserAcctInfo::getCustId, custId)
                .eq(agentId != null, TxAdvertiserAcctInfo::getAgentId, agentId));
        if (CollectionUtil.isEmpty(txAdvertiserAcctInfoList)) {
            return Collections.EMPTY_LIST;
        }
        return txAdvertiserAcctInfoList;
    }

    @Override
    public boolean batchUpdateAdvAcct(Long corporateId, String userId, TxUpdateBatchAdvAcctInfoReqVo reqVo) {
        if (StringUtils.isEmpty(reqVo.getEditCustId()) && reqVo.getIndustryClassId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "编辑信息不可为空");
        }
        TxAdvertiserAcctEditRecord txAdvertiserAcctEditRecord = new TxAdvertiserAcctEditRecord();
        txAdvertiserAcctEditRecord.setCustId(reqVo.getCustId());
        txAdvertiserAcctEditRecord.setAgentId(reqVo.getAgentId());
        JSONObject jsonObject = new JSONObject();
        if (reqVo.getEditCustId() != null) {
            CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getEditCustId());
            jsonObject.put("所属客户", customerInfo.getCustName());
        }
        if (reqVo.getIndustryClassId() != null) {
            TxIndustryClassInfo txIndustryClassInfo = txIndustryClassInfoMapper.selectById(reqVo.getIndustryClassId());
            jsonObject.put("所属行业", txIndustryClassInfo.getIndustryClassName());
        }
        txAdvertiserAcctEditRecord.setEditContent(jsonObject.toString());
        txAdvertiserAcctEditRecord.setCreateBy(userId);
        txAdvertiserAcctEditRecord.setUpdateBy(userId);
        txAdvertiserAcctEditRecordMapper.insert(txAdvertiserAcctEditRecord);
        List<TxAdvertiserAcctInfo> queryTxAdvAcctAdvertisetRespVos;
        // 判断要更改的广告账户选项
        if (reqVo.getOption() == 1) {
            // 更新代理商
            queryTxAdvAcctAdvertisetRespVos = baseMapper.queryAdvertiser(corporateId, reqVo.getAgentId(), reqVo.getCustId(), null);
        } else if (reqVo.getOption() == 2) {
            if (CollectionUtils.isEmpty(reqVo.getIds())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "请选择要批量更新的广告账户");
            }
            queryTxAdvAcctAdvertisetRespVos = baseMapper.queryAdvertiser(corporateId, null, null, reqVo.getIds());
        } else {
            List<Long> idList = Arrays.stream(reqVo.getIdStr().split("\\r?\\n"))
                    .map(String::trim)
                    .map(Long::valueOf)
                    .filter(x -> x != null)
                    .collect(Collectors.toList());
            if (CollectionUtil.isEmpty(idList)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "请选择要批量更新的广告账户");
            }
            queryTxAdvAcctAdvertisetRespVos = baseMapper.queryAdvertiser(corporateId, null, null, idList);

            List<TxAdvertiserAcctInfo> errorInfo = queryTxAdvAcctAdvertisetRespVos.stream().filter(x -> !ObjectUtil.equal(x.getAgentId(), reqVo.getAgentId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(errorInfo)) {
                String errorIds = errorInfo.stream().map(x -> String.valueOf(x.getAdvertiserId())).collect(Collectors.joining(","));
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户id:{" + errorIds + "}不属于当前代理商");
            }

            if (!StringUtils.isEmpty(reqVo.getCustId())) {
                errorInfo = queryTxAdvAcctAdvertisetRespVos.stream().filter(x -> !ObjectUtil.equal(x.getCustId(), reqVo.getCustId())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(errorInfo)) {
                    String errorIds = errorInfo.stream().map(x -> String.valueOf(x.getAdvertiserId())).collect(Collectors.joining(","));
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户id:{" + errorIds + "}不属于当前客户");
                }
            }
        }
        if (CollectionUtils.isEmpty(queryTxAdvAcctAdvertisetRespVos)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "未查询到广告账户信息");
        }
        CompletableFuture.runAsync(() -> {
            this.batchUpdate(txAdvertiserAcctEditRecord, queryTxAdvAcctAdvertisetRespVos, reqVo);
        });
        return false;
    }

    private void batchUpdate(TxAdvertiserAcctEditRecord advertiserAcctEditRecord, List<TxAdvertiserAcctInfo> queryAdvAcctAdvertisetRespVos, TxUpdateBatchAdvAcctInfoReqVo reqVo) {
        List<TxAdvertiserAcctInfo> updateAdvAcctAdvertisetRespVos = new ArrayList<>();
        List<TxAdvertiserAcctEditRecordDetail> advAcctEditRecordDetails = new ArrayList<>();
        for (TxAdvertiserAcctInfo adv : queryAdvAcctAdvertisetRespVos) {
            String lockKey = String.format(RedisKeyConstant.OCEAN_AD_ACCOUNT_UPDATE_LOCK_KEY, adv.getAdvertiserId());
            if (redisUtils.exists(lockKey)){
                continue;
            }
            redisUtils.lock(lockKey, "1", 10);
            // 判断批量编辑是否发生修改
            boolean isUpdate = reqVo.getEditCustId() != null && !reqVo.getEditCustId().equals(adv.getCustId());
            if (reqVo.getIndustryClassId() != null && !reqVo.getIndustryClassId().equals(adv.getIndustryClassId())){
                isUpdate =true;
            }
            if(isUpdate){
                //更新明细
                TxAdvertiserAcctEditRecordDetail advAcctEditRecordDetail = new TxAdvertiserAcctEditRecordDetail();
                advAcctEditRecordDetail.setAdvertiserAcctEditRecordId(advertiserAcctEditRecord.getId());
                advAcctEditRecordDetail.setAdvertiserId(adv.getAdvertiserId());
                advAcctEditRecordDetail.setAdvertiserName(adv.getAdvertiserName());
                advAcctEditRecordDetail.setBeforeIndustryClassId(adv.getIndustryClassId());
                advAcctEditRecordDetail.setBeforeCustId(adv.getCustId());
                adv.setCustId(reqVo.getEditCustId() == null ? adv.getCustId() : reqVo.getEditCustId());
                adv.setIndustryClassId(reqVo.getIndustryClassId() == null ? adv.getIndustryClassId() : reqVo.getIndustryClassId());
                adv.setUpdateBy(advertiserAcctEditRecord.getUpdateBy());
                advAcctEditRecordDetails.add(advAcctEditRecordDetail);
                updateAdvAcctAdvertisetRespVos.add(adv);
                this.saveAdvertiserAcctRebateInfo(adv);
            }
            redisUtils.delete(lockKey);
        }
        if (!CollectionUtils.isEmpty(advAcctEditRecordDetails)){
            advertiserAcctEditRecord.setEditTotal(advAcctEditRecordDetails.size());
            advertiserAcctEditRecord.setStatus(2);
            txAdvertiserAcctEditRecordMapper.updateById(advertiserAcctEditRecord);
            txAdvertiserAcctEditRecordDetailMapper.insert(advAcctEditRecordDetails);
            this.updateBatchById(updateAdvAcctAdvertisetRespVos);
        } else {
            // 为空，删除编辑记录
            LambdaUpdateWrapper<TxAdvertiserAcctEditRecord> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(TxAdvertiserAcctEditRecord::getId, advertiserAcctEditRecord.getId())
                    .set(TxAdvertiserAcctEditRecord::getDeleted, 0);
            txAdvertiserAcctEditRecordMapper.update(advertiserAcctEditRecord, updateWrapper);
        }
    }

    @Override
    public java.util.List<String> findExistingAccountIds(java.util.List<String> advertiserIds, Long corporateId) {
        if (corporateId == null || advertiserIds == null || advertiserIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return baseMapper.findExistingAccountIds(advertiserIds, corporateId);
    }
}

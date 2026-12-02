package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Validator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.xhs.XhsAcctTypeInfo;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.XhsRebateInfo;
import com.semple.manager.base.bean.xhs.vo.ExportImportXhsAdvertiserAcctFailRecordVo;
import com.semple.manager.base.bean.xhs.vo.ImportXhsAdvertiserAcctRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.XhsAppSceneEnum;
import com.semple.manager.base.enums.XhsOperationTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.xhs.*;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.xhs.AddXhsAdvertiserAcctInfo;
import com.semple.manager.base.vo.req.xhs.XhsAcctTypeInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAdvertiserAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsAdvertiserAcctInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsBrandUserIdRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.feign.out.XhsAccountFeignService;
import com.semple.manager.feign.out.XhsFeignService;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年03月18日 18:07
 * @description
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class  XhsAdvertiserAcctInfoServiceImpl extends ServiceImpl<XhsAdvertiserAcctInfoMapper, XhsAdvertiserAcctInfo > implements XhsAdvertiserAcctInfoService {

    private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    private final BaseConfig baseConfig;

    private final XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

    private final AgentInfoService agentInfoService;

    private final XhsRebateInfoMapper xhsRebateInfoMapper;

    private final RabbitTemplate rabbitTemplate;

    private final XhsRebateInsertApprovalDetailMapper xhsRebateInsertApprovalDetailMapper;

    private final XhsRebateUpdateApprovalDetailMapper xhsRebateUpdateApprovalDetailMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final OneStopAuthInfoService oneStopAuthInfoService;

    private final XhsAccountFeignService xhsAccountFeignService;

    private final XhsFeignService xhsFeignService;

    @Override
    public Boolean addXhsAdvertiserAcctInfo(String userId,AddXhsAdvertiserAcctInfo addXhsAdvertiserAcctInfo) {
        // 判断投放账号是否存在
        LambdaQueryWrapper<XhsAdvertiserAcctInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsAdvertiserAcctInfo::getCampaignAccountId, addXhsAdvertiserAcctInfo.getCampaignAccountId())
                .eq(XhsAdvertiserAcctInfo::getDeleted, 1);
        if (this.count(queryWrapper)>0){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"投放账号ID不可重复");
        }
        // 判断子账户id是否存在
        LambdaQueryWrapper<XhsAdvertiserAcctInfo> queryWrapper1 =  new LambdaQueryWrapper<>();
        queryWrapper1.eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, addXhsAdvertiserAcctInfo.getSubAdvertiserId())
                .eq(XhsAdvertiserAcctInfo::getDeleted, 1);
        if (this.count(queryWrapper1)>0){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"子账号ID不可重复");
        }
        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = new XhsAdvertiserAcctInfo();
        xhsAdvertiserAcctInfo.setSubAdvertiserName(addXhsAdvertiserAcctInfo.getSubAdvertiserName());
        String subAdvertiserId =  addXhsAdvertiserAcctInfo.getSubAdvertiserId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
        String campaignAccountId = addXhsAdvertiserAcctInfo.getCampaignAccountId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
        xhsAdvertiserAcctInfo.setSubAdvertiserId(subAdvertiserId);
        xhsAdvertiserAcctInfo.setCampaignAccountId(campaignAccountId);
        xhsAdvertiserAcctInfo.setBrandAdvertiser(addXhsAdvertiserAcctInfo.getBrandAdvertiser());
        xhsAdvertiserAcctInfo.setOpenSubject(addXhsAdvertiserAcctInfo.getOpenSubject());
        xhsAdvertiserAcctInfo.setAccountIndustry(addXhsAdvertiserAcctInfo.getAccountIndustry());
        xhsAdvertiserAcctInfo.setEmail(addXhsAdvertiserAcctInfo.getEmail());
        xhsAdvertiserAcctInfo.setAgentId(addXhsAdvertiserAcctInfo.getAgentId());
        xhsAdvertiserAcctInfo.setOpenTime(addXhsAdvertiserAcctInfo.getOpenTime());
        xhsAdvertiserAcctInfo.setCustId(addXhsAdvertiserAcctInfo.getCustId());
        xhsAdvertiserAcctInfo.setOperationType(addXhsAdvertiserAcctInfo.getOperationType());
        xhsAdvertiserAcctInfo.setStatus(1);
        xhsAdvertiserAcctInfo.setCreateBy(userId);
        xhsAdvertiserAcctInfo.setUpdateBy(userId);
        return this.save(xhsAdvertiserAcctInfo);
    }

    @Override
    public Page<QueryXhsAdvertiserAcctInfoRespVo> findPage(XhsAdvertiserAcctInfoPageReqVo param) {
        Page<QueryXhsAdvertiserAcctInfoRespVo> page = xhsAdvertiserAcctInfoMapper.findPage(new Page<>(param.getPageIndex(), param.getPageSize()), param.getCustId(), param.getSubAdvertiserName(), param.getCorporateId());
        if (!CollectionUtils.isEmpty(page.getRecords())){
            page.getRecords().forEach(queryXhsAdvertiserAcctInfoRespVo -> {
                if (queryXhsAdvertiserAcctInfoRespVo.getOperationType() == null){
                    return;
                }
                queryXhsAdvertiserAcctInfoRespVo.setOperationTypeDesc(XhsOperationTypeEnum.getByCode(queryXhsAdvertiserAcctInfoRespVo.getOperationType()).getValue());
            });
        }
        return page;
    }

    @Override
    public Boolean deletedById(String id,String userId) {
        // 判断广告账户是存在
        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = this.getById(Long.valueOf(id));
        if (xhsAdvertiserAcctInfo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "广告账户不存在");
        }

        //审批中的新增返点
        Long countByInsert = xhsRebateInsertApprovalDetailMapper.queryCountByEffectiveStatusAndAcctId(Long.valueOf(id), Arrays.asList(ApprovalStatusEnum.PENDING_APPROVAL.getCode()));
        if (countByInsert > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法删除，存在审批中的新增返点");
        }
        //审批中的更新返点
        Long countByUpdate = xhsRebateUpdateApprovalDetailMapper.queryCountByEffectiveStatusAndAcctId(Long.valueOf(id), Arrays.asList(ApprovalStatusEnum.PENDING_APPROVAL.getCode()));
        if (countByUpdate > 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法删除，存在审批中的更新返点");
        }

        LambdaUpdateWrapper<XhsAdvertiserAcctInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(XhsAdvertiserAcctInfo::getId,id)
                .set(XhsAdvertiserAcctInfo::getDeleted,0)
                .set(XhsAdvertiserAcctInfo::getUpdateBy,userId)
                .set(XhsAdvertiserAcctInfo::getUpdateTime,new Date());
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateStatus(String id, Integer status, String userId) {
        // 判断广告账户是存在
        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = this.getById(Long.valueOf(id));
        if (xhsAdvertiserAcctInfo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "广告账户不存在");
        }
        xhsAdvertiserAcctInfo.setStatus(status);
        xhsAdvertiserAcctInfo.setUpdateBy(userId);
        return this.updateById(xhsAdvertiserAcctInfo);
    }

    @Override
    @Transactional
    public Boolean updateXhsAdvertiserAcctInfo(String userId,XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo) {
        if (xhsAdvertiserAcctInfo.getId() == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"广告账户ID不可为空");
        }
        XhsAdvertiserAcctInfo advertiserAcctInfo = this.getById(xhsAdvertiserAcctInfo.getId());
        if (advertiserAcctInfo==null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"广告账户不存在");
        }
        // 判断是否修改客户，如果修改客户，需要将关联的生效中的返点修改为失效，待生效的返点删除
        if (!advertiserAcctInfo.getCustId().equals(xhsAdvertiserAcctInfo.getCustId())){
            // 修改该广告账户关联的生效中的返点为失效
            xhsRebateInfoMapper.update(null,new LambdaUpdateWrapper<>(XhsRebateInfo.class).set(XhsRebateInfo::getEndTime,new Date())
                            .set(XhsRebateInfo::getEffectiveStatusCode,"EXPIRED_EFFECTIVE")
                    .eq(XhsRebateInfo::getAdvertiserAcctInfoId,xhsAdvertiserAcctInfo.getId())
                    .eq(XhsRebateInfo::getCustId,advertiserAcctInfo.getCustId())
                    .eq(XhsRebateInfo::getEffectiveStatusCode,"IN_EFFECTIVE")
                    .eq(XhsRebateInfo::getDeleted,1));
            // 删除该广告账户关联的待生效的返点为删除
            xhsRebateInfoMapper.update(null,new LambdaUpdateWrapper<>(XhsRebateInfo.class).set(XhsRebateInfo::getDeleted,0)
                    .eq(XhsRebateInfo::getAdvertiserAcctInfoId,xhsAdvertiserAcctInfo.getId())
                    .eq(XhsRebateInfo::getCustId,advertiserAcctInfo.getCustId())
                    .eq(XhsRebateInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE")
                    .eq(XhsRebateInfo::getDeleted,1));
        }
        xhsAdvertiserAcctInfo.setSubAdvertiserId(advertiserAcctInfo.getSubAdvertiserId());
        xhsAdvertiserAcctInfo.setUpdateBy(userId);
        xhsAdvertiserAcctInfo.setUpdateTime(new Date());
        return this.updateById(xhsAdvertiserAcctInfo);
    }

    @Override
    public void importExcel(String createUser, Long corporateId,String fileName) {
        try {
            String path = baseConfig.customerDownloadPath + "file/uploadfile/xhsAdImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportXhsAdvertiserAcctRecordVo> importAdvertiserAcctRecordVos = ExcelUtils.readExcel(inputStream, ImportXhsAdvertiserAcctRecordVo.class, 1);
            if (CollectionUtils.isEmpty(importAdvertiserAcctRecordVos)) {
                return;
            }
            if (importAdvertiserAcctRecordVos.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }
            // 去除 subAdvertiserId 和 campaignAccountId 的空格
            importAdvertiserAcctRecordVos.forEach(vo -> {
                if (StringUtils.isEmpty(vo.getSubAdvertiserId())) {
                    vo.setSubAdvertiserId(vo.getSubAdvertiserId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", ""));
                }
                if (StringUtils.isEmpty(vo.getCampaignAccountId())) {
                    vo.setCampaignAccountId(vo.getCampaignAccountId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", ""));
                }
            });
            //队列排队处理导入
            Map<String,Object> importMap = new HashMap<>();
            importMap.put("createUser", createUser);
            importMap.put("corporateId", corporateId);
            importMap.put("fileName", fileName);
            importMap.put("importAdvertiserAcctRecordVos", JsonUtils.toJson(importAdvertiserAcctRecordVos));
            rabbitTemplate.convertAndSend(RabbitMqConstant.IMPORT_XHS_ADV_ACCT_EXCHANGE, RabbitMqConstant.IMPORT_XHS_ADV_ACCT_ROUTING_KEY, JsonUtils.toJson(importMap));
        }catch (BaseServiceException e){
            throw e;
        }catch (Exception e){
            log.error("导入文件异常:", e);
        }
    }


    @Override
    public void doImportExcel(List<ImportXhsAdvertiserAcctRecordVo> importAdvertiserAcctRecordVos, String createUser, Long corporateId, String fileName) {
        try{
            List<ExportImportXhsAdvertiserAcctFailRecordVo> exportImportXhsAdvertiserAcctFailRecordVos = new ArrayList<>();
            //去空格
            importAdvertiserAcctRecordVos.forEach(TrimFieldsUtil::trimStringFields);
            // 过滤掉子账户ID为空的数据
            List<ImportXhsAdvertiserAcctRecordVo> filteredRecordVos = importAdvertiserAcctRecordVos.stream()
                    .filter(record -> !StringUtils.isEmpty(record.getCampaignAccountId()))
                    .collect(Collectors.toList());
            // 找出excel中重复的投放账号ID
            List<String> repeatCampaignAccountId = filteredRecordVos.stream().collect(Collectors.groupingBy(ImportXhsAdvertiserAcctRecordVo::getCampaignAccountId)).entrySet().stream().filter(m -> m.getValue().size() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
            // 找出excel中重复的子账户ID
            List<ImportXhsAdvertiserAcctRecordVo> filteredRecordVos1 = importAdvertiserAcctRecordVos.stream()
                    .filter(record -> !StringUtils.isEmpty(record.getSubAdvertiserId()))
                    .collect(Collectors.toList());
            List<String> repeatSubAdvertiserId = filteredRecordVos1.stream().collect(Collectors.groupingBy(ImportXhsAdvertiserAcctRecordVo::getSubAdvertiserId)).entrySet().stream().filter(m -> m.getValue().size() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
            List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfos = new ArrayList<>();
            for (ImportXhsAdvertiserAcctRecordVo importAdvertiserAcctRecordVo : importAdvertiserAcctRecordVos) {
                if (repeatCampaignAccountId.contains(importAdvertiserAcctRecordVo.getCampaignAccountId())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "excel中存在重复的投放账号"));
                    continue;
                }
                if (repeatSubAdvertiserId.contains(importAdvertiserAcctRecordVo.getSubAdvertiserId())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "excel中存在重复的子账户ID"));
                    continue;
                }
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getSubAdvertiserId())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "子账户ID不可为空"));
                    continue;
                }
                LambdaQueryWrapper<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoLambdaQueryWrapper =  new LambdaQueryWrapper<>();
                xhsAdvertiserAcctInfoLambdaQueryWrapper.eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, importAdvertiserAcctRecordVo.getSubAdvertiserId())
                        .eq(XhsAdvertiserAcctInfo::getDeleted, 1);
                if (this.count(xhsAdvertiserAcctInfoLambdaQueryWrapper)>0){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "子账号ID不可重复"));
                    continue;
                }
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getSubAdvertiserName())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "子账户名称不可为空"));
                    continue;
                }
                // 校验邮箱格式
                if(!StringUtils.isEmpty(importAdvertiserAcctRecordVo.getEmail()) && !Validator.isEmail(importAdvertiserAcctRecordVo.getEmail())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "邮箱格式错误"));
                    continue;
                }
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getOpenTime())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "开户时间不可为空"));
                    continue;
                }
                if (!DateUtils.isValidTimeFormat(importAdvertiserAcctRecordVo.getOpenTime(), DateUtils.DATETIME_FORMAT) && !DateUtils.isValidTimeFormat(importAdvertiserAcctRecordVo.getOpenTime(), DateUtils.DATETIME_FORMAT_SLASH)){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "开户时间格式错误"));
                    continue;
                }
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getOperationTypeDesc())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "运营类型不可为空"));
                    continue;
                }
                if (!XhsOperationTypeEnum.AGENCY_OPERATION.getValue().equals(importAdvertiserAcctRecordVo.getOperationTypeDesc().trim()) && !XhsOperationTypeEnum.TRAFFIC_ACQUISITION.getValue().equals(importAdvertiserAcctRecordVo.getOperationTypeDesc().trim())) {
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "运营类型错误"));
                    continue;
                }
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getCampaignAccountId())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "投放账号ID不可为空"));
                    continue;
                }
                // 判断代理商是否存在
                LambdaQueryWrapper<AgentInfo> agentInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                agentInfoLambdaQueryWrapper.eq(AgentInfo::getAgentName, importAdvertiserAcctRecordVo.getAgentName())
                        .eq(AgentInfo::getDeleted, 1);
                AgentInfo agentInfo = agentInfoService.queryByCorporateIdAgentName(corporateId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID, importAdvertiserAcctRecordVo.getAgentName());
                if (agentInfo == null){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "未匹配到代理商信息"));
                    continue;
                }
                // 判断投放账号是否存在
                LambdaQueryWrapper<XhsAdvertiserAcctInfo> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(XhsAdvertiserAcctInfo::getCampaignAccountId, importAdvertiserAcctRecordVo.getCampaignAccountId())
                        .eq(XhsAdvertiserAcctInfo::getDeleted, 1);
                if (this.count(queryWrapper)>0){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "投放账号ID不可重复"));
                    continue;
                }
                if (StringUtils.isEmpty(importAdvertiserAcctRecordVo.getCustName())){
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "所属客户不可为空"));
                    continue;
                }
                QueryWrapper<CustomerInfo> customerInfoQueryWrapper = new QueryWrapper<>();
                customerInfoQueryWrapper.eq("t.deleted", 1)
                        .eq("t.cust_name", importAdvertiserAcctRecordVo.getCustName().trim())
                        .eq("t.corporate_id", corporateId);
                List<CustomerInfo> customerInfos = customerInfoMapper.findInternalCustomerInfoList(customerInfoQueryWrapper);
                if (CollectionUtils.isEmpty(customerInfos)) {
                    exportImportXhsAdvertiserAcctFailRecordVos.add(this.exportImportXhsAdvertiserAcctFailRecordVo(importAdvertiserAcctRecordVo, "未匹配到客户信息"));
                    continue;
                }
                XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = new XhsAdvertiserAcctInfo();
                xhsAdvertiserAcctInfo.setSubAdvertiserName(importAdvertiserAcctRecordVo.getSubAdvertiserName());
                xhsAdvertiserAcctInfo.setSubAdvertiserId(importAdvertiserAcctRecordVo.getSubAdvertiserId());
                xhsAdvertiserAcctInfo.setCampaignAccountId(importAdvertiserAcctRecordVo.getCampaignAccountId());
                xhsAdvertiserAcctInfo.setBrandAdvertiser(importAdvertiserAcctRecordVo.getBrandAdvertiser());
                xhsAdvertiserAcctInfo.setOpenSubject(importAdvertiserAcctRecordVo.getOpenSubject());
                xhsAdvertiserAcctInfo.setAccountIndustry(importAdvertiserAcctRecordVo.getAccountIndustry());
                xhsAdvertiserAcctInfo.setAgentId(agentInfo.getId());
                xhsAdvertiserAcctInfo.setEmail(importAdvertiserAcctRecordVo.getEmail());
                if (DateUtils.isValidTimeFormat(importAdvertiserAcctRecordVo.getOpenTime(), DateUtils.DATETIME_FORMAT)){
                    xhsAdvertiserAcctInfo.setOpenTime(DateUtils.strToDateTime(importAdvertiserAcctRecordVo.getOpenTime(), DateUtils.DATETIME_FORMAT));
                } else {
                    xhsAdvertiserAcctInfo.setOpenTime(DateUtils.strToDateTime(importAdvertiserAcctRecordVo.getOpenTime(), DateUtils.DATETIME_FORMAT_SLASH));
                }
                if (XhsOperationTypeEnum.AGENCY_OPERATION.getValue().equals(importAdvertiserAcctRecordVo.getOperationTypeDesc().trim())) {
                    xhsAdvertiserAcctInfo.setOperationType(XhsOperationTypeEnum.AGENCY_OPERATION.getCode());
                } else if (XhsOperationTypeEnum.TRAFFIC_ACQUISITION.getValue().equals(importAdvertiserAcctRecordVo.getOperationTypeDesc().trim())){
                    xhsAdvertiserAcctInfo.setOperationType(XhsOperationTypeEnum.TRAFFIC_ACQUISITION.getCode());
                }
                xhsAdvertiserAcctInfo.setCustId(customerInfos.get(0).getId());
                xhsAdvertiserAcctInfo.setStatus(1);
                xhsAdvertiserAcctInfo.setCreateBy(createUser);
                xhsAdvertiserAcctInfo.setUpdateBy(createUser);
                xhsAdvertiserAcctInfos.add(xhsAdvertiserAcctInfo);
            }
            if (!CollectionUtils.isEmpty(xhsAdvertiserAcctInfos)){
                this.saveBatch(xhsAdvertiserAcctInfos);
            }
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/xhsAdImportFailRecord/";
            File saveFile = new File(savePath + saveFileName);
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportImportXhsAdvertiserAcctFailRecordVos, ExportImportXhsAdvertiserAcctFailRecordVo.class, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "custPayRecord".concat("/").concat(saveFileName);
            String allPath = baseConfig.customerDownloadPath + "file/downloadfile/xhsAdImportFailRecord/" + saveFileName;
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
            content.append("导入数量: ").append(importAdvertiserAcctRecordVos.size()).append("\n");
            content.append("导入成功数: ").append(importAdvertiserAcctRecordVos.size() - exportImportXhsAdvertiserAcctFailRecordVos.size()).append("\n");
            content.append("导入失败数: ").append(exportImportXhsAdvertiserAcctFailRecordVos.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "广告账户导入结果通知", content.toString(), "下载失败明细", tosVideoBucketDomain.concat(objectKey), false);
            log.debug("广告账户导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        }catch (Exception e){

        }
    }


    @Override
    public String uploadImportExcel(MultipartFile multipartFile) {
        if (multipartFile.isEmpty()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "参数不可为空");
        }
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String historyFileName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String fileName = historyFileName + System.currentTimeMillis() + suffix;
        String path = baseConfig.customerDownloadPath + "file/uploadfile/xhsAdImportRecord/" + fileName;
        try {
            multipartFile.transferTo(new File(path));
        } catch (IOException e) {
            log.error("上传小红书广告账户记录失败{}", e);
            throw new BaseServiceException(ExceptionEnum.FILE_UPLOAD_ERROR);
        }
        return fileName;
    }

    @Override
    public QueryXhsAdvertiserAcctInfoRespVo findBySubAdvertiserId(String subAdvertiserId) {
        QueryXhsAdvertiserAcctInfoRespVo queryXhsAdvertiserAcctInfoRespVo = xhsAdvertiserAcctInfoMapper.findBySubAdvertiserId(subAdvertiserId);
        if (queryXhsAdvertiserAcctInfoRespVo == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "子账户ID不存在");
        }
        return queryXhsAdvertiserAcctInfoRespVo;
    }

    private ExportImportXhsAdvertiserAcctFailRecordVo exportImportXhsAdvertiserAcctFailRecordVo(ImportXhsAdvertiserAcctRecordVo importAdvertiserAcctRecordVo, String remark){
        ExportImportXhsAdvertiserAcctFailRecordVo exportImportXhsAdvertiserAcctFailRecordVo = new ExportImportXhsAdvertiserAcctFailRecordVo();
        exportImportXhsAdvertiserAcctFailRecordVo.setSubAdvertiserName(importAdvertiserAcctRecordVo.getSubAdvertiserName());
        exportImportXhsAdvertiserAcctFailRecordVo.setSubAdvertiserId(importAdvertiserAcctRecordVo.getSubAdvertiserId());
        exportImportXhsAdvertiserAcctFailRecordVo.setCampaignAccountId(importAdvertiserAcctRecordVo.getCampaignAccountId());
        exportImportXhsAdvertiserAcctFailRecordVo.setBrandAdvertiser(importAdvertiserAcctRecordVo.getBrandAdvertiser());
        exportImportXhsAdvertiserAcctFailRecordVo.setOpenSubject(importAdvertiserAcctRecordVo.getOpenSubject());
        exportImportXhsAdvertiserAcctFailRecordVo.setAccountIndustry(importAdvertiserAcctRecordVo.getAccountIndustry());
        exportImportXhsAdvertiserAcctFailRecordVo.setEmail(importAdvertiserAcctRecordVo.getEmail());
        exportImportXhsAdvertiserAcctFailRecordVo.setOpenTime(importAdvertiserAcctRecordVo.getOpenTime());
        exportImportXhsAdvertiserAcctFailRecordVo.setCustName(importAdvertiserAcctRecordVo.getCustName());
        exportImportXhsAdvertiserAcctFailRecordVo.setAgentName(importAdvertiserAcctRecordVo.getAgentName());
        exportImportXhsAdvertiserAcctFailRecordVo.setOperationTypeDesc(importAdvertiserAcctRecordVo.getOperationTypeDesc());
        exportImportXhsAdvertiserAcctFailRecordVo.setRemarks(remark);
        return exportImportXhsAdvertiserAcctFailRecordVo;
    }

    @Override
    public Map<String, GetXhsAdvertiserInfoRespVo> queryByCampaignAccountId(List<String> campaignAccountIds) {
        List<GetXhsAdvertiserInfoRespVo> advList = baseMapper.queryByCampaignAccountId(campaignAccountIds);
        if (CollectionUtil.isEmpty(advList)) {
            return Collections.EMPTY_MAP;
        }

        List<Long> agentIds = advList.stream().map(GetXhsAdvertiserInfoRespVo::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, List<XhsAcctTypeInfo>> XhsAcctTypeInfoMap = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>().in(XhsAcctTypeInfo::getAgentId, agentIds)).stream().collect(Collectors.groupingBy(XhsAcctTypeInfo::getAgentId));

        advList.forEach(x -> {
            //todo 设置默认app类型
            x.setAppTypeCode(XhsAppSceneEnum.SPOTLIGHT.getType());

            x.setAppTypeName(XhsAppSceneEnum.getByType(x.getAppTypeCode()).getMsg());

            x.setXhsAcctTypeInfoReqVoList(XhsAcctTypeInfoMap.containsKey(x.getAgentId()) ? BeanUtil.copyToList(XhsAcctTypeInfoMap.get(x.getAgentId()), XhsAcctTypeInfoReqVo.class) : Collections.EMPTY_LIST);
        });

        return advList.stream().collect(Collectors.toMap(GetXhsAdvertiserInfoRespVo::getCampaignAccountId, Function.identity()));
    }

    @Override
    public Map<String, GetXhsAdvertiserInfoRespVo> queryBySubAdvertiserId(List<String> subAdvertiserIds) {
        List<GetXhsAdvertiserInfoRespVo> advList = baseMapper.queryByCampaignAccountId(subAdvertiserIds);
        if (CollectionUtil.isEmpty(advList)) {
            return Collections.EMPTY_MAP;
        }

        List<Long> agentIds = advList.stream().map(GetXhsAdvertiserInfoRespVo::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, List<XhsAcctTypeInfo>> XhsAcctTypeInfoMap = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>().in(XhsAcctTypeInfo::getAgentId, agentIds)).stream().collect(Collectors.groupingBy(XhsAcctTypeInfo::getAgentId));

        advList.forEach(x -> {
            //todo 设置默认app类型
            x.setAppTypeCode(XhsAppSceneEnum.SPOTLIGHT.getType());

            x.setAppTypeName(XhsAppSceneEnum.getByType(x.getAppTypeCode()).getMsg());

            x.setXhsAcctTypeInfoReqVoList(XhsAcctTypeInfoMap.containsKey(x.getAgentId()) ? BeanUtil.copyToList(XhsAcctTypeInfoMap.get(x.getAgentId()), XhsAcctTypeInfoReqVo.class) : Collections.EMPTY_LIST);
        });

        return advList.stream().collect(Collectors.toMap(GetXhsAdvertiserInfoRespVo::getSubAdvertiserId, Function.identity()));
    }

    @Override
    public GetXhsAdvertiserInfoRespVo getByAdvId(String subAdvertiserId) {
        XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = baseMapper.selectOne(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .eq(XhsAdvertiserAcctInfo::getSubAdvertiserId, subAdvertiserId));
        if (xhsAdvertiserAcctInfo == null) {
            return null;
        }
        return BeanUtil.copyProperties(xhsAdvertiserAcctInfo, GetXhsAdvertiserInfoRespVo.class);
    }

    @Override
    public List<QueryXhsAdvertiserAcctInfoRespVo> querySelectList(String custId, Long agentId) {
        List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList = baseMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .select(XhsAdvertiserAcctInfo::getSubAdvertiserId, XhsAdvertiserAcctInfo::getSubAdvertiserName)
                .eq(XhsAdvertiserAcctInfo::getCustId, custId)
                .eq(agentId != null, XhsAdvertiserAcctInfo::getAgentId, agentId));
        if (CollectionUtil.isEmpty(xhsAdvertiserAcctInfoList)) {
            return Collections.EMPTY_LIST;
        }

        return BeanUtil.copyToList(xhsAdvertiserAcctInfoList, QueryXhsAdvertiserAcctInfoRespVo.class);
    }

    @Override
    public List<XhsBrandUserIdRespVo> queryXhsBrandUserInfo() {
        List<AgentInfo> agentInfos = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>().eq(AgentInfo::getPlatformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID).eq(AgentInfo::getAgentType, 1));
        if (CollectionUtils.isEmpty(agentInfos)) {
            return Collections.EMPTY_LIST;
        }

        //投放账户id-主体id
        List<XhsBrandUserIdRespVo> list = new ArrayList<>();
        for (AgentInfo agentInfo : agentInfos) {
            // 获取代理商配置信息
            List<OneStopAuthInfoRespVo> oneStopAuthInfoRespVoList = oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentInfo.getId(), GlobalConstant.AGENT_TYPE_XHS_SPOTLIGHT);
            if (CollectionUtils.isEmpty(oneStopAuthInfoRespVoList)) {
                continue;
            }
            // 获取代理上小红书账户分类信息
            List<XhsAcctTypeInfo> xhsAcctTypeInfos = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<>(XhsAcctTypeInfo.class).eq(XhsAcctTypeInfo::getAgentId, agentInfo.getId()).eq(XhsAcctTypeInfo::getDeleted, 1));
            if (CollectionUtils.isEmpty(xhsAcctTypeInfos)) {
                continue;
            }

            // 获取小红书token
            Result<String> tokenResp = xhsFeignService.getToken(oneStopAuthInfoRespVoList.get(0).getAppId());
            if (!tokenResp.getCode().equals("000000") || tokenResp.getData() == null) {
                log.error("获取小红书授权token失败，appId={}", oneStopAuthInfoRespVoList.get(0).getAppId());
                continue;
            }
            if (org.apache.commons.lang3.StringUtils.isEmpty(tokenResp.getData())) {
                continue;
            }

            int page = 1, pageSize = 500;
            while (true) {
                Result<XhsSubAccountPageRespVo> xhsSubAccountPageRespVoResult = xhsAccountFeignService.queryXhsSubAccount(tokenResp.getData(), xhsAcctTypeInfos.get(0).getAcctId(), page, pageSize, null, null, null);
                if (!xhsSubAccountPageRespVoResult.getCode().equals("000000") || xhsSubAccountPageRespVoResult.getData() == null) {
                    log.error("获取小红书代理商下子账户列表失败，Token={},acctid={}", tokenResp.getData(), xhsAcctTypeInfos.get(0).getAcctId());
                    break;
                }
                if (xhsSubAccountPageRespVoResult.getData().getTotal() < pageSize) {
                    break;
                }

                if (xhsSubAccountPageRespVoResult.getData().getTotal() > 0) {
                    xhsSubAccountPageRespVoResult.getData().getList().forEach(x -> list.add(new XhsBrandUserIdRespVo(x.getAdvertiserId(), x.getBrandUserId(), x.getCompanyName())));
                }
                page++;
            }
        }
        return list;
    }
}

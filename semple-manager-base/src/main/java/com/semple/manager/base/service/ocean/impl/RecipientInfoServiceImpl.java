package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ComTokenVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.RecipientContentTypeMapper;
import com.semple.manager.base.mapper.ocean.RecipientInfoMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.FeishuImService;
import com.semple.manager.base.service.ocean.RecipientInfoService;
import com.semple.manager.base.service.ocean.RecipientReceivedNotificationService;
import com.semple.manager.base.utils.MD5encipherUtil;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRecipientInfoReqVo;
import com.semple.manager.base.vo.req.AddRecipientReceivedNotificationReqVo;
import com.semple.manager.base.vo.req.RecipientInfoSendFeiShuReqVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoSelectRespVo;
import com.semple.manager.feign.quartz.JobFeignService;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className RecipientInfoServiceImpl
 * @date 2024/7/4
 * @description 收款信息service实现
 */
@Service
@Slf4j
public class RecipientInfoServiceImpl extends ServiceImpl<RecipientInfoMapper, RecipientInfo> implements RecipientInfoService {

    @Autowired
    private RecipientInfoMapper recipientInfoMapper;

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private RecipientReceivedNotificationService recipientReceivedNotificationService;
    @Autowired
    private RecipientContentTypeMapper recipientContentTypeMapper;

    @Autowired
    private JobFeignService jobFeignService;
    @Autowired
    private FeishuImService feishuImService;



    @Override
    @Transactional
    public Boolean insert(Long corporateId, String createBy, AddRecipientInfoReqVo addRecipientInfoReqVo) {
        boolean privateAccount = BaseConstant.BUSINESS_TYPE_CONSUMER.equals(addRecipientInfoReqVo.getAccountTypeCode());
        //  判断是否对公， 对公邮箱信息必填
        if (addRecipientInfoReqVo.getAccountTypeCode().equals("BUSINESS_TO_BUSINESS")
                && !addRecipientInfoReqVo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_XYT)
                && !addRecipientInfoReqVo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_OTHER)) {
            if (addRecipientInfoReqVo.getInbox().isEmpty()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收件邮箱不可为空");
            }
            if (addRecipientInfoReqVo.getEmailPassword().isEmpty()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "邮箱密码不可为空");
            }
        }
        if (!privateAccount && CollectionUtils.isEmpty(addRecipientInfoReqVo.getRecipientReceivedNotificationList())){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "至少要配置一个到账提醒规则");
        }
        //开户行所属银行不可为空
        if (addRecipientInfoReqVo.getAccountTypeCode().equals("BUSINESS_TO_BUSINESS") && StringUtils.isEmpty(addRecipientInfoReqVo.getOpeningBankCode())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "所属银行不可为空");
        }
        // 去除收款账号， 收款账户行号空格
        addRecipientInfoReqVo.setBankCardNum(addRecipientInfoReqVo.getBankCardNum().replaceAll("\\s", ""));
        if (StringUtils.hasLength(addRecipientInfoReqVo.getOpeningBankNum())) {
            addRecipientInfoReqVo.setOpeningBankNum(addRecipientInfoReqVo.getOpeningBankNum().replaceAll("\\s", ""));
        }
        if (StringUtils.hasLength(addRecipientInfoReqVo.getOpeningBank())) {
            addRecipientInfoReqVo.setOpeningBank(addRecipientInfoReqVo.getOpeningBank().replaceAll("\\s", ""));
        }
        if (StringUtils.hasLength(addRecipientInfoReqVo.getInbox())) {
            addRecipientInfoReqVo.setInbox(addRecipientInfoReqVo.getInbox().replaceAll("\\s", ""));
        }
        if (StringUtils.hasLength(addRecipientInfoReqVo.getEmailPassword())) {
            addRecipientInfoReqVo.setEmailPassword(addRecipientInfoReqVo.getEmailPassword().replaceAll("\\s", ""));
        }

        // 判断当前收款账户是存在
        LambdaQueryWrapper<RecipientInfo> recipientInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getCorporateId, corporateId)
                .eq(RecipientInfo::getBankCardNum, addRecipientInfoReqVo.getBankCardNum())
                .eq(RecipientInfo::getAccountTypeCode, addRecipientInfoReqVo.getAccountTypeCode());
        RecipientInfo recipientInfo1 = recipientInfoMapper.selectOne(recipientInfoLambdaQueryWrapper);
        if (recipientInfo1 != null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "无法保存，收款账号已存在");
        } else {
            // 收款账户为空时，新增收款账户
            recipientInfo1 = new RecipientInfo();
            recipientInfo1.setReceiptName(addRecipientInfoReqVo.getReceiptName());
            recipientInfo1.setAccountTypeCode(addRecipientInfoReqVo.getAccountTypeCode());
            if (!CollectionUtils.isEmpty(addRecipientInfoReqVo.getHeadList())) {
                String headId = "";
                for (String head : addRecipientInfoReqVo.getHeadList()) {
                    headId = headId + head + ",";
                }
                headId = headId.substring(0, headId.length() - 1);
                recipientInfo1.setHeadId(headId);
            }
            recipientInfo1.setBankCardNum(addRecipientInfoReqVo.getBankCardNum());
            recipientInfo1.setOpeningBankNum(addRecipientInfoReqVo.getOpeningBankNum());
            recipientInfo1.setOpeningBank(addRecipientInfoReqVo.getOpeningBank());
            recipientInfo1.setOpeningBankCode(addRecipientInfoReqVo.getOpeningBankCode());
            recipientInfo1.setInbox(addRecipientInfoReqVo.getInbox());
            recipientInfo1.setEmailPassword(addRecipientInfoReqVo.getEmailPassword());
            recipientInfo1.setCorporateId(corporateId);
            recipientInfo1.setCreateBy(createBy);
            recipientInfo1.setUpdateBy(createBy);
            recipientInfo1.setComToken(MD5encipherUtil.md5Encode(addRecipientInfoReqVo.getReceiptName()));
            if (!this.save(recipientInfo1)) {
                throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
            }
            // 对私账户不保存到账提醒配置，即使前端传入也忽略。
            if (!privateAccount) {
                recipientReceivedNotificationService.saveOrUpdate(recipientInfo1.getId(), addRecipientInfoReqVo.getRecipientReceivedNotificationList(),createBy);
            }
        }
        //为对公业务时，添加一个邮件监听任务
//        if (addRecipientInfoReqVo.getAccountTypeCode().equals("BUSINESS_TO_BUSINESS")&&!addRecipientInfoReqVo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_XYT)) {
//            QueryWrapper getRecipientInfoWrapper = new QueryWrapper();
//            getRecipientInfoWrapper.eq("inbox", recipientInfo1.getInbox());
//            getRecipientInfoWrapper.eq("deleted", BaseConstant.ENABLE);
//            getRecipientInfoWrapper.notIn("id", recipientId.toString());
//            List<RecipientInfo> recipientList = recipientInfoMapper.selectList(getRecipientInfoWrapper);
//            if (CollectionUtils.isEmpty(recipientList)) {
//                AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
//                addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.GetPayMailJob");
//                addSysJobReqVo.setJobGroup("Base");
//                addSysJobReqVo.setJobId(recipientId.toString());
//                addSysJobReqVo.setCronExpression("");
//                addSysJobReqVo.setJobName("GetPayMailJob");
//                addSysJobReqVo.setStartTime(new Date(System.currentTimeMillis() + 60000));
//                addSysJobReqVo.setMinute(1);
//                addSysJobReqVo.setIsImmediate(1);
//                addSysJobReqVo.setStatus(1);
//                Map<String, String> dataMap = new HashMap<>();
//                dataMap.put("mailAcct", recipientInfo1.getInbox());
//                dataMap.put("mailPassWord", recipientInfo1.getEmailPassword());
//                dataMap.put("protocol", "imap");
//                dataMap.put("auth", "true");
//                if (!recipientInfo1.getInbox().endsWith("@163.com")) {
//                    dataMap.put("host", "imap.exmail.qq.com");
//                } else {
//                    dataMap.put("host", "imap.163.com");
//                }
//                addSysJobReqVo.setData(JsonUtils.toJson(dataMap));
//                Result result = jobFeignService.insertJob(addSysJobReqVo);
//                log.info("添加邮件监听任务结果：{}", JsonUtils.toJson(result));
//                if (result.getCode().equals(ResponseExceptionEnum.SUCCESS)) {
//                    log.debug("添加打款邮件监听定时任务成功");
//                }
//            }
//        }
        return true;
    }


    @Override
    @Transactional
    public Boolean update(Long id, AddRecipientInfoReqVo addRecipientInfo, String updateBy) {
        // 判断记录是否存在
        RecipientInfo record = recipientInfoMapper.selectById(id);
        if (record == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "收款账户信息不存在");
        }
        LambdaUpdateWrapper<RecipientInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(RecipientInfo::getId, id);
        if (StringUtils.hasLength(addRecipientInfo.getBankCardNum())) {
            updateWrapper.set(RecipientInfo::getBankCardNum, addRecipientInfo.getBankCardNum());
        }
        if (!CollectionUtils.isEmpty(addRecipientInfo.getHeadList())) {
            String headId = "";
            for (String head : addRecipientInfo.getHeadList()) {
                headId = headId + head + ",";
            }
            headId = headId.substring(0, headId.length() - 1);
            updateWrapper.set(RecipientInfo::getHeadId, headId);
        }
        if (StringUtils.hasLength(addRecipientInfo.getAccountTypeCode())) {
            updateWrapper.set(RecipientInfo::getAccountTypeCode, addRecipientInfo.getAccountTypeCode());
        }
        if (StringUtils.hasLength(addRecipientInfo.getReceiptName())) {
            updateWrapper.set(RecipientInfo::getReceiptName, addRecipientInfo.getReceiptName());
        }
        if (StringUtils.hasLength(addRecipientInfo.getOpeningBank())) {
            updateWrapper.set(RecipientInfo::getOpeningBank, addRecipientInfo.getOpeningBank().replaceAll("\\s", ""));
        }
        if (StringUtils.hasLength(addRecipientInfo.getOpeningBankNum())) {
            updateWrapper.set(RecipientInfo::getOpeningBankNum, addRecipientInfo.getOpeningBankNum().replaceAll("\\s", ""));
        }
        if (addRecipientInfo.getAccountTypeCode().equals("BUSINESS_TO_BUSINESS") && StringUtils.isEmpty(addRecipientInfo.getOpeningBankCode())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "所属银行不可为空");
        } else {
            updateWrapper.set(RecipientInfo::getOpeningBankCode, addRecipientInfo.getOpeningBankCode());
        }

        updateWrapper.set(RecipientInfo::getUpdateBy, updateBy);
        if (addRecipientInfo.getAccountTypeCode().equals("BUSINESS_TO_BUSINESS")&&!addRecipientInfo.getOpeningBankCode().equals(BaseConstant.OPENING_BANK_CODE_XYT)) {
            if (addRecipientInfo.getInbox().isEmpty()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收件邮箱不可为空");
            } else {
                updateWrapper.set(RecipientInfo::getInbox, addRecipientInfo.getInbox().replaceAll("\\s", ""));
            }
            if (addRecipientInfo.getEmailPassword().isEmpty()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "邮箱密码不可为空");
            } else {
                updateWrapper.set(RecipientInfo::getEmailPassword, addRecipientInfo.getEmailPassword().replaceAll("\\s", ""));
            }
        } else {
            if (!StringUtils.isEmpty(addRecipientInfo.getEmailPassword())) {
                updateWrapper.set(RecipientInfo::getEmailPassword, addRecipientInfo.getEmailPassword().replaceAll("\\s", ""));
            }
        }
        // 获取关联的到账自定义消息设置
        List<RecipientReceivedNotification> recipientReceivedNotificationList = recipientReceivedNotificationService.list(new LambdaQueryWrapper<>(RecipientReceivedNotification.class).eq(RecipientReceivedNotification::getRecipientInfoId, id).eq(RecipientReceivedNotification::getDeleted, 1));
        List<Long> recipientReceivedNotificationIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(recipientReceivedNotificationList)){
            recipientReceivedNotificationIds = recipientReceivedNotificationList.stream().map(RecipientReceivedNotification::getId).collect(Collectors.toList());
        }
        boolean privateAccount = BaseConstant.BUSINESS_TYPE_CONSUMER.equals(addRecipientInfo.getAccountTypeCode());
        if (privateAccount) {
            // 编辑为对私账户时清理历史到账提醒，避免旧关联继续生效。
            if (!CollectionUtils.isEmpty(recipientReceivedNotificationIds)) {
                recipientReceivedNotificationService.delete(recipientReceivedNotificationIds, updateBy);
            }
        } else if (CollectionUtils.isEmpty(recipientReceivedNotificationIds) && !CollectionUtils.isEmpty(addRecipientInfo.getRecipientReceivedNotificationList())){
            recipientReceivedNotificationService.saveOrUpdate(id, addRecipientInfo.getRecipientReceivedNotificationList(), updateBy);
        } else if (!CollectionUtils.isEmpty(recipientReceivedNotificationIds) && !CollectionUtils.isEmpty(addRecipientInfo.getRecipientReceivedNotificationList())) {
            // 按请求中保留的非空ID删除历史提醒，ID为空的记录作为新增处理。
            List<Long> addRecipientInfoIds = addRecipientInfo.getRecipientReceivedNotificationList().stream().map(AddRecipientReceivedNotificationReqVo::getId).filter(Objects::nonNull).collect(Collectors.toList());
            List<Long> deleteIds = recipientReceivedNotificationIds.stream().filter(recipientReceivedNotificationId -> !addRecipientInfoIds.contains(recipientReceivedNotificationId)).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(deleteIds)) {
                recipientReceivedNotificationService.delete(deleteIds, updateBy);
            }
            recipientReceivedNotificationService.saveOrUpdate(id, addRecipientInfo.getRecipientReceivedNotificationList(), updateBy);
        }

        return recipientInfoMapper.update(updateWrapper) > 0;
    }


    @Override
    public Page<QueryRecipientInfoRespVo> findPage(Long corporateId,String accountTypeCode,String receiptName, String bankCardNum, Integer pageIndex, Integer pageSize) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<RecipientInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .eq("t.corporate_id", corporateId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(accountTypeCode)){
            queryWrapper.eq("t.account_type_code", accountTypeCode);
        }
        if (StringUtils.hasLength(receiptName)){
            queryWrapper.like("t.receipt_name", receiptName);
        }
        if (StringUtils.hasLength(bankCardNum)){
            queryWrapper.like("t.bank_card_num", bankCardNum);
        }
        Page<QueryRecipientInfoRespVo> page =  (Page<QueryRecipientInfoRespVo>) recipientInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
        if (CollectionUtils.isEmpty(page.getRecords())){
            return page;
        }
        List<String> headIds = new ArrayList();
        for (QueryRecipientInfoRespVo queryRecipientInfoRespVo : page.getRecords()){
            if(org.apache.commons.lang3.StringUtils.isNotEmpty(queryRecipientInfoRespVo.getHeadId())){
                headIds.addAll(Arrays.asList(queryRecipientInfoRespVo.getHeadId().split(",")));
            }
        }
        headIds = headIds.stream().distinct().collect(Collectors.toList());
        Map<String,String> headMap = sysUserMapper.selectBatchIds(headIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        page.getRecords().forEach(queryRecipientInfoRespVo -> {
            if(org.apache.commons.lang3.StringUtils.isNotEmpty(queryRecipientInfoRespVo.getHeadId())){
                List<Map<String,String> > headList = new ArrayList<>();
                for (String headId : queryRecipientInfoRespVo.getHeadId().split(",")){
                    Map<String,String> head = new HashMap<>();
                    head.put("headId",headId);
                    head.put("headName",headMap.get(headId));
                    headList.add(head);
                }
                queryRecipientInfoRespVo.setHeadList(headList);
            }
        });
        return page;
    }

    @Override
    public List<QueryRecipientInfoSelectRespVo> findSelect(Long corporateId, String custId, String accountTypeCode) {
        QueryWrapper<RecipientInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .eq("t.corporate_id", corporateId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(accountTypeCode)) {
            queryWrapper.eq("t.account_type_code", accountTypeCode);
        }
        return recipientInfoMapper.findSelectList(queryWrapper);
    }

    @Override
    public Boolean sendTextMessage(Long corporateId, RecipientInfoSendFeiShuReqVo recipientInfoSendFeiShuReqVo) {
        List<RecipientInfo> byCorporateIdAndBankCardNum = recipientInfoMapper.findByCorporateIdAndBankCardNum(corporateId, recipientInfoSendFeiShuReqVo.getBankCardNum());
        if (byCorporateIdAndBankCardNum.isEmpty()) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "未找到该银行卡号对应的收款人信息");
        }
        // 获取用户第三方id

        List<String> headIds = Arrays.asList(byCorporateIdAndBankCardNum.get(0).getHeadId().split(","));
        List<SysUser> sysUsers = sysUserMapper.selectBatchIds(headIds);
        if (CollectionUtils.isEmpty(sysUsers)) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "未找到该收款人对应的负责人信息");
        }
        Boolean flag = true;
        for (SysUser sysUser : sysUsers){
            flag = feishuImService.sendMessage(corporateId, sysUser.getOpenUserId(), recipientInfoSendFeiShuReqVo.getTitle(), recipientInfoSendFeiShuReqVo.getMessage(), false);
        }
        return flag;
    }

    @Override
    public TokenResult getRecipComTokens(Long cpId, String accountType, ComTokenVo comTokenVo) {
        TokenResult tokenResult = new TokenResult();
        ComTokenResult comTokenResult = new ComTokenResult();
        ComToken comToken = new ComToken();

        // token空值校验
        if (StringUtils.isEmpty(comTokenVo.getToken())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "token参数不能为空值!");
        }
        LambdaQueryWrapper<RecipientInfo> queryWrapper = new LambdaQueryWrapper<>();
        // 退款申请查询所有类型
        if (!StringUtils.isEmpty(accountType)) {
            if ("tksq".equals(accountType)) {
                queryWrapper.in(RecipientInfo::getCorporateId, cpId);
                queryWrapper.eq(RecipientInfo::getDeleted, 1);
            }
            if ("kpsq".equals(accountType)) {
                queryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
                queryWrapper.in(RecipientInfo::getCorporateId, cpId);
                queryWrapper.eq(RecipientInfo::getDeleted, 1);
            }
        }

        List<RecipientInfo> recipientInfoList = recipientInfoMapper.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(recipientInfoList)) {
            // 收款账号空值排除
            List<RecipientInfo> recipList = recipientInfoList.stream().filter(item -> !StringUtils.isEmpty(item.getReceiptName())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(recipList)) {
                comToken.setHasMore(true);
                //comTokenResult.setHasMore(true);
                List<Comoption> options = new ArrayList<>();
                List<NResource> i18nResources = new ArrayList<>();

                // 对收款账户名称进行分组
                Map<String, List<RecipientInfo>> map = recipList.stream().collect(Collectors.groupingBy(RecipientInfo::getReceiptName));
                Set<String> recipNameSet = map.keySet();

                Map<String, String> mapStr = new HashMap<>();
                for (String element : recipNameSet) {
                    List<RecipientInfo> recipientInfos = map.get(element);
                    Comoption comoption = new Comoption();
                    comoption.setId(recipientInfos.get(0).getComToken());
                    //comoption.setValue(element);
                    comoption.setValue(recipientInfos.get(0).getComToken());
                    comoption.setIsDefault(true);
                    options.add(comoption);
                    mapStr.put(recipientInfos.get(0).getComToken(), element);
                }

                NResource nResource = new NResource();
                nResource.setLocale("zh_cn");
                nResource.setIsDefault(true);
                nResource.setTexts(mapStr);
                i18nResources.add(nResource);

                NResource enResource = new NResource();
                enResource.setLocale("en_us");
                enResource.setIsDefault(false);
                enResource.setTexts(mapStr);
                i18nResources.add(enResource);

                comToken.setOptions(options);
                comToken.setI18nResources(i18nResources);
                //comTokenResult.setOptions(options);
                //comTokenResult.setI18nResources(i18nResources);
            }
        }

        comTokenResult.setResult(comToken);
        tokenResult.setData(comTokenResult);
        tokenResult.setCode(0);
        tokenResult.setMsg("success!");
        return tokenResult;
    }

    @Override
    public List<RecipientInfo> getRefundApplicationComs(Long cpId) {
        QueryWrapper<RecipientInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 1);
        queryWrapper.eq("corporate_id", cpId);
        return recipientInfoMapper.selectList(queryWrapper);
    }

    @Override
    public boolean FixData() {
        // 获取所有收款账户信息
        List<RecipientInfo> recipientInfoList = recipientInfoMapper.selectList(new LambdaQueryWrapper<>(RecipientInfo.class).eq(RecipientInfo::getDeleted, 1));
        // 获取所有收款账户消息类型
        List<RecipientContentType> recipientContentTypes = recipientContentTypeMapper.selectList(new LambdaQueryWrapper<>(RecipientContentType.class).eq(RecipientContentType::getDeleted, 1).orderByAsc(RecipientContentType::getId));
        String contentTypeIds = recipientContentTypes.stream().map(item -> item.getId().toString()).collect(Collectors.joining(","));
        List<RecipientReceivedNotification> recipientReceivedNotifications = new ArrayList<>();
        recipientInfoList.forEach(recipientInfo -> {
            RecipientReceivedNotification recipientReceivedNotification = new RecipientReceivedNotification();
            recipientReceivedNotification.setRecipientInfoId(recipientInfo.getId());
            recipientReceivedNotification.setMessageRecipientContentType(contentTypeIds);
            recipientReceivedNotification.setMessageRecipient(recipientInfo.getHeadId());
            recipientReceivedNotifications.add(recipientReceivedNotification);
        });
        if (CollectionUtils.isEmpty(recipientReceivedNotifications)){
            return true;
        }
        return recipientReceivedNotificationService.saveBatch(recipientReceivedNotifications);
    }

}

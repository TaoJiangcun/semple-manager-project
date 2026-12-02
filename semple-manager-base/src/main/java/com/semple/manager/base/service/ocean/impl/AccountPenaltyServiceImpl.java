package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportImportAccountPenaltyFailRecordVo;
import com.semple.manager.base.bean.vo.ImportAccountPenaltyRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.enums.ApprovalStatusLocalEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AccountPenaltyService;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAccountPenaltyReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.UpdateAccountPenaltyApprovalStatusReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAccountPenaltyRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import io.jsonwebtoken.lang.Collections;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年07月30日 14:28
 * @description
 */
@Slf4j
@Service
public class AccountPenaltyServiceImpl extends ServiceImpl<AccountPenaltyMapper, AccountPenalty> implements AccountPenaltyService {
    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private FeiShuImFeignService feiShuImFeignService;
    @Autowired
    private ReserveAcctCalculateService reserveAcctCalculateService;
    @Autowired
    private BaseConfig baseConfig;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private CorporateConfigService corporateConfigService;
    @Autowired
    private MessageGroupInfoService messageGroupInfoService;

    @Autowired
    private RedissonClientTemplate redissonClientTemplate;

    @Autowired
    private CustomerBillMapper customerBillMapper;

    @Override
    public Boolean addAccountPenalty(Long corporateId, String userId, AddAccountPenaltyReqVo reqVo) {
        // 获取客户信息
        CustomerInfo customerInfo = customerInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerInfo.class).eq(CustomerInfo::getId, reqVo.getCustId()).eq(CustomerInfo::getDeleted, 1));
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "客户信息不存在");
        }
        // 获取广告账户信息
        AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(reqVo.getAdvertiserId(), corporateId);
        if (advertiserAcctInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到广告账户信息");
        }
        // 获取资金账户信息
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(new LambdaQueryWrapper<>(CustomerReserveAcct.class).eq(CustomerReserveAcct::getId, reqVo.getCustReserveAcctId()).eq(CustomerReserveAcct::getDeleted, 1));
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到资金账户信息");
        }
        AccountPenalty accountPenalty = new AccountPenalty();
        accountPenalty.setCustId(reqVo.getCustId());
        accountPenalty.setCustReserveAcctId(customerReserveAcct.getId());
        accountPenalty.setAdvertiserId(reqVo.getAdvertiserId());
        accountPenalty.setAdvertiserName(advertiserAcctInfo.getAdvertiserName());
        accountPenalty.setConsumptionAmount(reqVo.getConsumptionAmount());
        accountPenalty.setPenaltyMulti(reqVo.getPenaltyMulti());
        accountPenalty.setRebatePolicy(reqVo.getRebatePolicy());
        BigDecimal fine = reqVo.getConsumptionAmount().subtract(reqVo.getConsumptionAmount().divide(reqVo.getRebatePolicy(), 4, RoundingMode.HALF_EVEN)).multiply(reqVo.getPenaltyMulti()).setScale(2, RoundingMode.HALF_EVEN);
        GetReserveAmoutRespVo actualEffectiveAmount = reserveAcctCalculateService.getActualEffectiveAmount(customerReserveAcct.getId());
        if (actualEffectiveAmount.getAvailableAmout().compareTo(fine) < 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "需扣罚金额:" + fine + ",资金账户余额不足");
        }
        accountPenalty.setFine(fine);
        if (!StringUtils.isEmpty(reqVo.getVoucher())) {
            accountPenalty.setVoucher(new JSONArray(reqVo.getVoucher()).toString());
        }
        accountPenalty.setRemark(reqVo.getRemark());
        accountPenalty.setApprovalStatus(ApprovalStatusLocalEnum.PENDING.getCode());
        accountPenalty.setCreateBy(userId);
        accountPenalty.setUpdateBy(userId);
        this.save(accountPenalty);
        reserveAcctCalculateService.toFrozen(customerReserveAcct.getId(), fine, accountPenalty.getId().toString(), ReserveTranType.FREEZE.getCode(), true);


        //保存账单信息
        CustomerBill customerBill = new CustomerBill();
        customerBill.setCustId(customerReserveAcct.getCustId());
        customerBill.setTranAmount(fine);
        customerBill.setTruthAmount(fine.negate());
        customerBill.setTranId(accountPenalty.getId().toString());
        customerBill.setReserveFundId(customerReserveAcct.getId());
        customerBill.setTranContent(BillType.ACCOUNT_PENALTY_FREEZE.getDesc());
        customerBill.setTranCode(BillType.ACCOUNT_PENALTY_FREEZE.getCode());
        customerBill.setTranTime(new Date());
        customerBillMapper.insert(customerBill);
        // 发送审批提醒
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        // 获取申请人
        LambdaQueryWrapper<SysUser> sysUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
        sysUserLambdaQueryWrapper.eq(SysUser::getDeleted, 1)
                .eq(SysUser::getId, userId);
        SysUser sysUser = sysUserMapper.selectOne(sysUserLambdaQueryWrapper);
        // 获取消息群信息
        MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "账户扣罚审批提醒");
        CorporateConfigRespVo domain = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "DOMAIN");
        if (StringUtils.hasLength(tenantAccessToken) && messageGroupInfoRespVo != null && domain != null) {
            StringBuilder content = new StringBuilder();
            content.append("所属客户: ").append(customerInfo.getCustName()).append("\n");
            content.append("账户ID: ").append(accountPenalty.getAdvertiserId()).append("\n");
            content.append("账户名称: ").append(accountPenalty.getAdvertiserName()).append("\n");
            content.append("消耗金额: ").append(accountPenalty.getConsumptionAmount()).append("\n");
            content.append("扣罚倍数: ").append(accountPenalty.getPenaltyMulti()).append("\n");
            content.append("返点政策: ").append(accountPenalty.getRebatePolicy()).append("\n");
            content.append("实际罚金: ").append(accountPenalty.getFine()).append("\n");
            content.append("申请人: ").append(sysUser.getUserName()).append("\n");
            content.append("请及时去审批: ").append("\n");
            String buttonUrl = domain.getConfig()+"/#/layout/fine?custId="+accountPenalty.getCustId()+"&approvalStatusCode=1&advertiserName="+accountPenalty.getAdvertiserId();
            feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), "你有一条账户扣罚记录待审批", content.toString(), "去审批", buttonUrl, true);
        }
        return  true;
    }

    @Override
    public Boolean updateApprovalStatus(Long corporateId, UpdateAccountPenaltyApprovalStatusReqVo reqVo) {
        String lockKey = String.format(RedisKeyConstant.ACCOUNT_PENALTY_UPDATE_STATUS_LOCK_KEY, reqVo.getId());
        boolean locked = false;
        try {
            locked = redissonClientTemplate.tryLock(lockKey, java.util.concurrent.TimeUnit.SECONDS, 0, 10);
            if (!locked) {
                log.warn("操作频繁，请稍后再试，id:{}", reqVo.getId());
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作频繁，请稍后再试");
            }
            AccountPenalty accountPenalty = this.getById(reqVo.getId());
            if (accountPenalty == null) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "账户扣罚记录未找到");
            }
            if (ApprovalStatusLocalEnum.APPROVED.getCode().equals(accountPenalty.getApprovalStatus()) || ApprovalStatusLocalEnum.REJECTED.getCode().equals(accountPenalty.getApprovalStatus())) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户扣罚记录已审批通过或拒绝，不可修改");
            }

            StringBuilder content = new StringBuilder();
            if (reqVo.getApprovalStatus().equals(ApprovalStatusLocalEnum.REJECTED.getCode())) {
                content.append("审批结果: ").append(ApprovalStatusLocalEnum.REJECTED.getValue()).append("\n");
                // 解除冻结金额
                reserveAcctCalculateService.toThaw(accountPenalty.getCustReserveAcctId(), accountPenalty.getFine(), accountPenalty.getId().toString(), ReserveTranType.THAW.getCode());

                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(accountPenalty.getCustId());
                customerBill.setTranAmount(accountPenalty.getFine());
                customerBill.setTruthAmount(accountPenalty.getFine());
                customerBill.setTranId(accountPenalty.getId().toString());
                customerBill.setReserveFundId(accountPenalty.getCustReserveAcctId());
                customerBill.setTranContent(BillType.ACCOUNT_PENALTY_THAW.getDesc());
                customerBill.setTranCode(BillType.ACCOUNT_PENALTY_THAW.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
            } else if (reqVo.getApprovalStatus().equals(ApprovalStatusLocalEnum.APPROVED.getCode())) {
                content.append("审批结果: ").append(ApprovalStatusLocalEnum.APPROVED.getValue()).append("\n");
                // 扣除金额
                reserveAcctCalculateService.reduceTotalAmount(accountPenalty.getCustReserveAcctId(), accountPenalty.getFine(), accountPenalty.getId().toString(), ReserveTranType.DEDUCT.getCode(), true);
                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(accountPenalty.getCustId());
                customerBill.setTranAmount(accountPenalty.getFine());
                customerBill.setTruthAmount(accountPenalty.getFine().negate());
                customerBill.setTranId(accountPenalty.getId().toString());
                customerBill.setReserveFundId(accountPenalty.getCustReserveAcctId());
                customerBill.setTranContent(BillType.ACCOUNT_PENALTY_DEDUCT.getDesc());
                customerBill.setTranCode(BillType.ACCOUNT_PENALTY_DEDUCT.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
            }
            content.append("账户ID: ").append(accountPenalty.getAdvertiserId()).append("\n");
            content.append("账户名称: ").append(accountPenalty.getAdvertiserName()).append("\n");
            content.append("消耗金额: ").append(accountPenalty.getConsumptionAmount()).append("\n");
            content.append("扣罚倍数: ").append(accountPenalty.getPenaltyMulti()).append("\n");
            content.append("返点政策: ").append(accountPenalty.getRebatePolicy()).append("\n");
            content.append("实际罚金: ").append(accountPenalty.getFine()).append("\n");
            // 获取申请人
            LambdaQueryWrapper<SysUser> sysUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
            sysUserLambdaQueryWrapper.eq(SysUser::getDeleted, 1)
                    .eq(SysUser::getId, accountPenalty.getCreateBy());
            SysUser sysUser = sysUserMapper.selectOne(sysUserLambdaQueryWrapper);
            content.append("申请人: ").append(sysUser.getUserName()).append("\n");
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "账户扣罚审批提醒");
            if (StringUtils.hasLength(tenantAccessToken) && messageGroupInfoRespVo != null) {
                feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "账户扣罚审批结果通知", content.toString(), false);
            }
            accountPenalty.setApprovalStatus(reqVo.getApprovalStatus());
            accountPenalty.setUpdateBy(reqVo.getUpdateUser());
            return this.updateById(accountPenalty);
        }finally {
            if(locked){
                redissonClientTemplate.unlock(lockKey);
            }
        }
    }

    @Override
    public Page<QueryAccountPenaltyRespVo> findPage(Long corporateId, Integer approvalStatus, String custId, String advertiserName, String id,Integer pageIndex, Integer pageSize) {
        Page<QueryAccountPenaltyRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatus, custId, advertiserName,id);
        if (!CollectionUtil.isEmpty(page.getRecords())) {
            page.getRecords().forEach(x -> {
                if (StringUtils.isEmpty(x.getVoucherStr())) {
                    return;
                }
                JSONArray voucherJA = new JSONArray(x.getVoucherStr());
                List<String> voucher = new ArrayList<>();
                for (int i = 0; i < voucherJA.length(); i++) {
                    voucher.add(voucherJA.getString(i));
                }
                x.setVoucher(voucher);
            });
        }
        return page;
    }

    @Override
    public void importAccountPenalty(String createUser, Long corporateId, String fileName) {
        List<ExportImportAccountPenaltyFailRecordVo> exportImportAccountPenaltyFailRecordVos = new ArrayList<>();
        try {
            // 判断文件是否存在
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileName;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportAccountPenaltyRecordVo> importAccountPenaltyRecordVos = ExcelUtils.readExcel(inputStream, ImportAccountPenaltyRecordVo.class, 1);
            if (CollectionUtils.isEmpty(importAccountPenaltyRecordVos)) {
                return;
            }
            if (importAccountPenaltyRecordVos.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }
            List<AccountPenalty> accountPenalties = new ArrayList<>();
            for (ImportAccountPenaltyRecordVo importAccountPenaltyRecordVo : importAccountPenaltyRecordVos) {
                // 需判断客户ID系统是否存在，不存在导入失败，失败原因：系统未查询到该客户
                if (StringUtils.isEmpty(importAccountPenaltyRecordVo.getCustId())){
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "所属客户ID不能为空"));
                }
                if (!importAccountPenaltyRecordVo.getCustId().matches("^\\d+$")){
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "所属客户ID格式错误"));
                }
                CustomerInfo customerInfo = customerInfoMapper.selectById(importAccountPenaltyRecordVo.getCustId());
                if (customerInfo == null) {
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "系统未查询到该客户"));
                    continue;
                }
                if(StringUtils.isEmpty(importAccountPenaltyRecordVo.getAdvertiserId())){
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "账户ID不能为空"));
                }
                if (!importAccountPenaltyRecordVo.getAdvertiserId().matches("^\\d+$")){
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "账户ID格式错误"));
                }
                //账户ID是否属于当前客户，不属于导入失败，失败原因：账户ID不输入当前客户
                AdvertiserAcctInfo advertiserAcctInfo = advertiserAcctInfoMapper.queryByAdvertiserIdAndCorporateId(Long.valueOf(importAccountPenaltyRecordVo.getAdvertiserId()),corporateId);
                if (advertiserAcctInfo == null) {
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "系统未查询到该账户ID"));
                    continue;
                }
                if (!advertiserAcctInfo.getCustId().equals(customerInfo.getId())) {
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "账户ID不输入当前客户"));
                    continue;
                }
                if (StringUtils.isEmpty(importAccountPenaltyRecordVo.getCustReserveAcctId())){
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "资金账户ID不能为空"));
                }
                if (!importAccountPenaltyRecordVo.getCustReserveAcctId().matches("^\\d+$")){
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "资金账户ID格式错误"));
                }
                //资金账户ID是否输入当前客户，不属于导入失败，失败原因：资金账户不属于当前客户
                CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(importAccountPenaltyRecordVo.getCustReserveAcctId());
                if (customerReserveAcct == null) {
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "资金账户ID未找到"));
                    continue;
                }
                if (!customerReserveAcct.getCustId().equals(customerInfo.getId())) {
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "资金账户不属于当前客户"));
                    continue;
                }
                // 没问题的数据，需判断资金账户余额是否足以抵扣当前罚金，如果资金账户余额足够抵扣，则导入成功，如果不够，则导入失败，失败原因：资金账户余额不足以抵扣罚金
                BigDecimal fine = importAccountPenaltyRecordVo.getConsumptionAmount().subtract(importAccountPenaltyRecordVo.getConsumptionAmount().divide(importAccountPenaltyRecordVo.getRebatePolicy(),2, BigDecimal.ROUND_HALF_EVEN)).multiply(importAccountPenaltyRecordVo.getPenaltyMulti()).setScale(2, BigDecimal.ROUND_HALF_EVEN);
                GetReserveAmoutRespVo actualEffectiveAmount = reserveAcctCalculateService.getActualEffectiveAmount(customerReserveAcct.getId());
                if (actualEffectiveAmount.getAvailableAmout().compareTo(fine) < 0) {
                    exportImportAccountPenaltyFailRecordVos.add(this.setImportFailRecord(importAccountPenaltyRecordVo, "资金账户余额不足以抵扣罚金"));
                    continue;
                }
                AccountPenalty accountPenalty = new AccountPenalty();
                accountPenalty.setCustId(customerInfo.getId());
                accountPenalty.setAdvertiserId(advertiserAcctInfo.getAdvertiserId());
                accountPenalty.setAdvertiserName(advertiserAcctInfo.getAdvertiserName());
                accountPenalty.setCustReserveAcctId(customerReserveAcct.getId());
                accountPenalty.setConsumptionAmount(importAccountPenaltyRecordVo.getConsumptionAmount());
                accountPenalty.setPenaltyMulti(importAccountPenaltyRecordVo.getPenaltyMulti());
                accountPenalty.setRebatePolicy(importAccountPenaltyRecordVo.getRebatePolicy());
                accountPenalty.setFine(fine);
                accountPenalty.setRemark(importAccountPenaltyRecordVo.getRemark());
                accountPenalty.setApprovalStatus(ApprovalStatusLocalEnum.PENDING.getCode());
                accountPenalties.add(accountPenalty);
            }
            if (!CollectionUtils.isEmpty(accountPenalties)) {
                accountPenalties.forEach(accountPenaltie -> {
                    this.save(accountPenaltie);
                    reserveAcctCalculateService.toFrozen(accountPenaltie.getCustReserveAcctId(), accountPenaltie.getFine(), accountPenaltie.getId().toString(), ReserveTranType.FREEZE.getCode(), true);
                });
            }
            String saveFileName = fileName.substring(0, fileName.lastIndexOf(".")) + System.currentTimeMillis() + fileName.substring(fileName.lastIndexOf("."));
            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/apImportFailRecord/";
            File saveFile = new File(savePath + saveFileName);
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportImportAccountPenaltyFailRecordVos, ExportImportAccountPenaltyFailRecordVo.class, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String endpoint = baseConfig.tosEndpoint;
            String region = baseConfig.tosRegion;
            String bucketName = baseConfig.tosBucketName;
            String objectKey = "custPayRecord".concat("/").concat(saveFileName);
            String allPath = baseConfig.customerDownloadPath + "file/downloadfile/apImportFailRecord/" + saveFileName;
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
            content.append("文件总数量: ").append(importAccountPenaltyRecordVos.size()).append("\n");
            content.append("上传成功: ").append(importAccountPenaltyRecordVos.size() - exportImportAccountPenaltyFailRecordVos.size()).append("\n");
            content.append("上传失败: ").append(exportImportAccountPenaltyFailRecordVos.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "扣罚记录导入结果通知", content.toString(), "下载失败明细", tosVideoBucketDomain.concat(objectKey), false);
            log.info("账户扣罚发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
        } catch (Exception e) {
            log.error("导入文件异常:", e);
        }
    }

    private ExportImportAccountPenaltyFailRecordVo setImportFailRecord(ImportAccountPenaltyRecordVo importAccountPenaltyRecordVo, String desc) {
        ExportImportAccountPenaltyFailRecordVo exportImportAccountPenaltyFailRecordVo = new ExportImportAccountPenaltyFailRecordVo();
        exportImportAccountPenaltyFailRecordVo.setCustId(importAccountPenaltyRecordVo.getCustId());
        exportImportAccountPenaltyFailRecordVo.setAdvertiserId(importAccountPenaltyRecordVo.getAdvertiserId());
        exportImportAccountPenaltyFailRecordVo.setConsumptionAmount(importAccountPenaltyRecordVo.getConsumptionAmount());
        exportImportAccountPenaltyFailRecordVo.setPenaltyMulti(importAccountPenaltyRecordVo.getPenaltyMulti());
        exportImportAccountPenaltyFailRecordVo.setRebatePolicy(importAccountPenaltyRecordVo.getRebatePolicy());
        exportImportAccountPenaltyFailRecordVo.setCustReserveAcctId(importAccountPenaltyRecordVo.getCustReserveAcctId());
        exportImportAccountPenaltyFailRecordVo.setRemark(importAccountPenaltyRecordVo.getRemark());
        exportImportAccountPenaltyFailRecordVo.setDesc(desc);
        return exportImportAccountPenaltyFailRecordVo;
    }
}

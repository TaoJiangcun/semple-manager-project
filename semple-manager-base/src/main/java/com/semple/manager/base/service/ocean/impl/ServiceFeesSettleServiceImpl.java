package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.ServiceFeesSettle;
import com.semple.manager.base.bean.ocean.SettleAdvInfo;
import com.semple.manager.base.bean.ocean.SettleFile;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.CustomerTagEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.ServiceFeesSettleMapper;
import com.semple.manager.base.mapper.ocean.SettleAdvInfoMapper;
import com.semple.manager.base.mapper.ocean.SettleFileMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.service.ocean.ServiceFeesSettleService;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.SettleAdvInfoRespVo;
import com.semple.manager.base.vo.resp.SettleListRespVo;
import com.semple.manager.base.vo.resp.SettlePageTitleSumRespVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.GlobalConstant;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ServiceFeesSettleServiceImpl extends ServiceImpl<ServiceFeesSettleMapper, ServiceFeesSettle> implements ServiceFeesSettleService {


    @Autowired
    private SettleAdvInfoMapper settleAdvInfoMapper;


    @Autowired
    private SettleFileMapper settleFileMapper;


    @Autowired
    private ReserveAcctCalculateService reserveAcctCalculateService;


    @Autowired
    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    @Autowired(required = false)
    private HttpServletRequest request;

    @Autowired
    private SysUserMapper sysUserMapper;


    @Autowired
    private CustomerBillMapper customerBillMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(AddServiceSettleReqVo reqVo) {
        if (StringUtils.isEmpty(reqVo.getSettleStartTime())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算开始时间不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getSettleEndTime())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算结束时间不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getCalculateType())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "计算方式不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "所属客户不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getId()) && CollectionUtils.isEmpty(reqVo.getAdvInfoList())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户ID不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getCustomerReserveId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "资金账户不能为空!");
        }
        ServiceFeesSettle serviceFeesSettle = new ServiceFeesSettle();
        serviceFeesSettle.setSettleStartTime(DateUtils.strToDateTime(reqVo.getSettleStartTime().concat(" 00:00:00"), DateUtils.DATETIME_FORMAT));
        serviceFeesSettle.setSettleEndTime(DateUtils.strToDateTime(reqVo.getSettleEndTime().concat(" 23:59:59"), DateUtils.DATETIME_FORMAT));
        serviceFeesSettle.setCustId(reqVo.getCustId());
        serviceFeesSettle.setCalculateType(reqVo.getCalculateType());
        serviceFeesSettle.setCustomerReserveId(reqVo.getCustomerReserveId());
        serviceFeesSettle.setCreateBy(request.getHeader("userId"));
        serviceFeesSettle.setAddAdvType(reqVo.getAddAdvType());
        serviceFeesSettle.setRemark(reqVo.getRemark());
        serviceFeesSettle.setCreateTime(new Date());
        List<SettleAdvInfo> advInfoList = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        //如果手动添加
        for (AddSettleAdvInfoVo advInfoVo : reqVo.getAdvInfoList()) {
            if (StringUtils.isEmpty(advInfoVo.getAdvertiserId())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id不能为空!");
            }
            if (StringUtils.isEmpty(advInfoVo.getAdvertiserName())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id不能为空!");
            }

            if (StringUtils.isEmpty(advInfoVo.getSettleStandard())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算标准不能为空!");
            }

            if (advInfoVo.getCostAmount() == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算标准不能为空!");
            }

            if (advInfoVo.getServiceFeesRate() == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算标准不能为空!");
            }
            SettleAdvInfo settleAdvInfo = new SettleAdvInfo();
            settleAdvInfo.setRecordId(advInfoVo.getId());
            settleAdvInfo.setAdvertiserId(advInfoVo.getAdvertiserId());
            settleAdvInfo.setAdvertiserName(advInfoVo.getAdvertiserName());
            settleAdvInfo.setAgentId(advInfoVo.getAgentId());
            settleAdvInfo.setAcctTypeId(advInfoVo.getAcctTypeId());
            settleAdvInfo.setCostAmount(advInfoVo.getCostAmount());
            settleAdvInfo.setServiceFeesRate(advInfoVo.getServiceFeesRate());
            BigDecimal serviceFeesAmount = BigDecimal.ZERO;
            //如果计算方式是消耗   则服务费金额计算方式为“消耗*费率”
            if (reqVo.getCalculateType().equals(BaseConstant.SETTLE_CALCULATE_TYPE_COST)) {
                serviceFeesAmount = settleAdvInfo.getCostAmount().multiply(advInfoVo.getServiceFeesRate().divide(BigDecimal.valueOf(100)));
            } else if (reqVo.getCalculateType().equals(BaseConstant.SETTLE_CALCULATE_TYPE_COST_ADD_SERVICEFEES)) {
                //如果计算方式是 消耗+服务费时 则服务费计算方式为“消耗*（1+费率）”
                serviceFeesAmount = settleAdvInfo.getCostAmount().multiply(advInfoVo.getServiceFeesRate().divide(BigDecimal.valueOf(100)).add(BigDecimal.ONE));
            } else {
                log.error("计算方式类型错误");
            }
            totalAmount = totalAmount.add(serviceFeesAmount);
            settleAdvInfo.setServiceFeesAmount(serviceFeesAmount);
            settleAdvInfo.setSettleStandard(advInfoVo.getSettleStandard());
            settleAdvInfo.setCreateBy(request.getHeader("userId"));
            advInfoList.add(settleAdvInfo);
        }

        serviceFeesSettle.setTotalAmount(totalAmount);
        List<SettleFile> fileList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(reqVo.getFileList())) {
            for (String fileUrl : reqVo.getFileList()) {
                SettleFile settleFile = new SettleFile();
                settleFile.setFileUrl(fileUrl);
                if (!StringUtils.isEmpty(reqVo.getId())) {
                    settleFile.setSettleId(reqVo.getId());
                }
                fileList.add(settleFile);
            }
        }

        try {
            //保存草稿
            if (reqVo.getAddType().equals(BaseConstant.SETTLE_ADD_TYPE_DRAFT)) {
                serviceFeesSettle.setIsDraft("1");
                baseMapper.insert(serviceFeesSettle);
                for (SettleAdvInfo settleAdvInfo : advInfoList) {
                    settleAdvInfo.setSettleId(serviceFeesSettle.getId());
                }
                for (SettleFile settleFile : fileList) {
                    settleFile.setSettleId(serviceFeesSettle.getId());
                }
                if(!CollectionUtils.isEmpty(advInfoList)) {
                    settleAdvInfoMapper.deleteBySettleId(serviceFeesSettle.getId());
                    settleAdvInfoMapper.batchInsert(advInfoList);
                }
                if (!CollectionUtils.isEmpty(fileList)) {
                    settleFileMapper.batchInsert(fileList);
                }


            } else if (reqVo.getAddType().equals(BaseConstant.SETTLE_ADD_TYPE_SUBMIT)) {
                //保存提交审批
                GetReserveAmoutRespVo getReserveAmoutRespVo = reserveAcctCalculateService.getActualEffectiveAmount(reqVo.getCustomerReserveId());
                if (getReserveAmoutRespVo.getAvailableAmout().compareTo(totalAmount) < 0) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前资金账户余额不足以抵扣服务费总额!");
                }
                serviceFeesSettle.setApprovalStatus(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
                serviceFeesSettle.setSubmitPerson(request.getHeader("userId"));
                serviceFeesSettle.setSubmitTime(new Date());
                baseMapper.insert(serviceFeesSettle);
                for (SettleAdvInfo settleAdvInfo : advInfoList) {
                    settleAdvInfo.setSettleId(serviceFeesSettle.getId());
                }
                for (SettleFile settleFile : fileList) {
                    settleFile.setSettleId(serviceFeesSettle.getId());
                }
                if(!CollectionUtils.isEmpty(advInfoList)) {
                    settleAdvInfoMapper.batchInsert(advInfoList);
                }
                if (!CollectionUtils.isEmpty(fileList)) {
                    settleFileMapper.batchInsert(fileList);
                }
                //冻结金额+记录资金冻结明细
                reserveAcctCalculateService.toFrozen(reqVo.getCustomerReserveId(), totalAmount, serviceFeesSettle.getId(), ReserveTranType.FREEZE.getCode(), true);

                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(reqVo.getCustId());
                customerBill.setTranAmount(totalAmount);
                customerBill.setTruthAmount(totalAmount.negate());
                customerBill.setTranId(serviceFeesSettle.getId());
                customerBill.setReserveFundId(reqVo.getCustomerReserveId());
                customerBill.setTranContent(BillType.SERVICE_FEE_SETTLE_FREEZE.getDesc());
                customerBill.setTranCode(BillType.SERVICE_FEE_SETTLE_FREEZE.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
                Long corporateId = Long.parseLong(request.getHeader("corporateId"));
                SettleListRespVo settleListRespVo = baseMapper.queryById(serviceFeesSettle.getId());
                //发送飞书消息
                feishuMsgTemplateUtil.serviceFeesSettleApprovalMsg(corporateId, settleListRespVo.getCustId(), settleListRespVo.getCustName(),
                        settleListRespVo.getResponsName(), settleListRespVo.getDeptName(), settleListRespVo.getSettleTime(), advInfoList.size()
                        , totalAmount, settleListRespVo.getReserveFundName(), settleListRespVo.getRemark(), request.getHeader("userId"));
            }
        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("保存结算信息失败:{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "保存结算信息失败");
        }
        return true;
    }


    @Override
    public boolean update(UpdateServiceSettleReqVo reqVo) {
        if (StringUtils.isEmpty(reqVo.getId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "id不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getSettleStartTime())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算开始时间不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getSettleEndTime())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算结束时间不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getCalculateType())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "计算方式不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getCustId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "所属客户不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getId()) && CollectionUtils.isEmpty(reqVo.getAdvInfoList())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户ID不能为空!");
        }
        if (StringUtils.isEmpty(reqVo.getCustomerReserveId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "资金账户不能为空!");
        }
        ServiceFeesSettle serviceFeesSettle = new ServiceFeesSettle();
        serviceFeesSettle.setId(reqVo.getId());
        serviceFeesSettle.setSettleStartTime(DateUtils.strToDateTime(reqVo.getSettleStartTime().concat(" 00:00:00"), DateUtils.DATETIME_FORMAT));
        serviceFeesSettle.setSettleEndTime(DateUtils.strToDateTime(reqVo.getSettleEndTime().concat(" 23:59:59"), DateUtils.DATETIME_FORMAT));
        serviceFeesSettle.setCalculateType(reqVo.getCalculateType());
        serviceFeesSettle.setCustomerReserveId(reqVo.getCustomerReserveId());
        serviceFeesSettle.setAddAdvType(reqVo.getAddAdvType());
        serviceFeesSettle.setRemark(reqVo.getRemark());
        serviceFeesSettle.setUpdateBy(request.getHeader("userId"));
        serviceFeesSettle.setUpdateTime(new Date());
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<SettleAdvInfo> insertAdvInfoList = new ArrayList<>();
        for (UpdateSettleAdvInfoVo advInfoVo : reqVo.getAdvInfoList()) {
            if (StringUtils.isEmpty(advInfoVo.getAdvertiserId())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id不能为空!");
            }
            if (StringUtils.isEmpty(advInfoVo.getAdvertiserName())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户id不能为空!");
            }

            if (StringUtils.isEmpty(advInfoVo.getSettleStandard())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算标准不能为空!");
            }

            if (advInfoVo.getCostAmount() == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算标准不能为空!");
            }

            if (advInfoVo.getServiceFeesRate() == null) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "结算标准不能为空!");
            }

            SettleAdvInfo settleAdvInfo = new SettleAdvInfo();
            settleAdvInfo.setRecordId(advInfoVo.getId());
            settleAdvInfo.setSettleId(reqVo.getId());
            settleAdvInfo.setAdvertiserId(advInfoVo.getAdvertiserId());
            settleAdvInfo.setAdvertiserName(advInfoVo.getAdvertiserName());
            settleAdvInfo.setAgentId(advInfoVo.getAgentId());
            settleAdvInfo.setAcctTypeId(advInfoVo.getAcctTypeId());
            settleAdvInfo.setCostAmount(advInfoVo.getCostAmount());
            settleAdvInfo.setServiceFeesRate(advInfoVo.getServiceFeesRate());
            BigDecimal serviceFeesAmount = BigDecimal.ZERO;
            //如果计算方式是消耗   则服务费金额计算方式为“消耗*费率”
            if (reqVo.getCalculateType().equals(BaseConstant.SETTLE_CALCULATE_TYPE_COST)) {
                serviceFeesAmount = settleAdvInfo.getCostAmount().multiply(advInfoVo.getServiceFeesRate().divide(BigDecimal.valueOf(100)));
            } else if (reqVo.getCalculateType().equals(BaseConstant.SETTLE_CALCULATE_TYPE_COST_ADD_SERVICEFEES)) {
                //如果计算方式是 消耗+服务费时 则服务费计算方式为“消耗*（1+费率）”
                serviceFeesAmount = settleAdvInfo.getCostAmount().multiply(advInfoVo.getServiceFeesRate().divide(BigDecimal.valueOf(100)).add(BigDecimal.ONE));
            } else {
                log.error("计算方式类型错误");
            }
            totalAmount = totalAmount.add(serviceFeesAmount);
            settleAdvInfo.setServiceFeesAmount(serviceFeesAmount);
            settleAdvInfo.setSettleStandard(advInfoVo.getSettleStandard());
            settleAdvInfo.setCreateBy(request.getHeader("userId"));
            settleAdvInfo.setCreateTime(new Date());
            insertAdvInfoList.add(settleAdvInfo);
        }

        serviceFeesSettle.setTotalAmount(totalAmount);
        List<SettleFile> fileList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(reqVo.getFileList())) {
            for (String fileUrl : reqVo.getFileList()) {
                SettleFile settleFile = new SettleFile();
                settleFile.setFileUrl(fileUrl);
                if (!StringUtils.isEmpty(reqVo.getId())) {
                    settleFile.setSettleId(reqVo.getId());
                }
                fileList.add(settleFile);
            }
        }

        try {
            //保存草稿
            if (reqVo.getAddType().equals(BaseConstant.SETTLE_ADD_TYPE_DRAFT)) {
                serviceFeesSettle.setIsDraft("1");
                baseMapper.updateById(serviceFeesSettle);
                if (!CollectionUtils.isEmpty(fileList)) {
                    settleFileMapper.deleteBySettleId(reqVo.getId());
                    settleFileMapper.batchInsert(fileList);
                }
                if (!CollectionUtils.isEmpty(insertAdvInfoList)) {
                    settleAdvInfoMapper.deleteBySettleId(reqVo.getId());
                    settleAdvInfoMapper.batchInsert(insertAdvInfoList);
                }


            } else if (reqVo.getAddType().equals(BaseConstant.SETTLE_ADD_TYPE_SUBMIT)) {
                //保存提交审批
                GetReserveAmoutRespVo getReserveAmoutRespVo = reserveAcctCalculateService.getActualEffectiveAmount(reqVo.getCustomerReserveId());
                if (getReserveAmoutRespVo.getAvailableAmout().compareTo(totalAmount) < 0) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前资金账户余额不足以抵扣服务费总额!");
                }
                serviceFeesSettle.setApprovalStatus(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
                serviceFeesSettle.setSubmitPerson(request.getHeader("userId"));
                serviceFeesSettle.setSubmitTime(new Date());
                baseMapper.updateById(serviceFeesSettle);

                if (!CollectionUtils.isEmpty(fileList)) {
                    settleFileMapper.deleteBySettleId(reqVo.getId());
                    settleFileMapper.batchInsert(fileList);
                }
                if (!CollectionUtils.isEmpty(insertAdvInfoList)) {
                    settleAdvInfoMapper.deleteBySettleId(reqVo.getId());
                    settleAdvInfoMapper.batchInsert(insertAdvInfoList);

                }
                //冻结金额+记录资金冻结明细
                reserveAcctCalculateService.toFrozen(reqVo.getCustomerReserveId(), totalAmount, serviceFeesSettle.getId(), ReserveTranType.FREEZE.getCode(), true);

                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(reqVo.getCustId());
                customerBill.setTranAmount(totalAmount);
                customerBill.setTruthAmount(totalAmount.negate());
                customerBill.setTranId(serviceFeesSettle.getId());
                customerBill.setReserveFundId(reqVo.getCustomerReserveId());
                customerBill.setTranContent(BillType.SERVICE_FEE_SETTLE_FREEZE.getDesc());
                customerBill.setTranCode(BillType.SERVICE_FEE_SETTLE_FREEZE.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
                Long corporateId = Long.parseLong(request.getHeader("corporateId"));
                SettleListRespVo settleListRespVo = baseMapper.queryById(serviceFeesSettle.getId());
                //发送飞书消息
                feishuMsgTemplateUtil.serviceFeesSettleApprovalMsg(corporateId, settleListRespVo.getCustId(), settleListRespVo.getCustName(),
                        settleListRespVo.getResponsName(), settleListRespVo.getDeptName(), settleListRespVo.getSettleTime(), settleListRespVo.getAdvCount()
                        , totalAmount, settleListRespVo.getReserveFundName(), settleListRespVo.getRemark(), request.getHeader("userId"));
            }
        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("保存结算信息失败:{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "保存结算信息失败");
        }
        return false;
    }

    @Override
    public Page<SettleListRespVo> queryList(QuerySettleListReqVo reqVo) {
        Page page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<SettleListRespVo> resultPage = baseMapper.queryList(page, reqVo);
        resultPage.getRecords().forEach(item -> {
            List<String> fileUrls = settleFileMapper.selectList(
                            new LambdaQueryWrapper<SettleFile>()
                                    .eq(SettleFile::getSettleId, item.getId()).eq(SettleFile::getDeleted, 1))
                    .stream()
                    .map(SettleFile::getFileUrl)
                    .collect(Collectors.toList());
            item.setFileList(fileUrls);
            if (!StringUtils.isEmpty(item.getTagStr())){
                item.setTagStr(new JSONArray(item.getTagStr()).toList().stream().map(x-> CustomerTagEnum.getByCode(Integer.parseInt(x.toString())).getValue()).collect(Collectors.joining(",")));
            }
        });
        return resultPage;
    }

    @Override
    public SettlePageTitleSumRespVo queryPageTitleCount(QuerySettleListReqVo reqVo) {
        SettlePageTitleSumRespVo countRespVo = new SettlePageTitleSumRespVo();
        countRespVo.setSettledAmount(BigDecimal.ZERO);
        countRespVo.setPendingSettlementAmount(BigDecimal.ZERO);
        String approvalStatus = reqVo.getApprovalStatus();
        if (StringUtils.isEmpty(approvalStatus) || approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
            reqVo.setApprovalStatus(ApprovalStatusEnum.APPROVED_APPROVAL.getCode());
            countRespVo.setSettledAmount(baseMapper.sumAmount(reqVo));
        }
        if (StringUtils.isEmpty(approvalStatus) || approvalStatus.equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
            reqVo.setApprovalStatus(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
            countRespVo.setPendingSettlementAmount(baseMapper.sumAmount(reqVo));
        }
        return countRespVo;
    }

    @Override
    public SettleListRespVo queryById(String id) {
        SettleListRespVo serviceFeesSettle = baseMapper.queryById(id);
        if (serviceFeesSettle == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        List<SettleAdvInfoRespVo> advInfoList = settleAdvInfoMapper.queryList(serviceFeesSettle.getId());
        serviceFeesSettle.setAdvInfoList(advInfoList);
        List<String> fileList = settleFileMapper.selectList(new LambdaQueryWrapper<SettleFile>().eq(SettleFile::getSettleId, id).eq(SettleFile::getDeleted, 1)).stream().map(SettleFile::getFileUrl).collect(Collectors.toList());
        serviceFeesSettle.setFileList(fileList);
        return serviceFeesSettle;
    }

    @Override
    public Integer deleteById(String id) {
        int result = baseMapper.deleteById(id);
        if (result > 0) {
            settleAdvInfoMapper.deleteBySettleId(id);
            settleFileMapper.deleteBySettleId(id);
        }
        return result;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitApproval(String id, Long corporateId) {
        SettleListRespVo serviceFeesSettle = baseMapper.queryById(id);
        if (serviceFeesSettle == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }

        List<SettleAdvInfo> advInfoList = settleAdvInfoMapper.selectList(new LambdaQueryWrapper<SettleAdvInfo>().eq(SettleAdvInfo::getSettleId, id).eq(SettleAdvInfo::getDeleted, 1));
        if (CollectionUtils.isEmpty(advInfoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "账户不存在，或已被删除");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SettleAdvInfo settleAdvInfo : advInfoList) {
            totalAmount = totalAmount.add(settleAdvInfo.getServiceFeesAmount());
        }
        //保存提交审批
        GetReserveAmoutRespVo getReserveAmoutRespVo = reserveAcctCalculateService.getActualEffectiveAmount(serviceFeesSettle.getReserveFundId());
        if (getReserveAmoutRespVo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "对公类型的资金账户不存在！");
        }
        if (getReserveAmoutRespVo.getAvailableAmout().compareTo(totalAmount) < 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前资金账户余额不足以抵扣服务费总额!");
        }

        try {
            //冻结金额+记录资金冻结明细
            reserveAcctCalculateService.toFrozen(serviceFeesSettle.getReserveFundId(), totalAmount, serviceFeesSettle.getId(), ReserveTranType.FREEZE.getCode(), true);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(serviceFeesSettle.getCustId());
            customerBill.setTranAmount(totalAmount);
            customerBill.setTruthAmount(totalAmount.negate());
            customerBill.setTranId(serviceFeesSettle.getId());
            customerBill.setReserveFundId(serviceFeesSettle.getReserveFundId());
            customerBill.setTranContent(BillType.SERVICE_FEE_SETTLE_FREEZE.getDesc());
            customerBill.setTranCode(BillType.SERVICE_FEE_SETTLE_FREEZE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
            ServiceFeesSettle udpateServiceFeesSettle = new ServiceFeesSettle();
            udpateServiceFeesSettle.setId(id);
            udpateServiceFeesSettle.setSubmitPerson(request.getHeader("userId"));
            udpateServiceFeesSettle.setSubmitTime(new Date());
            udpateServiceFeesSettle.setIsDraft("0");
            udpateServiceFeesSettle.setApprovalStatus(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
            boolean result = baseMapper.updateById(udpateServiceFeesSettle) == 1 ? true : false;
            if (result) {
                //发送飞书消息
                feishuMsgTemplateUtil.serviceFeesSettleApprovalMsg(corporateId, serviceFeesSettle.getCustId(), serviceFeesSettle.getCustName(),
                        serviceFeesSettle.getResponsName(), serviceFeesSettle.getDeptName(), serviceFeesSettle.getSettleTime(), serviceFeesSettle.getAdvCount()
                        , totalAmount, serviceFeesSettle.getReserveFundName(), serviceFeesSettle.getRemark(), serviceFeesSettle.getSubmitPerson());
            }
            return result;
        } catch (BaseServiceException e) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approval(String id, String approvalStatus, Long corporateId) {
        SettleListRespVo serviceFeesSettle = baseMapper.queryById(id);
        if (serviceFeesSettle == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        if (!ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(serviceFeesSettle.getApprovalStatus())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前结算单已处理");
        }
        try {
            //如果是审批通过
            if (ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(approvalStatus)) {
                //资金扣除
                reserveAcctCalculateService.reduceTotalAmount(serviceFeesSettle.getReserveFundId(), serviceFeesSettle.getTotalAmount(), id, ReserveTranType.DEDUCT.getCode(), true);

                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(serviceFeesSettle.getCustId());
                customerBill.setTranAmount(serviceFeesSettle.getTotalAmount());
                customerBill.setTruthAmount(serviceFeesSettle.getTotalAmount());
                customerBill.setTranId(id);
                customerBill.setReserveFundId(serviceFeesSettle.getReserveFundId());
                customerBill.setTranContent(BillType.SERVICE_FEE_SETTLE_DEDUCT.getDesc());
                customerBill.setTranCode(BillType.SERVICE_FEE_SETTLE_DEDUCT.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);

                ServiceFeesSettle udpateServiceFeesSettle = new ServiceFeesSettle();
                udpateServiceFeesSettle.setId(id);
                udpateServiceFeesSettle.setApprovalPerson(request.getHeader("userId"));
                udpateServiceFeesSettle.setApprovalTime(new Date());
                udpateServiceFeesSettle.setApprovalStatus(approvalStatus);
                udpateServiceFeesSettle.setUpdateBy(request.getHeader("userId"));
                udpateServiceFeesSettle.setUpdateTime(new Date());
                int updateResult = baseMapper.updateById(udpateServiceFeesSettle);
                if (updateResult > 0) {
                    SysUser sysUser =sysUserMapper.selectById(serviceFeesSettle.getSubmitPerson());
                    if(sysUser != null) {
                        //发送审批通过飞书消息
                        feishuMsgTemplateUtil.serviceFeesSettleApprovalResultMsg(corporateId, serviceFeesSettle.getCustName(), serviceFeesSettle.getResponsName(), serviceFeesSettle.getDeptName(),
                                serviceFeesSettle.getSettleTime(), serviceFeesSettle.getAdvCount(),
                                serviceFeesSettle.getTotalAmount(), serviceFeesSettle.getReserveFundName(), ApprovalStatusEnum.APPROVED_APPROVAL, sysUser.getOpenUserId());
                    }else{
                        log.info("未获取飞书用户信息，userId:{},发送飞书消息失败", serviceFeesSettle.getSubmitPerson());
                    }
                }
            } else {
                //审批拒绝 解除冻结金额
                reserveAcctCalculateService.toFrozen(serviceFeesSettle.getReserveFundId(), serviceFeesSettle.getTotalAmount().negate(), id, ReserveTranType.THAW.getCode(), true);

                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(serviceFeesSettle.getCustId());
                customerBill.setTranAmount(serviceFeesSettle.getTotalAmount());
                customerBill.setTruthAmount(serviceFeesSettle.getTotalAmount());
                customerBill.setTranId(id);
                customerBill.setReserveFundId(serviceFeesSettle.getReserveFundId());
                customerBill.setTranContent(BillType.SERVICE_FEE_SETTLE_THAW.getDesc());
                customerBill.setTranCode(BillType.SERVICE_FEE_SETTLE_THAW.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
                ServiceFeesSettle udpateServiceFeesSettle = new ServiceFeesSettle();
                udpateServiceFeesSettle.setId(id);
                udpateServiceFeesSettle.setApprovalPerson(request.getHeader("userId"));
                udpateServiceFeesSettle.setApprovalTime(new Date());
                udpateServiceFeesSettle.setApprovalStatus(approvalStatus);
                udpateServiceFeesSettle.setUpdateBy(request.getHeader("userId"));
                udpateServiceFeesSettle.setUpdateTime(new Date());
                int updateResult = baseMapper.updateById(udpateServiceFeesSettle);
                if (updateResult > 0) {
                    SysUser sysUser =sysUserMapper.selectById(serviceFeesSettle.getSubmitPerson());
                    if(sysUser != null) {
                        //发送审批通过飞书消息
                        feishuMsgTemplateUtil.serviceFeesSettleApprovalResultMsg(corporateId, serviceFeesSettle.getCustName(), serviceFeesSettle.getResponsName(), serviceFeesSettle.getDeptName(),
                                serviceFeesSettle.getSettleTime(), serviceFeesSettle.getAdvCount(),
                                serviceFeesSettle.getTotalAmount(), serviceFeesSettle.getReserveFundName(), ApprovalStatusEnum.REJECTED_APPROVAL,sysUser.getOpenUserId());
                    }else{
                        log.info("未获取飞书用户信息，userId:{},发送飞书消息失败", serviceFeesSettle.getSubmitPerson());
                    }
                }
            }
        } catch (BaseServiceException e) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}

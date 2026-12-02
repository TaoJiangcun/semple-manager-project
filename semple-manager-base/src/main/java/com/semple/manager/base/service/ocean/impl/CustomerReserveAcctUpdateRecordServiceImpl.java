package com.semple.manager.base.service.ocean.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctUpdateRecord;
import com.semple.manager.base.bean.ocean.CustomerReserveUpdateFile;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.vo.CustomerReserveUpdateRecordVo;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctUpdateRecordMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveUpdateRecordFileMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustReservUpdateRecordReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.CustomerReserveUpdateRecordRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryCustReserveUpdateRecordRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class CustomerReserveAcctUpdateRecordServiceImpl extends ServiceImpl<CustomerReserveAcctUpdateRecordMapper, CustomerReserveAcctUpdateRecord> implements CustomerReserveAcctUpdateRecordService {

    private final CustomerReserveAcctUpdateRecordMapper customerReserveAcctUpdateRecordMapper;

    private final CustomerReserveUpdateRecordFileMapper customerReserveUpdateRecordFileMapper;

    private final CustomerReserveAcctService customerReserveAcctService;

    private final CustomerInfoMapper customerInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final FeiShuImFeignService feiShuImFeignService;

    private final MessageGroupInfoService messageGroupInfoService;

    private final RedisUtils redisUtils;

    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final CorporateConfigService corporateConfigService;

    private final CustomerBillMapper customerBillMapper;

    @Autowired(required = true)
    private HttpServletRequest request;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int add(AddCustReservUpdateRecordReqVo reqVo) {
        GetReserveAmoutRespVo getReserveAmoutRespVo = reserveAcctCalculateService.getActualEffectiveAmount(reqVo.getReserveFundId());
        if (getReserveAmoutRespVo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
        }
        if (reqVo.getOptType() == 2 && getReserveAmoutRespVo.getAvailableAmout().compareTo(reqVo.getRebateAmount()) < 0) {
            throw new BaseServiceException(ExceptionEnum.BALANCE_NOT_ENOUGH_ERROR);
        }
        try {
            Long corporateId = Long.parseLong(request.getHeader("corporateId"));
            CustomerReserveAcctUpdateRecord customerReserveAcctUpdateRecord = new CustomerReserveAcctUpdateRecord();
            customerReserveAcctUpdateRecord.setCustId(reqVo.getCustId());
            customerReserveAcctUpdateRecord.setReserveFundId(reqVo.getReserveFundId());
            customerReserveAcctUpdateRecord.setAmount(reqVo.getAmount());
            customerReserveAcctUpdateRecord.setOptType(reqVo.getOptType());
            customerReserveAcctUpdateRecord.setReason(reqVo.getReason());
            if(StringUtils.isNotBlank(reqVo.getAdvertiserId())){
                customerReserveAcctUpdateRecord.setAdvertiserId(reqVo.getAdvertiserId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", ""));
            }
            customerReserveAcctUpdateRecord.setAdvertiserName(reqVo.getAdvertiserName());
            customerReserveAcctUpdateRecord.setRebatePolicy(reqVo.getRebatePolicy());
            customerReserveAcctUpdateRecord.setRebateTypeName(reqVo.getRebateTypeName());
            customerReserveAcctUpdateRecord.setRebateAmount(reqVo.getRebateAmount());
            customerReserveAcctUpdateRecord.setApprovalStatus(1);
            customerReserveAcctUpdateRecord.setCreateBy(request.getHeader("userId"));
            customerReserveAcctUpdateRecordMapper.insert(customerReserveAcctUpdateRecord);
            if (reqVo.getOptType() == 2) {

                //冻结金额+记录资金冻结明细
                reserveAcctCalculateService.toFrozen(reqVo.getReserveFundId(), reqVo.getRebateAmount(), customerReserveAcctUpdateRecord.getId(), ReserveTranType.FREEZE.getCode(), true);
            }

            if (!CollectionUtils.isEmpty(reqVo.getFileList())) {
                List<CustomerReserveUpdateFile> fileList = new ArrayList<>();
                for (String fileUrl : reqVo.getFileList()) {
                    CustomerReserveUpdateFile customerReserveUpdateFile = new CustomerReserveUpdateFile();
                    customerReserveUpdateFile.setUpdateRecordId(customerReserveAcctUpdateRecord.getId());
                    customerReserveUpdateFile.setFileUrl(fileUrl);
                    fileList.add(customerReserveUpdateFile);
                }
                customerReserveUpdateRecordFileMapper.insert(fileList);
            }
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                String title = "你有一条资金调整数据待审批";
                SysUser sysUser =sysUserMapper.selectById(request.getHeader("userId"));
                CustomerInfo customerInfo =customerInfoMapper.selectById(reqVo.getCustId());
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("申请人：").append(sysUser != null ? sysUser.getUserName() : "").append("\n");
                sbMsg.append("所属客户：").append(customerInfo!=null? customerInfo.getCustName() : "").append("\n");
                sbMsg.append("资金账户：").append(getReserveAmoutRespVo.getName()==null?"":getReserveAmoutRespVo.getName()).append("\n");
                sbMsg.append("操作金额：").append(reqVo.getAmount()==null?"":reqVo.getAmount()).append("\n");
                sbMsg.append("操作原因：").append(reqVo.getReason()==null?"":reqVo.getReason()).append("\n");
                sbMsg.append("广告账户：").append(reqVo.getAdvertiserName()==null?"":reqVo.getAdvertiserName()).append("\n");
                sbMsg.append("账户ID：").append(reqVo.getAdvertiserId()==null?"":reqVo.getAdvertiserId()).append("\n");
                sbMsg.append("返点类型：").append(reqVo.getRebateTypeName()==null?"":reqVo.getRebateTypeName()).append("\n");
                sbMsg.append("返点政策：").append(reqVo.getRebatePolicy()==null?"":reqVo.getRebatePolicy()).append("\n");
                sbMsg.append("实际金额：").append(reqVo.getRebateAmount()==null?"":reqVo.getRebateAmount()).append("\n");
                MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "资金调整审批提醒");
                if (messageGroupInfoRespVo != null) {
                    //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                    CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                    if (corporateConfig != null) {
                        Result<Boolean> r = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), title, sbMsg.toString(), "去审批", corporateConfig.getConfig() + "/#/layout/reserveChange", true);
                        log.info("发送飞书消息结果{}", JsonUtils.toJson(r));
                    }
                }
            }else{
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        } catch (Exception e) {
            log.error("增加资金账户更新记录,异常{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作失败");
        }
        return 1;
    }


    @Override
    public void submitApproval(String id, Integer approvalStatus, String refuseReason) {
        Long corporateId = Long.parseLong(request.getHeader("corporateId"));
        CustomerReserveUpdateRecordVo customerReserveAcctUpdateRecord = customerReserveAcctUpdateRecordMapper.queryById(id);
        if(customerReserveAcctUpdateRecord ==null){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "记录不存在");
        }
        if(customerReserveAcctUpdateRecord.getApprovalStatus() != 1){
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "记录不为审批中");
        }
        CustomerReserveAcctUpdateRecord updateRecord = new CustomerReserveAcctUpdateRecord();
        updateRecord.setApprovalStatus(approvalStatus);
        updateRecord.setApprovalPerson(request.getHeader("userId"));
        updateRecord.setRefuseReason(refuseReason);
        updateRecord.setApprovalTime(new Date());
        customerReserveAcctUpdateRecordMapper.update(updateRecord, new LambdaQueryWrapper<CustomerReserveAcctUpdateRecord>().eq(CustomerReserveAcctUpdateRecord::getId, id));
        String optTypeStr =null;
        String approvalStatusStr = null;

        if(customerReserveAcctUpdateRecord.getOptType() == 2){
            optTypeStr = "减款";
        }else if(customerReserveAcctUpdateRecord.getOptType() == 1){
            optTypeStr = "加款";
        }
        if (customerReserveAcctUpdateRecord.getOptType() == 2) {
            //扣款场景
            if (approvalStatus == 3) {
                //审批通过（扣除金额+扣除明细）
                reserveAcctCalculateService.reduceTotalAmount(customerReserveAcctUpdateRecord.getReserveFundId(), customerReserveAcctUpdateRecord.getRebateAmount(), customerReserveAcctUpdateRecord.getId(), ReserveTranType.DEDUCT.getCode(), true);
                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(customerReserveAcctUpdateRecord.getCustId());
                customerBill.setTranAmount(customerReserveAcctUpdateRecord.getRebateAmount());
                customerBill.setTruthAmount(customerReserveAcctUpdateRecord.getRebateAmount().negate());
                customerBill.setTranId(customerReserveAcctUpdateRecord.getId());
                customerBill.setReserveFundId(customerReserveAcctUpdateRecord.getReserveFundId());
                customerBill.setTranContent(BillType.MANUAL_REDUCE.getDesc());
                customerBill.setTranCode(BillType.MANUAL_REDUCE.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
            } else {
                //审批拒绝（解冻金额+解冻明细）
                reserveAcctCalculateService.toThaw(customerReserveAcctUpdateRecord.getReserveFundId(), customerReserveAcctUpdateRecord.getRebateAmount(), customerReserveAcctUpdateRecord.getId(), ReserveTranType.THAW.getCode());
            }
        }
        if (approvalStatus == 3) {
            if (customerReserveAcctUpdateRecord.getOptType() == 1) {
                customerReserveAcctService.updateIncrTotalAmount(customerReserveAcctUpdateRecord.getReserveFundId(), customerReserveAcctUpdateRecord.getRebateAmount(), customerReserveAcctUpdateRecord.getId(), ReserveTranType.MANUAL_INCRE.getCode());
                //保存账单信息
                CustomerBill customerBill = new CustomerBill();
                customerBill.setCustId(customerReserveAcctUpdateRecord.getCustId());
                customerBill.setTranAmount(customerReserveAcctUpdateRecord.getRebateAmount());
                customerBill.setTruthAmount(customerReserveAcctUpdateRecord.getRebateAmount());
                customerBill.setTranId(customerReserveAcctUpdateRecord.getId());
                customerBill.setReserveFundId(customerReserveAcctUpdateRecord.getReserveFundId());
                customerBill.setTranContent(BillType.MANUAL_INCRE.getDesc());
                customerBill.setTranCode(BillType.MANUAL_INCRE.getCode());
                customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                customerBill.setTranTime(new Date());
                customerBillMapper.insert(customerBill);
            }
            approvalStatusStr = "已同意";
        } else {
            approvalStatusStr = "已拒绝";
        }
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title ="资金调整审批结果通知";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("审批结果：").append(approvalStatusStr).append("(").append(refuseReason).append(")").append("\n");
            if(approvalStatus==3){
                sbMsg.append("操作类型：").append(optTypeStr).append("\n");
            }else{
                sbMsg.append("操作类型：").append(optTypeStr).append("\n");
            }
            sbMsg.append("所属客户：").append(customerReserveAcctUpdateRecord.getCustName()==null?"":customerReserveAcctUpdateRecord.getCustName()).append("\n");
            sbMsg.append("资金账户：").append(customerReserveAcctUpdateRecord.getReserveFundName()==null?"":customerReserveAcctUpdateRecord.getReserveFundName()).append("\n");
            sbMsg.append("操作金额：").append(customerReserveAcctUpdateRecord.getAmount()==null?"":customerReserveAcctUpdateRecord.getAmount()).append("\n");
            sbMsg.append("操作原因：").append(customerReserveAcctUpdateRecord.getReason()==null?"":customerReserveAcctUpdateRecord.getReason()).append("\n");
            sbMsg.append("广告账户：").append(customerReserveAcctUpdateRecord.getAdvertiserName()==null?"":customerReserveAcctUpdateRecord.getAdvertiserName()).append("\n");
            sbMsg.append("账户ID：").append(customerReserveAcctUpdateRecord.getAdvertiserId()==null?"":customerReserveAcctUpdateRecord.getAdvertiserId()).append("\n");
            sbMsg.append("返点类型：").append(customerReserveAcctUpdateRecord.getRebateTypeName()==null?"":customerReserveAcctUpdateRecord.getRebateTypeName()).append("\n");
            sbMsg.append("返点政策：").append(customerReserveAcctUpdateRecord.getRebatePolicy()==null?"":customerReserveAcctUpdateRecord.getRebatePolicy()).append("\n");
            sbMsg.append("实际金额：").append(customerReserveAcctUpdateRecord.getRebateAmount()==null?"":customerReserveAcctUpdateRecord.getRebateAmount()).append("\n");
            if(StringUtils.isNotBlank(customerReserveAcctUpdateRecord.getOpenUserId())) {
                Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, customerReserveAcctUpdateRecord.getOpenUserId(), title, sbMsg.toString(), false);
                log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
            }
        }else{
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    @Override
    public QueryCustReserveUpdateRecordRespVo queryList(Integer pageIndex, Integer pageSize, String custId, Integer optType,String id, Long corporateId, Integer approvalStatus) {
        //List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(corporateId, null);
        Page page = new Page<>(pageIndex, pageSize);
        Page<CustomerReserveUpdateRecordRespVo> customerReserveUpdateRecordRespVoPage = customerReserveAcctUpdateRecordMapper.queryList(page, custId, optType, id,corporateId, approvalStatus);
        customerReserveUpdateRecordRespVoPage.getRecords().forEach(x -> {
            LambdaQueryWrapper<CustomerReserveUpdateFile> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CustomerReserveUpdateFile::getUpdateRecordId, x.getId());
            List<CustomerReserveUpdateFile> reserveFileList = customerReserveUpdateRecordFileMapper.selectList(queryWrapper);
            List<String> fileList = reserveFileList.stream().map(CustomerReserveUpdateFile::getFileUrl).collect(Collectors.toList());
            x.setFileList(fileList);
        });
        QueryCustReserveUpdateRecordRespVo queryCustReserveUpdateRecordRespVo = new QueryCustReserveUpdateRecordRespVo();
        queryCustReserveUpdateRecordRespVo.setPage(customerReserveUpdateRecordRespVoPage);
        queryCustReserveUpdateRecordRespVo.setTotalIncreAmount(customerReserveAcctUpdateRecordMapper.getIncrTotalAmount(custId, optType, corporateId));
        queryCustReserveUpdateRecordRespVo.setTotalReduceAmount(customerReserveAcctUpdateRecordMapper.getReduceTotalAmount(custId, optType, corporateId));
        return queryCustReserveUpdateRecordRespVo;
    }
}
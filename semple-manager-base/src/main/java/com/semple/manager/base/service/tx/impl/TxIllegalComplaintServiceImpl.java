package com.semple.manager.base.service.tx.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.Corporate;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctInfo;
import com.semple.manager.base.bean.tx.TxIllegalComplaint;
import com.semple.manager.base.enums.TxActionTypeEnum;
import com.semple.manager.base.enums.TxComplaintStatusEnum;
import com.semple.manager.base.enums.TxIllegalLevelEnum;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.CorporateMapper;
import com.semple.manager.base.mapper.ocean.CustomerGroupInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.tx.TxIllegalComplaintMapper;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.service.tx.TxIllegalComplaintService;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.resp.CustomerInfoRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxIllegalComplaintRespVo;
import com.semple.manager.feign.out.TencentApiFeignService;
import com.semple.manager.out.vo.req.TxGetIllegalComplaintReqVo;
import com.semple.manager.out.vo.resp.TxGetAdvApiRespVo;
import com.semple.manager.out.vo.resp.TxGetIllegalComplaintPageRespVo;
import com.semple.manager.out.vo.resp.TxGetIllegalComplaintRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年12月02日 14:09
 * @description
 */
@Slf4j
@Service
public class TxIllegalComplaintServiceImpl extends ServiceImpl<TxIllegalComplaintMapper, TxIllegalComplaint> implements TxIllegalComplaintService {

    @Autowired
    private CorporateMapper corporateMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Autowired
    private TxAdvertiserAcctInfoMapper txAdvertiserAcctInfoMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private TencentApiFeignService tencentApiFeignService;

    @Autowired
    private CustomerGroupInfoMapper customerGroupInfoMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private MessageGroupInfoService messageGroupInfoService;
    @Autowired
    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    @Autowired
    private WechatMsgTemplateUtil wechatMsgTemplateUtil;

    @Override
    public void syncIllegalComplaint(Integer type) {
        // 获取所有公司
        LambdaQueryWrapper<Corporate> corporateLambdaQueryWrapper = new LambdaQueryWrapper<>();
        corporateLambdaQueryWrapper.eq(Corporate::getDeleted, 1);
        List<Corporate> corporateList = corporateMapper.selectList(corporateLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(corporateList)) {
            log.error("未获取公司信息");
            return;
        }
        corporateList.forEach(corporate -> {
            // 获取对应公司下所有代理商
            LambdaQueryWrapper<AgentInfo> agentQueryWrapper = new LambdaQueryWrapper<>();
            agentQueryWrapper.eq(AgentInfo::getCorporateId, corporate.getId()).eq(AgentInfo::getDeleted, 1);
            List<AgentInfo> agentInfos = agentInfoMapper.selectList(agentQueryWrapper);
            if (CollectionUtils.isEmpty(agentInfos)) {
                log.error("未获取代理商信息,公司id:{}", corporate.getId());
                return;
            }
            agentInfos.forEach(agentInfo -> {
                String tokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentInfo.getId());
                if (!redisUtils.exists(tokenKey)){
                    log.error("未获取token,公司id:{},代理商id:{}", corporate.getId(), agentInfo.getId());
                    return;
                }
                // 获取token
                String token = redisUtils.hget(tokenKey,"access_token");
                Long cursor = null;
                while ( true){
                    // 获取代理商所有广告账户
                    Result<TxGetAdvApiRespVo> txGetAdvApiRespVo = tencentApiFeignService.getAdvertiser(token, cursor);
                    if (!txGetAdvApiRespVo.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                        log.error("获取腾讯代理商下全部广告账户失败,代理商id{}",  agentInfo.getId());
                        break;
                    }
                    if (txGetAdvApiRespVo.getData() == null){
                        log.error("获取 腾讯代理商下全部广告账户为空,代理商id{}", agentInfo.getId());
                        break;
                    }
                    List<Long> accountIdList = txGetAdvApiRespVo.getData().getAccountIds();
                    if (org.springframework.util.CollectionUtils.isEmpty(accountIdList)){
                        log.error("获取腾讯代理商下全部广告账户为空,代理商id{}", agentInfo.getId());
                        break;
                    }
                    int page = 1;
                    // 获取违规扣罚记录列表
                    while ( true) {
                        TxGetIllegalComplaintReqVo reqVo = new TxGetIllegalComplaintReqVo();
                        reqVo.setAccessToken(token);
                        reqVo.setAccountIdList(accountIdList);
                        reqVo.setPage(page);
                        reqVo.setPageSize(100);
                        if (type == 1){
                            reqVo.setStartTime(DateUtils.localDateToStr(LocalDate.now().withDayOfYear(1)));
                        } else if (type == 2){
                            reqVo.setStartTime(DateUtils.localDateToStr(LocalDate.now().minusDays(1)));
                        }
                        reqVo.setEndTime(DateUtils.localDateToStr(LocalDate.now()));
                        Result<TxGetIllegalComplaintPageRespVo> txGetIllegalComplaintPageRespVoResult = tencentApiFeignService.getIllegalComplaint(reqVo);
                        if (!txGetIllegalComplaintPageRespVoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                            log.error("获取腾讯代理商下违规账户失败,代理商id{}",  agentInfo.getId());
                            break;
                        }
                        if (txGetIllegalComplaintPageRespVoResult.getData() == null){
                            log.error("获取 腾讯代理商下全部广告账户为空,代理商id{}", agentInfo.getId());
                            break;
                        }
                        // 遍历处理违规账户列表
                        List<TxGetIllegalComplaintRespVo> list = txGetIllegalComplaintPageRespVoResult.getData().getList();
                        for (TxGetIllegalComplaintRespVo txGetIllegalComplaintRespVo : list){
                            if (!this.saveIllegalComplaint(txGetIllegalComplaintRespVo, agentInfo)){
                                log.error("保存账户违规详情失败,公司id{},代理商id{},广告账户id{}", corporate.getId(), agentInfo.getId(), txGetIllegalComplaintRespVo.getAdvertiserAccountId());
                            }
                        }
                        if (!txGetIllegalComplaintPageRespVoResult.getData().getHasMore()){
                            break;
                        }
                        page++;
                    }
                    cursor = txGetAdvApiRespVo.getData().getCursor();
                    if (cursor==null || cursor==0L){
                        break;
                    }
                }
            });
        });
    }

    @Override
    public Page<QueryTxIllegalComplaintRespVo> findPage(Long corporateId,String advertiserName, String illegalOrderId, Date illegalTime, String complaintStatus, String custId, String responsId, Integer pageIndex, Integer pageSize) {
        Page<QueryTxIllegalComplaintRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), advertiserName, illegalOrderId, illegalTime, complaintStatus, custId, responsId);
        if (CollectionUtil.isNotEmpty(page.getRecords())){
            page.getRecords().forEach(queryTxIllegalComplaintRespVo -> {
                queryTxIllegalComplaintRespVo.setActionTypeDesc(TxActionTypeEnum.getByCode(queryTxIllegalComplaintRespVo.getActionType()).getValue());
                queryTxIllegalComplaintRespVo.setComplaintStatusDesc(TxComplaintStatusEnum.getByCode(queryTxIllegalComplaintRespVo.getComplaintStatus()).getValue());
                queryTxIllegalComplaintRespVo.setIllegalLevelDesc(TxIllegalLevelEnum.getByCode(queryTxIllegalComplaintRespVo.getIllegalLevel()).getValue());
            });
        }
        return page;
    }

    private boolean saveIllegalComplaint(TxGetIllegalComplaintRespVo txGetIllegalComplaintRespVo, AgentInfo agentInfo) {
        // 获取腾讯广告账户信息
        if (txGetIllegalComplaintRespVo == null){
            return false;
        }
        TxAdvertiserAcctInfo txAdvertiserAcctInfo = txAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<>(TxAdvertiserAcctInfo.class).eq(TxAdvertiserAcctInfo::getAdvertiserId, txGetIllegalComplaintRespVo.getAdvertiserAccountId()).eq(TxAdvertiserAcctInfo::getAgentId, agentInfo.getId()).eq(TxAdvertiserAcctInfo::getDeleted, 1));
        TxIllegalComplaint txIllegalComplaint = this.getOne(new LambdaQueryWrapper<TxIllegalComplaint>().eq(TxIllegalComplaint::getIllegalOrderId, txGetIllegalComplaintRespVo.getIllegalOrderId()));
        if (txIllegalComplaint == null){
            txIllegalComplaint = new TxIllegalComplaint();
            txIllegalComplaint.setCorporateId(agentInfo.getCorporateId());
            txIllegalComplaint.setIllegalOrderId(txGetIllegalComplaintRespVo.getIllegalOrderId());
            txIllegalComplaint.setAdvertiserAccountId(txGetIllegalComplaintRespVo.getAdvertiserAccountId());
            txIllegalComplaint.setAdvertiserName(txGetIllegalComplaintRespVo.getAdvertiserName());
            txIllegalComplaint.setActionType(txGetIllegalComplaintRespVo.getActionType());
            txIllegalComplaint.setIllegalTime(DateUtils.strToDateTime(txGetIllegalComplaintRespVo.getIllegalTime(), DateUtils.DATETIME_FORMAT));
            txIllegalComplaint.setIllegalLevel(txGetIllegalComplaintRespVo.getIllegalLevel());
            txIllegalComplaint.setIllegalReason(txGetIllegalComplaintRespVo.getIllegalReason());
            txIllegalComplaint.setComplaintStatus(txGetIllegalComplaintRespVo.getComplaintStatus());
            txIllegalComplaint.setRejectReason(txGetIllegalComplaintRespVo.getRejectReason());
            if (CollectionUtils.isNotEmpty(txGetIllegalComplaintRespVo.getRejectEvidenceList())){
                txIllegalComplaint.setRejectEvidenceList(String.join(",",txGetIllegalComplaintRespVo.getRejectEvidenceList()));
            }
            if (txAdvertiserAcctInfo != null){
                txIllegalComplaint.setCustId(txAdvertiserAcctInfo.getCustId());

                if (TxComplaintStatusEnum.AUDIT_PASS.getCode().equals(txGetIllegalComplaintRespVo.getComplaintStatus())||TxComplaintStatusEnum.AUDIT_REJECT.getCode().equals(txGetIllegalComplaintRespVo.getComplaintStatus())){
                    //  获取客户信息
                    CustomerInfoRespVo internalCustomerInfoById = customerInfoMapper.findInternalCustomerInfoById(txAdvertiserAcctInfo.getCustId());
                    // 获取要发送消息的群
                    MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(agentInfo.getCorporateId(), "腾讯申诉状态变更提醒");
                    if (messageGroupInfoRespVo != null && internalCustomerInfoById!=null){
                        // 新违规消息发送飞书和腾讯消息
                        feishuMsgTemplateUtil.appealStatusNoChangeReminder(agentInfo.getCorporateId(),messageGroupInfoRespVo.getGroupId(), txIllegalComplaint.getIllegalOrderId(),
                                txIllegalComplaint.getAdvertiserName(), txIllegalComplaint.getAdvertiserAccountId(),internalCustomerInfoById.getCustName(),
                                internalCustomerInfoById.getResponsName(), internalCustomerInfoById.getDeptName(),txIllegalComplaint.getIllegalReason(),
                                TxActionTypeEnum.getByCode(txGetIllegalComplaintRespVo.getActionType()).getValue(),txGetIllegalComplaintRespVo.getIllegalTime(),
                                TxIllegalLevelEnum.getByCode(txGetIllegalComplaintRespVo.getIllegalLevel()).getValue(),TxComplaintStatusEnum.getByCode(txIllegalComplaint.getComplaintStatus()).getValue(), txIllegalComplaint.getRejectReason());
                        CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class).eq(CustomerGroupInfo::getCustId, txAdvertiserAcctInfo.getCustId()).eq(CustomerGroupInfo::getDeleted, 1));
                        if (customerGroupInfo != null){
                            wechatMsgTemplateUtil.appealStatusNoChangeReminder(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(),txIllegalComplaint.getIllegalOrderId(),
                                    txIllegalComplaint.getAdvertiserName(), txIllegalComplaint.getAdvertiserAccountId(),internalCustomerInfoById.getCustName(),
                                    internalCustomerInfoById.getResponsName(), internalCustomerInfoById.getDeptName(),txIllegalComplaint.getIllegalReason(),
                                    TxActionTypeEnum.getByCode(txGetIllegalComplaintRespVo.getActionType()).getValue(),txGetIllegalComplaintRespVo.getIllegalTime(),
                                    TxIllegalLevelEnum.getByCode(txGetIllegalComplaintRespVo.getIllegalLevel()).getValue(),TxComplaintStatusEnum.getByCode(txIllegalComplaint.getComplaintStatus()).getValue(), txIllegalComplaint.getRejectReason());
                        }
                    }
                }
            }
            return this.save(txIllegalComplaint);
        } else {
            txIllegalComplaint.setCorporateId(agentInfo.getCorporateId());
            txIllegalComplaint.setIllegalOrderId(txGetIllegalComplaintRespVo.getIllegalOrderId());
            txIllegalComplaint.setAdvertiserAccountId(txGetIllegalComplaintRespVo.getAdvertiserAccountId());
            txIllegalComplaint.setAdvertiserName(txGetIllegalComplaintRespVo.getAdvertiserName());
            txIllegalComplaint.setActionType(txGetIllegalComplaintRespVo.getActionType());
            txIllegalComplaint.setIllegalTime(DateUtils.strToDateTime(txGetIllegalComplaintRespVo.getIllegalTime(), DateUtils.DATETIME_FORMAT));
            txIllegalComplaint.setIllegalLevel(txGetIllegalComplaintRespVo.getIllegalLevel());
            txIllegalComplaint.setIllegalReason(txGetIllegalComplaintRespVo.getIllegalReason());
            txIllegalComplaint.setRejectReason(txGetIllegalComplaintRespVo.getRejectReason());
            if (CollectionUtils.isNotEmpty(txGetIllegalComplaintRespVo.getRejectEvidenceList())){
                txIllegalComplaint.setRejectEvidenceList(String.join(",",txGetIllegalComplaintRespVo.getRejectEvidenceList()));
            }
            if (txAdvertiserAcctInfo != null){
                txIllegalComplaint.setCustId(txAdvertiserAcctInfo.getCustId());
                if ((TxComplaintStatusEnum.AUDIT_PASS.getCode().equals(txGetIllegalComplaintRespVo.getComplaintStatus())||TxComplaintStatusEnum.AUDIT_REJECT.getCode().equals(txGetIllegalComplaintRespVo.getComplaintStatus()))
                    && !txGetIllegalComplaintRespVo.getComplaintStatus().equals(txIllegalComplaint.getComplaintStatus())){
                    //  获取客户信息
                    CustomerInfoRespVo internalCustomerInfoById = customerInfoMapper.findInternalCustomerInfoById(txAdvertiserAcctInfo.getCustId());
                    // 获取要发送消息的群
                    MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(agentInfo.getCorporateId(), "账户违规提醒");
                    if (messageGroupInfoRespVo != null && internalCustomerInfoById!=null){
                        // 新违规消息发送飞书和腾讯消息
                        feishuMsgTemplateUtil.appealStatusNoChangeReminder(agentInfo.getCorporateId(),messageGroupInfoRespVo.getGroupId(), txIllegalComplaint.getIllegalOrderId(),
                                txIllegalComplaint.getAdvertiserName(), txIllegalComplaint.getAdvertiserAccountId(),internalCustomerInfoById.getCustName(),
                                internalCustomerInfoById.getResponsName(), internalCustomerInfoById.getDeptName(),txIllegalComplaint.getIllegalReason(),
                                TxActionTypeEnum.getByCode(txGetIllegalComplaintRespVo.getActionType()).getValue(),txGetIllegalComplaintRespVo.getIllegalTime(),
                                TxIllegalLevelEnum.getByCode(txGetIllegalComplaintRespVo.getIllegalLevel()).getValue(),TxComplaintStatusEnum.getByCode(txGetIllegalComplaintRespVo.getComplaintStatus()).getValue(), txIllegalComplaint.getRejectReason());
                        CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class).eq(CustomerGroupInfo::getCustId, txAdvertiserAcctInfo.getCustId()).eq(CustomerGroupInfo::getDeleted, 1));
                        if (customerGroupInfo != null){
                            wechatMsgTemplateUtil.appealStatusNoChangeReminder(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(),txIllegalComplaint.getIllegalOrderId(),
                                    txIllegalComplaint.getAdvertiserName(), txIllegalComplaint.getAdvertiserAccountId(),internalCustomerInfoById.getCustName(),
                                    internalCustomerInfoById.getResponsName(), internalCustomerInfoById.getDeptName(),txIllegalComplaint.getIllegalReason(),
                                    TxActionTypeEnum.getByCode(txGetIllegalComplaintRespVo.getActionType()).getValue(),txGetIllegalComplaintRespVo.getIllegalTime(),
                                    TxIllegalLevelEnum.getByCode(txGetIllegalComplaintRespVo.getIllegalLevel()).getValue(),TxComplaintStatusEnum.getByCode(txGetIllegalComplaintRespVo.getComplaintStatus()).getValue(), txIllegalComplaint.getRejectReason());
                        }
                    }
                }
            }
            txIllegalComplaint.setComplaintStatus(txGetIllegalComplaintRespVo.getComplaintStatus());
            return this.updateById(txIllegalComplaint);
        }
    }
}

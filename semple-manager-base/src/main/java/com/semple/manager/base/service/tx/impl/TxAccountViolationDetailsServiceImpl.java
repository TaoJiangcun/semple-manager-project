package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.Corporate;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.bean.tx.TxAccountViolationDetails;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctInfo;
import com.semple.manager.base.enums.TxActionTypeEnum;
import com.semple.manager.base.enums.TxIllegalLevelEnum;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.CorporateMapper;
import com.semple.manager.base.mapper.ocean.CustomerGroupInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.tx.TxAccountViolationDetailsMapper;
import com.semple.manager.base.mapper.tx.TxAdvertiserAcctInfoMapper;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.service.tx.TxAccountViolationDetailsService;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.resp.CustomerInfoRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxAccountViolationDetailsRespVo;
import com.semple.manager.feign.out.TencentApiFeignService;
import com.semple.manager.out.vo.req.TxGetPunishmentReqVo;
import com.semple.manager.out.vo.resp.TxGetAdvApiRespVo;
import com.semple.manager.out.vo.resp.TxGetPunishmentPageRespVo;
import com.semple.manager.out.vo.resp.TxGetPunishmentRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年12月02日 14:30
 * @description
 */
@Slf4j
@Service
public class TxAccountViolationDetailsServiceImpl extends ServiceImpl<TxAccountViolationDetailsMapper, TxAccountViolationDetails> implements TxAccountViolationDetailsService {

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
    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;

    @Autowired
    private WechatMsgTemplateUtil wechatMsgTemplateUtil;

    @Autowired
    private MessageGroupInfoService messageGroupInfoService;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private CustomerGroupInfoMapper customerGroupInfoMapper;

    @Override
    public void syncAccountViolationDetails(Integer type) {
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
            // 获取今年开始时间
            LocalDateTime startOfYear = LocalDate.now().minusDays(1).atStartOfDay();
            if (type == 1){
                startOfYear = LocalDateTime.of(LocalDate.now().getYear(), 1, 1, 0, 0, 0);
            }
            long startOfYearMillis = startOfYear.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            agentInfos.forEach(agentInfo -> {
                String tokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, agentInfo.getId());
                if (!redisUtils.exists(tokenKey)){
                    log.error("未获取token,公司id:{},代理商id:{}", corporate.getId(), agentInfo.getId());
                    return;
                }
                // 获取token
                String token = redisUtils.hget(tokenKey,"access_token");
                Long cursor = null;
                while (true){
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
                    while ( true){
                        // 获取账户违规列表
                        TxGetPunishmentReqVo reqVo = new TxGetPunishmentReqVo();
                        reqVo.setAccessToken(token);
                        reqVo.setAccountIdList(accountIdList);
                        reqVo.setPage(page);
                        reqVo.setPageSize(1000);
                        reqVo.setIllegalStartTime(startOfYearMillis);
                        reqVo.setIllegalEndTime(System.currentTimeMillis());
                        Result<TxGetPunishmentPageRespVo> punishmentPageRespVoResult = tencentApiFeignService.getPunishment(reqVo);
                        if (!punishmentPageRespVoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                            log.error("获取腾讯代理商下全部广告账户失败,代理商id{}",  agentInfo.getId());
                            break;
                        }
                        if (punishmentPageRespVoResult.getData() == null){
                            log.error("获取 腾讯代理商下全部广告账户为空,代理商id{}", agentInfo.getId());
                            break;
                        }
                        // 遍历处理违规账户列表
                        List<TxGetPunishmentRespVo> list = punishmentPageRespVoResult.getData().getList();
                        for (TxGetPunishmentRespVo txGetPunishmentRespVo : list){
                            if (!this.saveAccountViolationDetails(txGetPunishmentRespVo, agentInfo)){
                                log.error("保存账户违规详情失败,公司id{},代理商id{},广告账户id{}", corporate.getId(), agentInfo.getId(), txGetPunishmentRespVo.getUid());
                            }
                        }
                        if (!punishmentPageRespVoResult.getData().getHasMore()){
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
    public Page<QueryTxAccountViolationDetailsRespVo> findPage(Long corporateId,String companyName, String orderId, Date illegalTime, Date pushTime, String custId, String responsId,Integer pageIndex, Integer pageSize) {
        Page<QueryTxAccountViolationDetailsRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), companyName, orderId, illegalTime, pushTime, custId, responsId);
        if (CollectionUtils.isNotEmpty(page.getRecords())){
            page.getRecords().forEach(queryTxAccountViolationDetailsRespVo -> {
                queryTxAccountViolationDetailsRespVo.setActionTypeDesc(TxActionTypeEnum.getByCode(queryTxAccountViolationDetailsRespVo.getActionType()).getValue());
                queryTxAccountViolationDetailsRespVo.setLevelDesc(TxIllegalLevelEnum.getByCode(queryTxAccountViolationDetailsRespVo.getLevel()).getValue());
            });
        }
        return page;
    }

    private boolean saveAccountViolationDetails(TxGetPunishmentRespVo txGetPunishmentRespVo, AgentInfo agentInfo) {
        // 获取腾讯广告账户信息
        if (txGetPunishmentRespVo == null){
            return false;
        }
        TxAdvertiserAcctInfo txAdvertiserAcctInfo = txAdvertiserAcctInfoMapper.selectOne(new LambdaQueryWrapper<>(TxAdvertiserAcctInfo.class).eq(TxAdvertiserAcctInfo::getAdvertiserId, txGetPunishmentRespVo.getUid()).eq(TxAdvertiserAcctInfo::getAgentId, agentInfo.getId()).eq(TxAdvertiserAcctInfo::getDeleted, 1));
        // 判断扣罚id是否存在，不存在保存，存在更新
        TxAccountViolationDetails txAccountViolationDetails = this.getOne(new LambdaQueryWrapper<TxAccountViolationDetails>().eq(TxAccountViolationDetails::getOrderId, txGetPunishmentRespVo.getOrderId()).eq(TxAccountViolationDetails::getDeleted, 1));
        if (txAccountViolationDetails == null) {
            txAccountViolationDetails = new TxAccountViolationDetails();
            txAccountViolationDetails.setCorporateId(agentInfo.getCorporateId());
            txAccountViolationDetails.setOrderId(txGetPunishmentRespVo.getOrderId());
            txAccountViolationDetails.setUid(txGetPunishmentRespVo.getUid());
            txAccountViolationDetails.setCompanyName(txGetPunishmentRespVo.getCompanyName());
            txAccountViolationDetails.setTid(txGetPunishmentRespVo.getTid());
            txAccountViolationDetails.setDcid(txGetPunishmentRespVo.getDcid());
            txAccountViolationDetails.setIllegalTime(DateUtils.strToDate(txGetPunishmentRespVo.getIllegalTime(), DateUtils.DATE_FORMAT));
            txAccountViolationDetails.setNewIllegalObj(txGetPunishmentRespVo.getNewIllegalObj());
            txAccountViolationDetails.setActionType(txGetPunishmentRespVo.getActionType());
            txAccountViolationDetails.setPunishRatio(txGetPunishmentRespVo.getPunishRatio());
            txAccountViolationDetails.setPunishMoney(txGetPunishmentRespVo.getPunishMoney());
            txAccountViolationDetails.setDeductId(txGetPunishmentRespVo.getDeductId());
            txAccountViolationDetails.setDeductMoney(txGetPunishmentRespVo.getDeductMoney());
            txAccountViolationDetails.setPushTime(DateUtils.strToDateTime(txGetPunishmentRespVo.getCreateTime(), DateUtils.DATETIME_FORMAT));
            txAccountViolationDetails.setLevel(txGetPunishmentRespVo.getLevel());
            txAccountViolationDetails.setReason(txGetPunishmentRespVo.getReason());
            txAccountViolationDetails.setIllegalScene(txGetPunishmentRespVo.getIllegalScene());
            txAccountViolationDetails.setCertificateList(String.join(",",txGetPunishmentRespVo.getCertificateList()));
            if (txAdvertiserAcctInfo != null){
                txAccountViolationDetails.setCustId(txAdvertiserAcctInfo.getCustId());
                //  获取客户信息
                CustomerInfoRespVo internalCustomerInfoById = customerInfoMapper.findInternalCustomerInfoById(txAdvertiserAcctInfo.getCustId());
                // 获取要发送消息的群
                MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(agentInfo.getCorporateId(), "账户违规提醒");
                if (messageGroupInfoRespVo != null && internalCustomerInfoById!=null){
                    // 新违规消息发送飞书和腾讯消息
                    String buttonUrl = "https://e.qq.com/ams/agency/manage/punishment/list?params={%22industry_id_list%22:[]}" ;
                    feishuMsgTemplateUtil.accountViolationAlert(agentInfo.getCorporateId(),messageGroupInfoRespVo.getGroupId(), txAccountViolationDetails.getOrderId(),
                            txAccountViolationDetails.getCompanyName(),txAccountViolationDetails.getUid(),internalCustomerInfoById.getCustName(),
                            internalCustomerInfoById.getResponsName(),internalCustomerInfoById.getDeptName(),txAccountViolationDetails.getTid(),
                            txAccountViolationDetails.getDcid(),txAccountViolationDetails.getReason(),txGetPunishmentRespVo.getIllegalTime(),
                            txAccountViolationDetails.getNewIllegalObj(), TxActionTypeEnum.getByCode(txGetPunishmentRespVo.getActionType()).getValue(),
                            txAccountViolationDetails.getDeductId(), txAccountViolationDetails.getDeductMoney(), txAccountViolationDetails.getPunishMoney(),
                            txAccountViolationDetails.getPunishRatio(),txGetPunishmentRespVo.getCreateTime(), TxIllegalLevelEnum.getByCode(txAccountViolationDetails.getLevel()).getValue(),
                            txAccountViolationDetails.getIllegalScene(), txAccountViolationDetails.getCertificateList(), buttonUrl);
                    CustomerGroupInfo customerGroupInfo = customerGroupInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerGroupInfo.class).eq(CustomerGroupInfo::getCustId, txAdvertiserAcctInfo.getId()).eq(CustomerGroupInfo::getDeleted, 1));
                    if (customerGroupInfo != null){
                        wechatMsgTemplateUtil.accountViolationAlert(customerGroupInfo.getGroupId(), customerGroupInfo.getWechatUserId(), customerGroupInfo.getGuid(),txAccountViolationDetails.getOrderId(),
                                txAccountViolationDetails.getCompanyName(),txAccountViolationDetails.getUid(),txAccountViolationDetails.getTid(),
                                txAccountViolationDetails.getDcid(),txAccountViolationDetails.getReason(),txGetPunishmentRespVo.getIllegalTime(),
                                txAccountViolationDetails.getNewIllegalObj(), TxActionTypeEnum.getByCode(txGetPunishmentRespVo.getActionType()).getValue(),
                                txAccountViolationDetails.getDeductId(), txAccountViolationDetails.getDeductMoney(), txAccountViolationDetails.getPunishMoney(),
                                txAccountViolationDetails.getPunishRatio(),txGetPunishmentRespVo.getCreateTime(), TxIllegalLevelEnum.getByCode(txAccountViolationDetails.getLevel()).getValue(),
                                txAccountViolationDetails.getIllegalScene(), txAccountViolationDetails.getCertificateList());
                    }
                }
            }
            return this.save(txAccountViolationDetails);
        } else {
            txAccountViolationDetails.setCorporateId(agentInfo.getCorporateId());
            txAccountViolationDetails.setUid(txGetPunishmentRespVo.getUid());
            txAccountViolationDetails.setCompanyName(txGetPunishmentRespVo.getCompanyName());
            txAccountViolationDetails.setTid(txGetPunishmentRespVo.getTid());
            txAccountViolationDetails.setDcid(txGetPunishmentRespVo.getDcid());
            txAccountViolationDetails.setIllegalTime(DateUtils.strToDate(txGetPunishmentRespVo.getIllegalTime(), DateUtils.DATE_FORMAT));
            txAccountViolationDetails.setNewIllegalObj(txGetPunishmentRespVo.getNewIllegalObj());
            txAccountViolationDetails.setActionType(txGetPunishmentRespVo.getActionType());
            txAccountViolationDetails.setPunishRatio(txGetPunishmentRespVo.getPunishRatio());
            txAccountViolationDetails.setPunishMoney(txGetPunishmentRespVo.getPunishMoney());
            txAccountViolationDetails.setDeductId(txGetPunishmentRespVo.getDeductId());
            txAccountViolationDetails.setDeductMoney(txGetPunishmentRespVo.getDeductMoney());
            txAccountViolationDetails.setPushTime(DateUtils.strToDateTime(txGetPunishmentRespVo.getCreateTime(), DateUtils.DATETIME_FORMAT));
            txAccountViolationDetails.setLevel(txGetPunishmentRespVo.getLevel());
            txAccountViolationDetails.setReason(txGetPunishmentRespVo.getReason());
            txAccountViolationDetails.setIllegalScene(txGetPunishmentRespVo.getIllegalScene());
            txAccountViolationDetails.setCertificateList(String.join(",",txGetPunishmentRespVo.getCertificateList()));
            if (txAdvertiserAcctInfo != null){
                txAccountViolationDetails.setCustId(txAdvertiserAcctInfo.getCustId());
            }
            return this.updateById(txAccountViolationDetails);
        }
    }
}

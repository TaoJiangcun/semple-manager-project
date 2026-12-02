package com.semple.manager.base.service.ocean.impl;

import com.semple.manager.base.bean.vo.QueryPendingApprovalVo;
import com.semple.manager.base.mapper.ocean.SynApprovalStatusMapper;
import com.semple.manager.base.service.ocean.AdvancesApprovalService;
import com.semple.manager.base.service.ocean.AdvancesDelayApprovalService;
import com.semple.manager.base.service.ocean.CustomerRefundCashApprovalService;
import com.semple.manager.base.service.ocean.SynApprovalStatusService;
import com.semple.manager.base.service.ocean.RebateInsertApprovalService;
import com.semple.manager.base.service.ocean.RebateUpdateApprovalService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.GetApprovalStatusReqVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import com.semple.manager.out.vo.resp.GetApprovalInstanceStatusRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName FeishuApprovalServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 14:04
 * @Version 1.0
 */
@Service
@Slf4j
public class SynApprovalStatusServiceImpl implements SynApprovalStatusService {

    @Autowired
    private SynApprovalStatusMapper synApprovalStatusMapper;

    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RebateInsertApprovalService rebateInsertApprovalService;

    @Autowired
    private RebateUpdateApprovalService rebateUpdateApprovalService;

    @Autowired
    private AdvancesDelayApprovalService advancesDelayApprovalService;

    @Autowired
    private CustomerRefundCashApprovalService customerRefundCashApprovalService;

    @Autowired
    private AdvancesApprovalService advancesApprovalService;

    @Override
    public void synFeishuApprovalStatus() {
        List<QueryPendingApprovalVo> pendingApprovalList = synApprovalStatusMapper.queryPendingApproval();
        List<GetApprovalInstanceStatusReqVo> getApprovalList = new ArrayList<>();
        for (QueryPendingApprovalVo queryPendingApprovalVo : pendingApprovalList) {
            Long corporateId = queryPendingApprovalVo.getCorporateId();
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                GetApprovalInstanceStatusReqVo getApprovalInstanceStatusReqVo = new GetApprovalInstanceStatusReqVo();
                getApprovalInstanceStatusReqVo.setId(queryPendingApprovalVo.getId());
                getApprovalInstanceStatusReqVo.setApprovalCode(queryPendingApprovalVo.getApprovalCode());
                getApprovalInstanceStatusReqVo.setTenantAccessToken(tenantAccessToken);
                getApprovalInstanceStatusReqVo.setType(queryPendingApprovalVo.getType());
                getApprovalList.add(getApprovalInstanceStatusReqVo);
            }else{
                continue;
            }
        }
        if(CollectionUtils.isEmpty(getApprovalList)) {
            log.info("无需要同步的待审批数据");
            return;
        }

        GetApprovalStatusReqVo getApprovalStatusReqVo = new GetApprovalStatusReqVo();
        getApprovalStatusReqVo.setGetApprovalList(getApprovalList);
        Result<List<GetApprovalInstanceStatusRespVo>> getApprovalStatusResult = feishuApprovalFeignService.getApprovalInstanceStatus(getApprovalStatusReqVo);
        if (!getApprovalStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            log.info("调用批量获取飞书审批实例接口失败,code:{},message:{}",getApprovalStatusResult.getCode(),getApprovalStatusResult.getMsg());
            return;
        }
        List<GetApprovalInstanceStatusRespVo> getApprovalInstanceStatusList = getApprovalStatusResult.getData();
        if (!CollectionUtils.isEmpty(getApprovalInstanceStatusList)) {
            for (GetApprovalInstanceStatusRespVo respVo : getApprovalInstanceStatusList) {
                if (respVo.getFeishuAppravleStatus().equals("PENDING")) {
                    continue;
                } else {
                    switch (respVo.getType()) {
                        case "rebate_insert":
                            rebateInsertApprovalService.updateInsertRebateApproval(respVo.getApprovalCode(), convertApprovalStatus(respVo.getFeishuAppravleStatus()));
                        case "rebate_update":
                            rebateUpdateApprovalService.updateUpdateRebateApproval(respVo.getApprovalCode(), convertApprovalStatus(respVo.getFeishuAppravleStatus()));
                        case "advances_delay":
                            advancesDelayApprovalService.updateApprovalStatus(respVo.getApprovalCode(), convertApprovalStatus(respVo.getFeishuAppravleStatus()));
                        case "customer_refund_cash":
                            customerRefundCashApprovalService.updateApprovalStatus(respVo.getApprovalCode(), convertApprovalStatus(respVo.getFeishuAppravleStatus()));
                        case "advances":
                            advancesApprovalService.updateApprovalStatus(respVo.getApprovalCode(), convertApprovalStatus(respVo.getFeishuAppravleStatus()));
                        default:
                            return;
                    }
                }

            }
        }

    }
    public static String convertApprovalStatus(String status) {
        switch (status) {
            case "PENDING":
                return "PENDING_APPROVAL";
            case "REJECTED":
                return "REJECTED_APPROVAL";
            case "APPROVED":
                return "APPROVED_APPROVAL";
            case "CANCELED":
                return "CANCELED_APPROVAL";
            case "DELETED":
                return "DELETED_APPROVAL";
            case "OVERTIME_CLOSE":
                return "OVERTIME_CLOSE_APPROVAL";
            case "OVERTIME_RECOVER":
                return "OVERTIME_RECOVER_APPROVAL";
            default:
                return "";
        }
    }
}

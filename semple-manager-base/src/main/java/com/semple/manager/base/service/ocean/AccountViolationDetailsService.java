package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AccountViolationDetails;
import com.semple.manager.base.bean.ocean.RiskPromotionListRespVo;
import com.semple.manager.base.vo.req.QueryPointsAccountInfoReqVo;
import com.semple.manager.base.vo.resp.AccountViolationDetailCountRespVo;
import com.semple.manager.base.vo.resp.PointsAccountInfo;
import org.json.JSONObject;

import java.util.List;

public interface AccountViolationDetailsService extends IService<AccountViolationDetails> {
     /**
       * @author feilong
       * @date 2025/6/13 13:53
       * @description 同步数据围观账户明细
       */
    void syncAccountViolationDetails();

     /**
       * @author feilong
       * @date 2025/9/24 18:15
       * @description 积分风控详情页面
       */
    Page<AccountViolationDetails> findPage(Long corporateId, Integer pageIndex, Integer pageSize, Long  advertiserId, Integer illegalType,Integer status, Long eventId);

     /**
       * @author feilong
       * @date 2025/9/24 18:16
       * @description 积分风控列表页面
       */
    Page<PointsAccountInfo> queryPointsAccountInfo(QueryPointsAccountInfoReqVo reqVo);

    AccountViolationDetailCountRespVo getAccountViolationDetailCount(Long corporateId,Long advertiserId);

    Boolean disableMaterialStatus(Long corporateId,Long advertiserId, Long promotionId, Long materialId);
    Boolean deletedMaterialStatus(Long corporateId,Long advertiserId, Long promotionId, Long materialId);
    List<RiskPromotionListRespVo> getRiskPromotionList(Long corporateId,Long advertiserId, Long promotionId, Long materialId);
    // 违规积事件推送
    Boolean pushAccountViolationDetails(Long agentId, JSONObject accountViolationDetailsPushReqVo);
    // 积分处置事件推送
    Boolean pushScoreDisposal(Long agentId,JSONObject scoreDisposalPushReqVo);

    Boolean checkUnAppealViolation();

}

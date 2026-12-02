package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsRebateSecondInfo;
import com.semple.manager.base.vo.req.AddXhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.UpdateXhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondInfoRespVo;

import java.util.List;

/**
 * @ClassName XhsRebateSecondInfoService
 * @Author feilong
 * @Date 2026/4/28 12:05
 * @Description
 */
public interface XhsRebateSecondInfoService extends IService<XhsRebateSecondInfo> {
    Long update(UpdateXhsRebateSecondInfoReqVo updateXhsRebateSecondInfoReqVo);

    XhsRebateSecondInfo insert(AddXhsRebateSecondInfoReqVo addXhsRebateSecondInfoReqVo);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long agentId, String rePointId);

    Page<QueryXhsRebateSecondInfoRespVo> findPage(XhsRebateSecondInfoReqVo reqVo);

    List<QueryXhsRebateSecondInfoRespVo> findList(Long corporateId, Long agentId, String subAdvertiserIds);

    Boolean delete(Long id, String userId);

    Boolean updateEffectiveStatusById(Long id);

    List<QueryXhsRebateSecondInfoRespVo> queryBySubAdvertiserIds(Long agentId, String advertiserAcctInfoIds);

}

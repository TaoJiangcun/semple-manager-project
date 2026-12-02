package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsRebateInfo;
import com.semple.manager.base.vo.req.AddXhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.req.UpdateXhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月24日 14:35
 * @description
 */
public interface XhsRebateInfoService extends IService<XhsRebateInfo> {
    Long update(UpdateXhsRebateInfoReqVo updateXhsRebateInfoReqVo);

    XhsRebateInfo insert(AddXhsRebateInfoReqVo xhsRebateInfo);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long custId, String rePointId);

    Page<QueryXhsRebateInfoRespVo> findPage(XhsRebateInfoReqVo reqVo);

    List<QueryXhsRebateInfoRespVo> findList(Long corporateId, String custId, String subAdvertiserIds);

    Boolean delete(Long id, String userId);

    Boolean updateEffectiveStatusById(Long id);

    List<QueryXhsRebateInfoRespVo> queryBySubAdvertiserIds(String custId, String advertiserAcctInfoIds);

    Page<QueryHistoryRebateInfoRespVo> queryHistoryRebateInfo(QueryHistoryRebateInfoExportReqVo param);
}

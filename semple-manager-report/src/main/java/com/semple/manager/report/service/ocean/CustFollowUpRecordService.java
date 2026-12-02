package com.semple.manager.report.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.ocean.CustFollowUpDataTallyReqVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpDataAllRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpDataTallyRespVo;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/16 10:36
 * @description:
 */
public interface CustFollowUpRecordService {

    /**
     * 根据数据指标统计
     * @param param
     * @return
     */
    List<CustFollowUpDataTallyRespVo> dataTallyByIndicator(CustFollowUpDataTallyReqVo param);

    /**
     * 全部数据统计
     * @param param
     * @return
     */
    Page<CustFollowUpDataAllRespVo> dataTallyAll(CustFollowUpDataTallyReqVo param);
}

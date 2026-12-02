package com.semple.manager.out.service;

import com.semple.manager.base.vo.req.OceanConsumeReqVo;

public interface OceanConsumeReportService {

    /**
     * 根据广告账户id和账户类型id查询
     * @return
     */
    String queryByAcctIdAndAdvertiserIds(OceanConsumeReqVo oceanConsumeReqVo);

}
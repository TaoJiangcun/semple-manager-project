package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;

/**
 * @author zengzhewen
 * @date 2025/10/29 11:57
 * @description: 巨量二代订单详情
 */
public interface TransRecordOceanDetailSecondaryService {

    /**
     * 详情分页（导出用）
     * @param reqVo
     * @return
     */
    Page<QueryTransDetailRespVo> queryPage(SupplementOceanPageReqVo reqVo);
}

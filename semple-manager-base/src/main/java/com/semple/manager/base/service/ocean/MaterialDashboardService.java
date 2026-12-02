package com.semple.manager.base.service.ocean;

import com.semple.manager.base.vo.req.ocean.QueryMaterialDashboardFeishuReqVo;

import java.util.Map;

/**
 * @ClassName MaterialDashboardService
 * @Author feilong
 * @Date 2026/4/23 17:35
 * @Description 素材看板
 */
public interface MaterialDashboardService {
    Map<String, Object> tableMeta();
    Map<String, Object> pageAll(QueryMaterialDashboardFeishuReqVo reqVo);
}

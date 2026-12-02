package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.MaterialDashboardService;
import com.semple.manager.base.vo.req.ocean.QueryMaterialDashboardFeishuReqVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @ClassName MaterialDashboardController
 * @Author feilong
 * @Date 2026/4/29 10:17
 * @Description
 */
@RestController
@RequestMapping("/ocean/materialDashboard")
public class MaterialDashboardController {

    @Autowired
    private MaterialDashboardService materialDashboardService;

    @PostMapping("/tableMeta")
    public Map<String, Object> tableMeta() {
        return materialDashboardService.tableMeta();
    }
    @PostMapping("/pageAll")
    public Map<String, Object> pageAll(@RequestBody QueryMaterialDashboardFeishuReqVo reqVo) {
        return materialDashboardService.pageAll(reqVo);
    }
}

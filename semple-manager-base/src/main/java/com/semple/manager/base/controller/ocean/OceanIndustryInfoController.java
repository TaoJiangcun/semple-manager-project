package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.OceanIndustryInfoService;
import com.semple.manager.base.vo.req.AddOceanIndustryInfo;
import com.semple.manager.base.vo.resp.OceanIndustryInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className OceanIndustryInfoController
 * @date 2024/7/24
 * @description 获取行业分类
 */
@RestController
@RequestMapping("/oceanIndustryInfo")
public class OceanIndustryInfoController {
    @Autowired
    private OceanIndustryInfoService oceanIndustryInfoService;

    @GetMapping("/find/page")
    public Result<Page<OceanIndustryInfoRespVo>> findPage(
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "firstIndustryId", required = false) Long firstIndustryId) {
        return Result.success(oceanIndustryInfoService.findPage(pageIndex, pageSize, firstIndustryId));
    }

    @GetMapping("/find/all")
    public Result<List<Map<String, Object>>> findAll(@RequestParam(value = "firstIndustryId", required = false) Long firstIndustryId) {
        return Result.success(oceanIndustryInfoService.findAll(firstIndustryId));
    }

    @PostMapping
    public Result<String> insert(@RequestBody AddOceanIndustryInfo oceanIndustryInfo) {
        if (!oceanIndustryInfoService.insert(oceanIndustryInfo)) {
            return Result.error();
        }
        return Result.success();
    }

    @GetMapping("/refreshOceanIndustryInfo")
    public Result<String> refreshOceanIndustryInfo() {
        oceanIndustryInfoService.refreshOceanIndustryInfo();
        return Result.success();
    }
}

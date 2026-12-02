package com.semple.manager.base.controller.xhs;

import com.semple.manager.base.service.xhs.XhsIndustryInfoService;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author feilong
 * @date 2025年09月03日 9:28
 * @description 小红书行业分类
 */
@RestController
@RequestMapping("/xhs/xhsIndustryInfo")
public class XhsIndustryInfoController {
    @Autowired
    private XhsIndustryInfoService xhsIndustryInfoService;

    @GetMapping("/getIndustryInfoList")
    public Result<List<XhsIndustryInfoRespVo>> getIndustryInfoList(@RequestParam("taxonomylevel") Integer taxonomylevel) {
        return Result.success(xhsIndustryInfoService.getIndustryInfoList(taxonomylevel));
    }

    @GetMapping("/syncIndustryInfo")
    public Result<String> syncIndustryInfo() {
        xhsIndustryInfoService.syncIndustryInfo();
        return Result.success();
    }
}

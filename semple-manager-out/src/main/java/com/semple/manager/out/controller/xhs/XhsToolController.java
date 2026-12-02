package com.semple.manager.out.controller.xhs;

import com.semple.manager.out.service.xhs.XhsToolService;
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
 * @date 2025年09月02日 18:40
 * @description
 */
@RestController
@RequestMapping("/xhs/tool")
public class XhsToolController {
    @Autowired
    private XhsToolService xhsToolService;

    @GetMapping("getXhsIndustryInfos")
    private Result<List<XhsIndustryInfoRespVo>> getXhsIndustryInfos(@RequestParam(value = "token")String token,
                                                                    @RequestParam(value = "advertiserId") Long advertiserId) {
        return Result.success(xhsToolService.getXhsIndustryInfos(token, advertiserId));
    }

}

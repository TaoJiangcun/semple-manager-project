package com.semple.manager.out.controller;

import com.semple.manager.base.vo.req.OceanConsumeReqVo;
import com.semple.manager.out.service.OceanConsumeReportService;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author zengzhewen
 * @date 2025/6/17 18:18
 * @description: 巨量消耗
 */
@RestController
@RequestMapping("/ocean/consume")
@RequiredArgsConstructor
public class OceanConsumeReportController {

    @Autowired
    private OceanConsumeReportService oceanConsumeReportService;


    /**
     * 根据广告账户id和账户类型id查询
     * @return
     */
    @PostMapping("/queryByAcctIdAndAcctId")
    public Result<String> queryByAcctIdAndAcctId(@RequestBody OceanConsumeReqVo oceanConsumeReqVo) {
        String str = oceanConsumeReportService.queryByAcctIdAndAdvertiserIds(oceanConsumeReqVo);
        return Result.success(str);
    }
}

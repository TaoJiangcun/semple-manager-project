package com.semple.manager.report.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.ocean.CustFollowUpDataTallyReqVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpDataAllRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpDataTallyRespVo;
import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.service.ocean.impl.CustFollowUpRecordServiceImpl;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/16 10:32
 * @description: 商机管理统计
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/followup")
public class CustFollowUpRecordController {

    private final CustFollowUpRecordServiceImpl custFollowUpRecordService;

    /**
     * 数据指标统计
     * @param corporateId
     * @param param
     * @return
     */
    @PostMapping("/dataTallyByIndicator")
    @PreAuthorize(prems = "followup:dataTally")
    public Result<List<CustFollowUpDataTallyRespVo>> dataTallyByIndicator(@RequestHeader("corporateId") Long corporateId, @RequestBody CustFollowUpDataTallyReqVo param) {
        param.setCorporateId(corporateId);
        if (param.getQuotaType() == null || param.getDateType() == null) {
            return Result.error("参数不能为空");
        }
        return Result.success(custFollowUpRecordService.dataTallyByIndicator(param));
    }

    /**
     * 全部数据统计
     * @param corporateId
     * @param param
     * @return
     */
    @PostMapping("/dataTallyAll")
    @PreAuthorize(prems = "followup:dataTally")
    public Result<Page<CustFollowUpDataAllRespVo>> dataTallyAll(@RequestHeader("corporateId") Long corporateId, @RequestBody CustFollowUpDataTallyReqVo param) {
        param.setCorporateId(corporateId);
        return Result.success(custFollowUpRecordService.dataTallyAll(param));
    }

}

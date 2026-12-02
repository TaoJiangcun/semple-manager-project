package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportAdvSubjectConsumeVo;
import com.semple.manager.base.bean.vo.ExportAdvertiserAcctInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.AdvSubjectConsumeExportServiceImpl;
import com.semple.manager.base.service.ocean.AdvSubjectConsumeService;
import com.semple.manager.base.vo.req.QueryAdvAcctReqVo;
import com.semple.manager.base.vo.req.QueryAdvSubjectConsumeReqVo;
import com.semple.manager.base.vo.resp.AdvSubjectContractRespVo;
import com.semple.manager.base.vo.resp.AdvSujectConsumeRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.Map;


/***
 *  主体消耗
 */
@RestController
@RequestMapping("/adv/subject")
public class AdvSubjectConsumeController {



    @Autowired
    private AdvSubjectConsumeService advSubjectConsumeService;

    @Autowired
    private AdvSubjectConsumeExportServiceImpl advSubjectConsumeExportService;
    /***
     * 查询列表
     * @param reqVo
     * @return
     */
    @PostMapping("/queryList")
    @PreAuthorize(prems="adv:subject:queryList")
    public Result<Page<AdvSujectConsumeRespVo>> queryList(@RequestBody @Valid QueryAdvSubjectConsumeReqVo reqVo, @RequestHeader("corporateId") Long corporateId,@RequestHeader("userId") String userId){
        reqVo.setCorporateId(corporateId);
        reqVo.setUserId(userId);
        return Result.success(advSubjectConsumeService.queryList(reqVo));
    }


    /**
     * 导出主体消耗列表
     * @param reqVo
     * @return
     */
    @PostMapping("/export")
    @PreAuthorize(prems="adv:subject:export")
    public Result<Boolean> export(@RequestBody QueryAdvSubjectConsumeReqVo reqVo, @RequestHeader("userId") String userId, @RequestHeader("corporateId") Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(advSubjectConsumeExportService.executeExport(reqVo, ExportTypeEnum.ADV_SUBJECT_CONSUME, userId, ExportAdvSubjectConsumeVo.class, ExportSourceTypeEnum.OCEAN));
    }




    /**
     * 查询关联合同数
     * @param pageIndex
     * @param pageSize
     * @return
     */
    @GetMapping("/getAssconciaNum")
    public Result<Map<String,Long>> getAssconciaNum(@RequestParam("companyName") String companyName,
                                                          @RequestParam("startDate") String startDate,
                                                          @RequestParam("endDate") String endDate,
                                                          @RequestHeader Long corporateId){
        return Result.success(advSubjectConsumeService.getAssconciaNum(companyName,startDate,endDate, corporateId));
    }
}

/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.report.controller.xhs;

import com.semple.manager.base.vo.req.xhs.XhsReportDarkSpotDataReqVo;
import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.service.xhs.XhsReportDarkSpotAssessmentService;
import com.semple.manager.report.vo.XhsReportDarkSpotAssessmentRespVo;
import com.semple.manager.report.vo.XhsSubmitFileReqVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 小红书暗点考核报表 控制器
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/xhs/darkSpot")
public class XhsReportDarkSpotAssessmentController {

    private final XhsReportDarkSpotAssessmentService xhsReportDarkSpotAssessmentService;

    /**
     * 计算暗点考核数据
     * @param date 日期：yyyy-MM-dd
     */
    @GetMapping("/calculateData")
    public Result<Boolean> calculateData(@RequestParam String date) {
        CompletableFuture.runAsync(() -> xhsReportDarkSpotAssessmentService.calculateData(date));
        return Result.success(true);
    }

    /**
     * 获取最新数据列表
     * @return
     */
    @PreAuthorize(prems = "xhs:darkSpot:getData")
    @GetMapping("/getData")
    public Result<XhsReportDarkSpotAssessmentRespVo> getData(XhsReportDarkSpotDataReqVo param) {
        return Result.success(xhsReportDarkSpotAssessmentService.getData(param));
    }


    /**
     * 数据导入
     * @param param
     * @return
     */
    @PostMapping("/dataImport")
    public Result dataImport(@RequestBody XhsSubmitFileReqVo param) {
        boolean b = xhsReportDarkSpotAssessmentService.dataImport(param);
        if (b) {
            return Result.success();
        }
        return Result.error();
    }

    /**
     * 上传excel
     * @param file
     * @return
     */
    @PostMapping("/uploadExcel")
    public Result<String> importExcel(@RequestParam("file") MultipartFile file) {
        String fileName = xhsReportDarkSpotAssessmentService.uploadImportExcel(file);
        return Result.success(fileName);
    }

}

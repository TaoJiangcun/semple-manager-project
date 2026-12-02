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
package com.semple.manager.base.controller.xhs;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportXhsReportDarkSpotAssessmentVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsReportDarkSpotAssessmentExportServiceImpl;
import com.semple.manager.base.vo.req.xhs.XhsReportDarkSpotDataReqVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    private final XhsReportDarkSpotAssessmentExportServiceImpl xhsReportDarkSpotAssessmentExportService;

    /**
     * 记录导出
     * @param reqVo
     * @param userId
     * @return
     */
    @GetMapping("/export")
    @PreAuthorize(prems = "xhs:darkSpot:export")
    public Result<Boolean> exportData(XhsReportDarkSpotDataReqVo reqVo, @RequestHeader String userId) {
        return Result.success(xhsReportDarkSpotAssessmentExportService.executeExport(reqVo, ExportTypeEnum.DARK_SPOT_LIST, userId, ExportXhsReportDarkSpotAssessmentVo.class, ExportSourceTypeEnum.RED));
    }

}

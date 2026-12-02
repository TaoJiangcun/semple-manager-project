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
package com.semple.manager.report.service.xhs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.vo.req.xhs.XhsReportDarkSpotDataReqVo;
import com.semple.manager.report.bean.xhs.XhsReportDarkSpotAssessment;
import com.semple.manager.report.vo.XhsReportDarkSpotAssessmentRespVo;
import com.semple.manager.report.vo.XhsSubmitFileReqVo;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * 小红书暗点考核报表 服务类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
public interface XhsReportDarkSpotAssessmentService extends IService<XhsReportDarkSpotAssessment> {

    /**
     * 计算暗点考核数据
     * @param date 日期：yyyy-MM-dd
     */
    void calculateData(String date);

    /**
     * 获取最新数据列表
     * @return
     */
    XhsReportDarkSpotAssessmentRespVo getData(XhsReportDarkSpotDataReqVo param);

    /**
     * 数据导入
     * @param param
     * @return
     */
    boolean dataImport(XhsSubmitFileReqVo param);

    /**
     * 上传excel
     * @param multipartFile
     * @return
     */
    String uploadImportExcel(MultipartFile multipartFile);
	
}

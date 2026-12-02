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
package com.semple.manager.report.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.report.annotation.DataPermission;
import com.semple.manager.report.bean.xhs.XhsReportDarkSpotAssessment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 小红书暗点考核报表 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Mapper
public interface XhsReportDarkSpotAssessmentMapper extends BaseMapper<XhsReportDarkSpotAssessment> {

    /**
     * 获取最新日期数据
     * @return
     */
    String queryLastDate();

    /**
     * 暗点考核报表
     * @param dateStr
     * @return
     */
    @DataPermission
    List<XhsReportDarkSpotAssessment> listRecord(@Param("dateStr") String dateStr);

}

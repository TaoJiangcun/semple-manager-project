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
import com.semple.manager.base.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.report.bean.xhs.XhsReportIndustry;
import com.semple.manager.report.vo.XhsIndustryInfoTreeVo;
import com.semple.manager.report.vo.XhsReportIndustryReqVo;

import java.util.List;
import java.util.Map;

/**
 * 小红书报表-行业分类 服务类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
public interface XhsReportIndustryService extends IService<XhsReportIndustry> {

    /**
     * 新增/修改
     * @param param
     * @return
     */
    Boolean submit(XhsReportIndustry param);

    /**
     * 列表
     * @return
     */
    List<XhsReportIndustryReqVo> listRecord();

    /**
     * 获取小红书行业分类
     * @param industryIds
     * @return
     */
    Map<String, XhsIndustryInfoRespVo> queryIndustryInfos(List<String> industryIds);

    /**
     * 详情
     * @param id
     * @return
     */
    List<List<String>> detail(Long id);

    /**
     * 行业分类树
     * @param level
     * @return
     */
    List<XhsIndustryInfoTreeVo> tree(Integer level);
	
}

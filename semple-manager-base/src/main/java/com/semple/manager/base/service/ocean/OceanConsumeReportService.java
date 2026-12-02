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
package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.OceanConsumeReportReqVo;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.OceanConsumeReportStatisticsRespVo;

import java.util.List;

/**
 *  服务类
 *
 * @author zengzhewen
 * @since 2025-06-17
 */
public interface OceanConsumeReportService {

    /**
     * 同步数据
     * @param dayStr 日期（格式：yyyy-MM）
     */
    void syncData(String dayStr);

    /**
     * 轮巡同步近期消耗数据
     *
     * @return 实际触发同步的日期列表，日期格式为 yyyy-MM-dd
     */
    List<String> syncRecentData();

    /**
     * 同步前端指定日期列表的巨量消耗数据
     *
     * @param reqVo
     * @return 实际触发同步的日期列表
     */
    List<String> syncSelectedData(XhsConsumeReportUpdateReqVo reqVo);

    /**
     * 判断当前是否可以执行巨量消耗同步任务。
     *
     * @return true 表示没有任务处理中，false 表示已有任务处理中
     */
    Boolean checkSyncTaskAvailable();

    /**
     * 查询巨量消耗同步任务最新执行时间
     *
     * @return 最新执行时间，格式为 yyyy-MM-dd HH:mm:ss
     */
    String getLastSyncTime();

    /**
     * 分页
     * @param reqVo
     * @return
     */
    Page<OceanConsumeReportStatisticsRespVo> pageList(OceanConsumeReportReqVo reqVo);

    /**
     * 详情分页
     * @param reqVo
     * @return
     */
    Page<OceanConsumeReportStatisticsRespVo> detailList(OceanConsumeReportReqVo reqVo);

    /**
     * 金额统计
     * @param reqVo
     * @return
     */
    OceanConsumeReportStatisticsRespVo amountStatistics(OceanConsumeReportReqVo reqVo);


    /**
     * 查询客户对应广告账户，最早消耗日期
     * @param custId
     * @return
     */
    String queryMinBuildTimeByCust(String custId);

}

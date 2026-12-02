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
package com.semple.manager.report.mapper.ocean;

import com.semple.manager.base.vo.req.DataOverviewReqVo;
import com.semple.manager.base.vo.resp.OceanConsumeReportRespVo;
import com.semple.manager.base.vo.resp.SubjectCostRankRespVo;
import com.semple.manager.base.vo.resp.ocean.AdvertiserCostRespVo;
import com.semple.manager.report.annotation.DataPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

/**
 *  Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-06-17
 */
@Mapper
public interface OceanConsumeReportMapper {


    /**
     * 查询统计的数据
     * @param tableNames
     * @param param
     * @return
     */
    List<OceanConsumeReportRespVo> queryConsumeReportList(@Param("tableNames") List<String> tableNames, @Param("param") DataOverviewReqVo param, @Param("startDay") String startDay, @Param("endDay") String endDay);

    /**
     * 消耗排名前20
     * @param tableNames
     * @param param
     * @param groupType 分组类型 1:按主体分组  2:按账户分组
     * @return
     */
    List<SubjectCostRankRespVo> queryCostRank(@Param("tableNames") List<String> tableNames, @Param("param") DataOverviewReqVo param, @Param("groupType") Integer groupType);

    /**
     * 做数据权限用
     * @return
     */
    @DataPermission
    List<Long> agentList();




    /**
     * 判断表是否存在
     * @param tableName
     * @return
     */
    @Select("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = #{tableName}")
    int checkTableExists(@Param("tableName") String tableName);

    /**
     * 建表
     * @param createTableSql
     */
    @Update("${sql}") // 注意这里使用 ${} 直接拼接 SQL
    void createTable(@Param("sql") String createTableSql);

    /**
     * 查询广告对应消耗
     * @param advertiserIds
     * @param corporateId
     * @param start
     * @param end
     * @return
     */
    List<AdvertiserCostRespVo> queryAdvertiserCostAmount(@Param("advertiserIds") List<Long> advertiserIds, @Param("corporateId") Long corporateId, @Param("start") String start, @Param("end") String end);
}

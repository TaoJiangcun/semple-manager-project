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
package com.semple.manager.base.mapper.ocean;

import com.semple.manager.base.bean.ocean.OceanConsumeReport;
import com.semple.manager.base.vo.req.OceanConsumeReportReqVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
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
     * 批量插入
     * @param list
     * @param tableName
     */
    void batchInsert(@Param("list") List<OceanConsumeReport> list, @Param("tableName") String tableName);

    /**
     * 汇总动态表指定日期的非赠款消耗金额
     *
     * @param tableName 动态表名
     * @param dayStr 日期，格式为 yyyy-MM-dd
     * @return 非赠款消耗总金额；无数据时返回 0
     */
    BigDecimal sumNoGrantCostByDay(@Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 物理删除动态表指定日期的消耗明细
     *
     * @param tableName 动态表名
     * @param dayStr 日期，格式为 yyyy-MM-dd
     * @return 删除行数
     */
    int deleteByDay(@Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 查询动态表中指定日期最大的创建时间，用于近期轮巡同步过滤。
     *
     * @param tableName 动态表名
     * @param dayStr 日期，格式为 yyyy-MM-dd
     * @return 任意一条记录的创建时间；为空表示当天无消耗记录
     */
    Date queryAnyCreateTimeByDay(@Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 分页前置查询，查询全部广告账户id
     * @param tableNames
     * @param reqVo
     * @return
     */
    List<Long> queryAdvertiserIds(@Param("tableNames") List<String> tableNames, @Param("param") OceanConsumeReportReqVo reqVo);

    /**
     * 分页查询步骤-查询记录id
     * @param tableNames 动态表名列表
     * @param advertiserIds 广告账户id列表
     * @param startDay 开始日期
     * @param endDay 结束日期
     * @return
     */
    List<OceanConsumeReport> queryRecords(@Param("tableNames") List<String> tableNames, @Param("advertiserIds") List<Long> advertiserIds, @Param("startDay") String startDay, @Param("endDay") String endDay, @Param("corporateId") Long corporateId);

    /**
     * 明细前置查询，统计总分页条数
     * @param tableNames
     * @param reqVo
     * @return
     */
    List<String> queryDates(@Param("tableNames") List<String> tableNames, @Param("param") OceanConsumeReportReqVo reqVo);

    /**
     * 金额统计
     * @param tableNames
     * @param reqVo
     * @return
     */
    List<OceanConsumeReport> amountStatistics(@Param("tableNames") List<String> tableNames, @Param("param") OceanConsumeReportReqVo reqVo);

    /**
     * 根据id查找
     * @param ids
     * @return
     */
    List<OceanConsumeReport> queryByIds(@Param("tableName") String tableName, @Param("ids") List<Long> ids);


    /**
     * 查询广告账户最早有消耗的日期
     * @param advertiserIds
     * @return
     */
    String queryMinBuildTimeByCust(@Param("advertiserIds") List<Long> advertiserIds, @Param("tableName") String tableName);
}

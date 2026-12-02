package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.xhs.XhsConsumeReport;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportReqVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface XhsConsumeReportMapper extends BaseMapper<XhsConsumeReport> {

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
    void batchInsert(@Param("list") List<XhsConsumeReport> list, @Param("tableName") String tableName);


    /**
     * 分页前置查询，统计总分页条数
     * @param tableNames
     * @param reqVo
     * @return
     */
    List<String> querySubAdvertiserIds(@Param("tableNames") List<String> tableNames, @Param("param") XhsConsumeReportReqVo reqVo);

    List<XhsConsumeReport> queryRecords(@Param("tableNames") List<String> tableNames, @Param("subAdvertiserIds") List<String> subAdvertiserIds, @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 根据id查找
     * @param ids
     * @return
     */
    List<XhsConsumeReport> queryByIds(@Param("tableName") String tableName, @Param("ids") List<Long> ids);

    /**
     * 金额统计
     * @param tableNames
     * @param reqVo
     * @return
     */
    List<XhsConsumeReport> amountStatistics(@Param("tableNames") List<String> tableNames, @Param("param") XhsConsumeReportReqVo reqVo);

    /**
     * 明细前置查询，统计总分页条数
     * @param tableNames
     * @param reqVo
     * @return
     */
    List<String> queryDates(@Param("tableNames") List<String> tableNames, @Param("param") XhsConsumeReportReqVo reqVo);


    /**
     * 广告组金额统计
     * @param openSubjects
     * @param tableNames
     * @return
     */
    List<XhsConsumeReport> getSumFee(@Param("openSubjects") List<String> openSubjects, @Param("tableNames") List<String> tableNames, @Param("startDay") String startDay, @Param("endDay") String endDay);


}

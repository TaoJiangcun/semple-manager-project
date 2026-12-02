package com.semple.manager.report.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.ocean.AdvertiserCostRespVo;
import com.semple.manager.report.bean.xhs.XhsConsumeReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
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

    void updateById(@Param("xhsConsumeReport") XhsConsumeReport xhsConsumeReport, @Param("tableName") String tableName);

    /**
     * 物理删除指定公司指定日期的小红书消耗动态表数据。
     *
     * @param corporateId 公司ID
     * @param tableName 动态表名
     * @param dayStr 日期，格式 yyyy-MM-dd
     * @return 删除行数
     */
    int deleteByCorporateAndDay(@Param("corporateId") Long corporateId, @Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 物理删除指定日期的小红书消耗动态表数据。
     *
     * @param tableName 动态表名
     * @param dayStr 日期，格式 yyyy-MM-dd
     * @return 删除行数
     */
    int deleteByDay(@Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 查询动态表中指定日期最大的创建时间，用于近期轮巡同步过滤。
     *
     * @param tableName 动态表名
     * @param dayStr 日期，格式 yyyy-MM-dd
     * @return 最大创建时间，查不到时返回 null
     */
    Date getMaxCreateTimeByDay(@Param("tableName") String tableName, @Param("dayStr") String dayStr);

     /**
       * @author feilong
       * @date 2025/9/12 18:05
      * @param tableName
       * @description 统计每日消耗
       */
    BigDecimal sumDailyConsume(@Param("corporateId")Long corporateId, @Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 统计指定日期所有公司的小红书消耗总额，用于任务维度重建判断。
     *
     * @param tableName 动态表名
     * @param dayStr 日期，格式 yyyy-MM-dd
     * @return 指定日期总消耗
     */
    BigDecimal sumDailyConsumeByDay(@Param("tableName") String tableName, @Param("dayStr") String dayStr);

     /**
       * @author feilong
       * @date 2025/9/15 14:46
      * @param tableName
      * @param dayStr
      * @return int 统计每日消耗主体数
       * @description
       */
    Integer countCustomersSub(@Param("corporateId")Long corporateId,@Param("tableName") String tableName, @Param("dayStr") String dayStr);

     /**
       * @author feilong
       * @date 2025/9/15 14:48
      * @param tableName
      * @param dayStr
      * @return int
       * @description 统计每日3k以上消耗主体数
       */
    Integer countCustomer3kSub(@Param("corporateId")Long corporateId,@Param("tableName") String tableName, @Param("dayStr") String dayStr);

    Integer countCustomer1WSub(@Param("corporateId")Long corporateId,@Param("tableName") String tableName, @Param("dayStr") String dayStr);


    List<XhsConsumeReport> getConsumeReport(@Param("corporateId")Long corporateId,@Param("tableName") String tableName, @Param("dayStr") String dayStr);

    /**
     * 广告账户对应消耗
     * @param advertiserIds
     * @param corporateId
     * @param start
     * @param end
     * @return
     */
    List<AdvertiserCostRespVo> queryAdvertiserCostAmount(@Param("tableNames") List<String> tableNames, @Param("advertiserIds") List<String> advertiserIds, @Param("corporateId") Long corporateId, @Param("start") String start, @Param("end") String end);

}

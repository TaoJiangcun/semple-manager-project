package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.OceanConsumeHistory;
import com.semple.manager.base.bean.vo.GetSubjectCustVo;
import com.semple.manager.base.vo.req.QueryAdvSubjectConsumeReqVo;
import com.semple.manager.base.vo.resp.AdvSujectConsumeRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface OceanConsumeHistoryMapper extends BaseMapper<OceanConsumeHistory> {
    Boolean syncData(@Param("tableName") String tableName,@Param("dayStr") String dayStr);

    /**
     * 物理删除历史消耗表指定日期的聚合数据
     *
     * @param dayStr 日期，格式为 yyyy-MM-dd
     * @return 删除行数
     */
    int deleteByDay(@Param("dayStr") String dayStr);

    BigDecimal getYesterdayConsumeCount(@Param("advertiserId") Long advertiserId, @Param("agentId") Long agentId);
    BigDecimal get30DaysConsumeCount(@Param("advertiserId") Long advertiserId, @Param("agentId") Long agentId);

    /**
     * 查询广告账户最早有消耗的日期
     * @param advertiserIds
     * @return
     */
    String queryMinBuildTimeByCust(@Param("advertiserIds") List<Long> advertiserIds);



    List<AdvSujectConsumeRespVo> queryAdvSujectConsume(QueryAdvSubjectConsumeReqVo reqVo);

    /**
     * 主体消耗分页查询：在 SQL 层完成消耗聚合、合同数、打款率和筛选，避免 Java 全量计算后再分页。
     */
    Page<AdvSujectConsumeRespVo> queryAdvSubjectConsumePage(Page<AdvSujectConsumeRespVo> page,
                                                            @Param("reqVo") QueryAdvSubjectConsumeReqVo reqVo,
                                                            @Param("dataScope") Integer dataScope,
                                                            @Param("userIdList") List<String> userIdList);



    List<GetSubjectCustVo> getSubjectCust(@Param("list") List<Long> list, @Param("corporateId") Long corporateId);

    List<OceanConsumeHistory> queryByAdvertiserIdAndCorporateIdAndAgentIdAndCorporateIdAndDate(@Param("dateType")Integer dateType,
                                                                                               @Param("year") Integer year,
                                                                                               @Param("quarter") Integer quarter,
                                                                                               @Param("startDate") String startDate,
                                                                                               @Param("endDate") String endDate,
                                                                                               @Param("advertiserId") Long advertiserId,
                                                                                               @Param("corporateId")Long corporateId,
                                                                                               @Param("agentId")Long agentId);
}

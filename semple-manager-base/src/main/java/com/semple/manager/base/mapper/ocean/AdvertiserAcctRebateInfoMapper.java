package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AdvertiserAcctRebateInfo;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AdvertiserAcctRebateInfoMapper extends BaseMapper<AdvertiserAcctRebateInfo> {

    Page<QueryHistoryRebateInfoRespVo> queryHistoryRebateInfo(Page<?> page, @Param("param") QueryHistoryRebateInfoExportReqVo param);

    /**
     * @Param dateType
     * @Param year
     * @Param quarter
     * @Param startDate
     * @Param endDate
     * @Param advertiserId
     * @Param corporateId
     * @Param agentId
     * @Return java.util.List<com.semple.manager.base.bean.ocean.AdvertiserAcctRebateInfo>
     * @Author feilong
     * @Date 2026/4/28 16:06
     * @Description 查询指定广告账户指定时间每一天的返点信息
     */
    List<AdvertiserAcctRebateInfo> queryHistoryRebateInfoByCorporateIdAndAgentIdAndAdvertiserId(
            @Param("dateType")Integer dateType,
            @Param("year") Integer year,
            @Param("quarter") Integer quarter,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("custId") String custId,
            @Param("advertiserId") Long advertiserId,
            @Param("agentId")Long agentId
    );
}

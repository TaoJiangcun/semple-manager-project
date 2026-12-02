package com.semple.manager.report.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.report.bean.ocean.AdvertiserAcctRebateInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface AdvertiserAcctRebateInfoMapper extends BaseMapper<AdvertiserAcctRebateInfo> {

    /**
     * 历史返点列表
     * @param advertiserIds
     * @param startTime
     * @param endTime
     * @return
     */
    List<AdvertiserAcctRebateInfo> listRecord(@Param("advertiserIds") List<Long> advertiserIds,@Param("startTime") String startTime,@Param("endTime") String endTime, @Param("corporateId") Long corporateId);

    /**
     * 查询广告账户id
     * @param advertiserIds
     * @return
     */
    List<String> queryAdvertiserIds(@Param("advertiserIds") List<Long> advertiserIds, @Param("corporateId") Long corporateId);

}

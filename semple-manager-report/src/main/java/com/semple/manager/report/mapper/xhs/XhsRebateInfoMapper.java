package com.semple.manager.report.mapper.xhs;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.report.bean.xhs.XhsRebateInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


public interface XhsRebateInfoMapper extends BaseMapper<XhsRebateInfo> {
    List<XhsRebateInfo> getRebateInfo(@Param("corporateId") Long corporateId,@Param("subAdvertiserId") String subAdvertiserId,@Param("startTime")Date startTime, @Param("endTime")Date endTime);
}

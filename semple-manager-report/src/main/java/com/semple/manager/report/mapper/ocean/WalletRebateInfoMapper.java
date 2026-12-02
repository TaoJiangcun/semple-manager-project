package com.semple.manager.report.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.report.bean.ocean.WalletRebateInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface WalletRebateInfoMapper extends BaseMapper<WalletRebateInfo> {

    /**
     * 历史返点列表
     * @param walletIds
     * @param startTime
     * @param endTime
     * @return
     */
    List<WalletRebateInfo> listRecord(@Param("walletIds") List<Long> walletIds, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("corporateId") Long corporateId);

}

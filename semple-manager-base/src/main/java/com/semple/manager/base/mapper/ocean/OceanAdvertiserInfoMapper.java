package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.OceanAdvertiserInfo;
import com.semple.manager.base.vo.resp.QueryOceanAdvertiserInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OceanAdvertiserInfoMapper extends BaseMapper<OceanAdvertiserInfo> {
    Page<QueryOceanAdvertiserInfoRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId, @Param("walletId")Long walletId, @Param("walletIds") List<Long> walletIds);
}

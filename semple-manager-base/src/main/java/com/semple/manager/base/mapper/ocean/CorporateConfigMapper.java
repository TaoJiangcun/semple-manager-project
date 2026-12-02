package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.ocean.CorporateConfig;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import org.apache.ibatis.annotations.Param;


public interface CorporateConfigMapper extends BaseMapper<CorporateConfig> {
    CorporateConfigRespVo findJoinOne(@Param(Constants.WRAPPER) Wrapper<CorporateConfig> wrapper);
}

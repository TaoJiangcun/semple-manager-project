package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.xhs.XhsIndustryInfo;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhsIndustryInfoMapper extends BaseMapper<XhsIndustryInfo> {
    List<XhsIndustryInfoRespVo> getIndustryInfoList(@Param("taxonomylevel") Integer taxonomylevel);
}

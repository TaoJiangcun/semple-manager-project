package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.OceanIndustryInfo;
import com.semple.manager.base.vo.resp.OceanIndustryInfoRespVo;
import com.semple.manager.base.vo.resp.QueryOceanIndustryInfoFirstIndustryCount;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface OceanIndustryInfoMapper
 * @date 2024/7/24
 * @description 巨量行业信息
 */
public interface OceanIndustryInfoMapper extends BaseMapper<OceanIndustryInfo> {


    List<OceanIndustryInfoRespVo> selectOceanIndustryInfoRespVoList(@Param(Constants.WRAPPER) Wrapper<OceanIndustryInfo> queryWrapper);

    @Select("SELECT * FROM semple_manager.ocean_industry_info ${ew.customSqlSegment}")
    List<OceanIndustryInfo> selectList(IPage<OceanIndustryInfo> page, @Param("ew") Wrapper<OceanIndustryInfo> queryWrapper);

    IPage<OceanIndustryInfoRespVo> selectOceanIndustryInfoRespVoPage(Page<OceanIndustryInfoRespVo> page, @Param("ew") Wrapper<OceanIndustryInfo> queryWrapper);

    /**
     * 分组统计以及行业下二级行业的数量
     * @return
     */
    List<QueryOceanIndustryInfoFirstIndustryCount> findGroupByFirstIndustryIdCount();
    /***
     * 根据名称和类型code查询
     * @author aofaming
     * @date 2024/8/16 13:59
       * @param industryName 
        * @param acctClassTypeCode
       * @return OceanIndustryInfo 
     */
    OceanIndustryInfo queryIndustryInfo(@Param("industryName") String industryName,@Param("pid") Long pid);
}

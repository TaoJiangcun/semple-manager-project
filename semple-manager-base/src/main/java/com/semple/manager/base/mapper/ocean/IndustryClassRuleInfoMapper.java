package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.IndustryClassRuleInfo;
import com.semple.manager.base.vo.resp.QueryDistributionModeSelectRespVo;
import com.semple.manager.base.vo.resp.QueryIndustryClassRuleInfoListRespVo;
import com.semple.manager.base.vo.resp.QueryIndustryInfoRespVo;
import com.semple.manager.base.vo.resp.QueryIndustryTotalInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface IndustryClassRuleInfoMapper
 * @date 2024/7/26
 * @description 行业分类规则信息Mapper
 */
public interface IndustryClassRuleInfoMapper extends BaseMapper<IndustryClassRuleInfo> {
    Long findCount(@Param(Constants.WRAPPER) Wrapper<IndustryClassRuleInfo> wrapper);

    IPage<QueryDistributionModeSelectRespVo> findGroupByDistributionModeIdPage(Page<QueryDistributionModeSelectRespVo> page,@Param("industryClassId")Long industryClassId);
    List<QueryIndustryInfoRespVo> findGroupByFirstIndustryId(@Param("industryClassId")Long industryClassId, @Param("distributionModeId")Long distributionModeId);
    List<QueryIndustryInfoRespVo> findGroupBySecondIndustryId(@Param("industryClassId")Long industryClassId,@Param("distributionModeId")Long distributionModeId,@Param("firstIndustryId")Long firstIndustryId);
    List<QueryIndustryClassRuleInfoListRespVo> findInEffective(@Param("acctTypeId") Long acctTypeId,
                                                               @Param("firstIndustryId") Long firstIndustryId,
                                                               @Param("secondIndustryId") Long secondIndustryId,
                                                               @Param("distributionModeId") Long distributionModeId);

    /**
     * 查询行业分类id+名称 （分组过滤）
     * @param acctTypeId
     * @param firstIndustryId
     * @param secondIndustryId
     * @param distributionModeId
     * @return
     */
    QueryIndustryClassRuleInfoListRespVo findInEffectiveGroupByClassId(@Param("acctTypeId") Long acctTypeId,
                                                               @Param("firstIndustryId") Long firstIndustryId,
                                                               @Param("secondIndustryId") Long secondIndustryId,
                                                               @Param("distributionModeId") Long distributionModeId);


    /**
     * 查询全部行业分类信息
     * @return
     */
    List<QueryIndustryTotalInfoRespVo> queryIndustryTotalInfo();

    int batchInsert(@Param("list")List<IndustryClassRuleInfo> list);

}

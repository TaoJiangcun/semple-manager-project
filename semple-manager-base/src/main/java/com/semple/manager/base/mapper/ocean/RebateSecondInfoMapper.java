package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.bean.ocean.RebateSecondInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName RebateSecondInfoMapper
 * @Author feilong
 * @Date 2026/4/28 11:07
 * @Description
 */
public interface RebateSecondInfoMapper extends BaseMapper<RebateSecondInfo> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<RebateSecondInfoRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId, @Param("agentId") Long agentId,
                                          @Param("id") String id,@Param("effectiveStatus") String effectiveStatus);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("corporateId") Long corporateId, @Param("agentId") Long agentId, @Param("id") Long id);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<RebateSecondInfoRespVo> findUpdateRebate(@Param("corporateId") Long corporateId, @Param("agentId") Long agentId,
                                                  @Param("acctTypeId") Long acctTypeId, @Param("acctTypeRuleId") Long acctTypeRuleId,
                                                  @Param("industryClassId") Long industryClassId, @Param("systemTagId") Long systemTagId,
                                                  @Param("publicPolicy") BigDecimal publicPolicy, @Param("publicPolicyWhere") String publicPolicyWhere,
                                                  @Param("privatePolicy") BigDecimal privatePolicy, @Param("privatePolicyWhere") String privatePolicyWhere,
                                                  @Param("id") String id);


    List<RebateSecondInfoRespVo> findList(@Param("ids") List<Long> ids);

}

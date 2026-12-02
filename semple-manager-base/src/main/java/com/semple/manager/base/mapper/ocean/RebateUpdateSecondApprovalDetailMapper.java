package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.ocean.RebateUpdateApprovalDetail;
import com.semple.manager.base.bean.ocean.RebateUpdateSecondApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName RebateUpdateSecondApprovalDetailMapper
 * @Author feilong
 * @Date 2026/4/28 11:29
 * @Description
 */
public interface RebateUpdateSecondApprovalDetailMapper extends BaseMapper<RebateUpdateSecondApprovalDetail> {

    Long findCount(@Param("agentId")Long agentId, @Param("acctTypeId")Long acctTypeId,
                   @Param("acctTypeRuleId")Long acctTypeRuleId,@Param("industryTypeId") Long industryTypeId,
                   @Param("systemTagId")Long systemTagId);
}

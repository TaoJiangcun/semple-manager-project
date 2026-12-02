package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.ocean.RebateInsertApprovalDetail;
import com.semple.manager.base.bean.ocean.RebateInsertSecondApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName RebateInsertSecondApprovalDetailMapper
 * @Author feilong
 * @Date 2026/4/28 11:27
 * @Description
 */
public interface RebateInsertSecondApprovalDetailMapper extends BaseMapper<RebateInsertSecondApprovalDetail> {
    /** 仅用于新增审批的第一处校验，排除返点已删除的已通过审批。 */
    Long findCountExcludingDeletedRebate(@Param("agentId") Long agentId, @Param("acctTypeId") Long acctTypeId,
                                        @Param("acctTypeRuleId") Long acctTypeRuleId, @Param("industryTypeId") Long industryTypeId,
                                        @Param("systemTagId") Long systemTagId);

    Long findCount(@Param("agentId")Long agentId, @Param("acctTypeId")Long acctTypeId,
                   @Param("acctTypeRuleId")Long acctTypeRuleId,@Param("industryTypeId") Long industryTypeId,
                   @Param("systemTagId")Long systemTagId);
}

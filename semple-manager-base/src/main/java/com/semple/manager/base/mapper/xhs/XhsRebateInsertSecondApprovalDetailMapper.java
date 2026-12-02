package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.xhs.XhsRebateInsertSecondApprovalDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName XhsRebateInsertSecondApprovalDetailMapper
 * @Author feilong
 * @Date 2026/4/28 11:55
 * @Description
 */
public interface XhsRebateInsertSecondApprovalDetailMapper extends BaseMapper<XhsRebateInsertSecondApprovalDetail> {

    List<String> findInPendingApprovalByAdvertiserAcctInfoIds(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds,
                                                              @Param("corporateId") Long corporateId,
                                                              @Param("agentId") Long agentId);


    List<String> findLinkedSubAdvertiserIds(@Param("rebateInsertApprovalId") Long rebateInsertApprovalId);
}

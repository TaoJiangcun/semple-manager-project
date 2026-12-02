package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.xhs.XhsRebateInsertApprovalDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhsRebateInsertApprovalDetailMapper extends BaseMapper<XhsRebateInsertApprovalDetail> {

     /**
       * @author feilong
       * @date 2025/3/21 15:50
       * @param subAdvertiserIds
      * @param corporateId
       * @return List<String> 待审批的子账户
       * @description
       */
    List<String> findInPendingApprovalByAdvertiserAcctInfoIds(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds,
                                                              @Param("corporateId") Long corporateId);

    List<String> findLinkedSubAdvertiserIds(@Param("rebateInsertApprovalId") Long rebateInsertApprovalId);

    /**
     * 查询有效的广告账户返点审批记录
     * @param advertiserAcctInfoId
     * @param approvalStatusCodes
     * @return
     */
    Long queryCountByEffectiveStatusAndAcctId(@Param("advertiserAcctInfoId") Long advertiserAcctInfoId, @Param("approvalStatusCodes") List<String> approvalStatusCodes);
}

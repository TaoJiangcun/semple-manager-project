package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.xhs.XhsRebateUpdateApprovalDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface XhsRebateUpdateApprovalDetailMapper extends BaseMapper<XhsRebateUpdateApprovalDetail> {

    /**
     * @author feilong
     * @date 2025/3/21 15:50
     * @param advertiserAcctInfoIds 广告账户信息记录ids
     * @return List<String> 待审批的子账户
     * @description
     */
    List<String> findInPendingApprovalByAdvertiserAcctInfoIds(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);

    /**
     * 查询有效的广告账户返点审批记录
     * @param advertiserAcctInfoId
     * @param approvalStatusCodes
     * @return
     */
    Long queryCountByEffectiveStatusAndAcctId(@Param("advertiserAcctInfoId") Long advertiserAcctInfoId, @Param("approvalStatusCodes") List<String> approvalStatusCodes);
}

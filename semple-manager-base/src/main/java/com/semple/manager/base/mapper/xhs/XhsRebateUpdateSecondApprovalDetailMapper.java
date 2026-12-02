package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.xhs.XhsRebateUpdateSecondApprovalDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName XhsRebateUpdateSecondApprovalDetailMapper
 * @Author feilong
 * @Date 2026/4/28 11:57
 * @Description
 */
public interface XhsRebateUpdateSecondApprovalDetailMapper extends BaseMapper<XhsRebateUpdateSecondApprovalDetail> {
    /**
     * @author feilong
     * @date 2025/3/21 15:50
     * @param advertiserAcctInfoIds 广告账户信息记录ids
     * @return List<String> 待审批的子账户
     * @description
     */
    List<String> findInPendingApprovalByAdvertiserAcctInfoIds(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);

}

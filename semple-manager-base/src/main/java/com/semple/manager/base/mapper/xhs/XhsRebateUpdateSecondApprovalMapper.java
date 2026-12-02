package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsRebateUpdateSecondApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondUpdateApprovalRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateUpdateApprovalRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName XhsRebateUpdateSecondApprovalMapper
 * @Author feilong
 * @Date 2026/4/28 11:56
 * @Description
 */
public interface XhsRebateUpdateSecondApprovalMapper extends BaseMapper<XhsRebateUpdateSecondApproval> {

    // 根据审批id获取关联的广告账户子账户ID
    List<String> findLinkedSubAdvertiserIds(@Param("rebateUpdateApprovalId") Long rebateUpdateApprovalId);


    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryXhsRebateSecondUpdateApprovalRespVo> findPage(Page<QueryXhsRebateUpdateApprovalRespVo> page,
                                                            @Param("corporateId") Long corporateId,
                                                            @Param("approvalStatusCode") String approvalStatusCode,
                                                            @Param("subAdvertiserId") String subAdvertiserId,
                                                            @Param("agentId") Long agentId);
}

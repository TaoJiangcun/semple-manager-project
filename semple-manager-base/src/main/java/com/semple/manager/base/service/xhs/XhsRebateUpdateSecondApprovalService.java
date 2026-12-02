package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsRebateUpdateSecondApproval;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateSecondUpdateApproval;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateSecondUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateUpdateApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondUpdateApprovalRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateUpdateApprovalRespVo;

import java.util.List;
import java.util.Map;

/**
 * @ClassName XhsRebateUpdateSecondApprovalService
 * @Author feilong
 * @Date 2026/4/28 12:06
 * @Description
 */
public interface XhsRebateUpdateSecondApprovalService extends IService<XhsRebateUpdateSecondApproval> {
    Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateSecondUpdateApproval submitXhsRebateSecondUpdateApproval);

    List<String> findLinkedSubAdvertiserIds(Long id);

    Page<QueryXhsRebateSecondUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, Long agentId);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Map<String, List<String>> checkApproval(Long corporateId, String userId, CheckXhsRebateSecondUpdateApproval checkXhsRebateSecondUpdateApproval);

}

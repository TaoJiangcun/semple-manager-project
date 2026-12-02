package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsRebateUpdateApproval;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateUpdateApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateUpdateApprovalRespVo;

import java.util.List;
import java.util.Map;

public interface XhsRebateUpdateApprovalService extends IService<XhsRebateUpdateApproval> {
    Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateUpdateApproval submitXhsRebateUpdateApproval);

    List<String> findLinkedSubAdvertiserIds(Long id);

    Page<QueryXhsRebateUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, String custId);

    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    Map<String, List<String>> checkApproval(Long corporateId, String userId, CheckXhsRebateUpdateApproval checkoutUpdateApproval);
}
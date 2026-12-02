package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsRebateInsertApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertApprovalRespVo;

import java.util.List;
import java.util.Map;

public interface XhsRebateInsertApprovalService extends IService<XhsRebateInsertApproval> {
    Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateInsertApproval submitXhsRebateApproval);

    List<String> findLinkedSubAdvertiserIds(Long id);

    Page<QueryXhsRebateInsertApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, String custId);

    Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus);
}
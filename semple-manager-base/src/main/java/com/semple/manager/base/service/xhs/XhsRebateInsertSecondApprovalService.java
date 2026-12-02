package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsRebateInsertSecondApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertSecondApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertApprovalRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertSecondApprovalRespVo;

import java.util.List;
import java.util.Map;

/**
 * @ClassName XhsRebateInsertSecondApprovalService
 * @Author feilong
 * @Date 2026/4/28 12:00
 * @Description
 */
public interface XhsRebateInsertSecondApprovalService extends IService<XhsRebateInsertSecondApproval> {

    Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateInsertSecondApproval submitXhsRebateInsertSecondApproval);

    List<String> findLinkedSubAdvertiserIds(Long id);

    Page<QueryXhsRebateInsertSecondApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, Long agentId);

    Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus);
}

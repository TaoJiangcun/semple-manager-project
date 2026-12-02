package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateInsertApproval;
import com.semple.manager.base.vo.req.AddRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateApprovalService
 * @date 2024/8/16
 * @description 返点审批服务
 */
public interface RebateInsertApprovalService extends IService<RebateInsertApproval> {

    Boolean updateInsertRebateApproval(String approval_code, String approval_status);

    /**
     *
     * @param corporateId
     * @param addRebateApprovalReqVo
     * @return
     * @description 新增返点审批
     */
    Boolean addRebateApproval(Long corporateId, AddRebateApprovalReqVo addRebateApprovalReqVo);

    Page<QueryAddRebateApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode,Long custId);
}

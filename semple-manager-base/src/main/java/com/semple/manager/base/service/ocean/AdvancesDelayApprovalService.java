package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvancesDelayApproval;
import com.semple.manager.base.vo.req.AddAdvancesDelayApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAdvancesDelayApprovalRespVo;

/**
 * @author longfei
 * @classname AdvancesDelayApprovalService
 * @date 2024-10-15 11:53
 * @description 垫款延期申请服务
 */
public interface AdvancesDelayApprovalService extends IService<AdvancesDelayApproval> {
    /**
     * @param addAdvancesDelayApprovalReqVo 延时审批参数
     * @param corporateId 公司id
     * @param createBy  创建人
     * @author longfei
     * @date 2024-10-15 16:48:45
     * @description  提交延时垫款审批
     */
    Boolean submitApproval(AddAdvancesDelayApprovalReqVo addAdvancesDelayApprovalReqVo, Long corporateId, String createBy);

    /**
     * @param approvalCode 审批编号
     * @param approvalStatus 审批状态
     * @author longfei
     * @date 2024-10-15 16:49:47
     * @description  飞书延时垫款审批回调
     */
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    /**
     * @param id 记录id
     * @author longfei
     * @date 2024-10-16 09:57:13
     * @description 垫款延期申请定时任务检查
     */
    Boolean ScheduledTaskCheck(Long id);

    /**
     * @param approvalStatusCode 垫款审批状态
     * @param pageIndex
     * @param pageSize
     * @author longfei
     * @date 2024-10-17 14:13:11
     * @description 查询垫款审批列表
     */
    Page<QueryAdvancesDelayApprovalRespVo> queryAdvancesDelayApprovalPage(Long corporateId,String approvalStatusCode, Long advanceCustId,Integer pageIndex, Integer pageSize);
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.ApprovalType;
import com.semple.manager.base.vo.resp.QueryApprovalTypeRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTypeService
 * @date 2024/8/5
 * @description 审批类型Service
 */
public interface ApprovalTypeService extends IService<ApprovalType> {

    Boolean insert(ApprovalType approvalType);

    List<QueryApprovalTypeRespVo> findAll(String approvalTypeName, String platformId);
}

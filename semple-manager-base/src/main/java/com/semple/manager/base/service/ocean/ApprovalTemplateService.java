package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface ApprovalTemplateService
 * @date 2024/8/5
 * @description 审批模版service
 */
public interface ApprovalTemplateService extends IService<ApprovalTemplate> {
    Boolean insert(Long corporateId, String userId,ApprovalTemplate approvalTemplate);

    Boolean deleteById(Long corporateId, String userId, Long id);



    @DataPermission
    Page<QueryApprovalTemplateRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String templateName, String platformId);

    List<QueryApprovalTemplateRespVo> findList(Long corporateId, String templateCode, String orderBy);
    List<QueryApprovalTemplateRespVo> findInList(Long corporateId, String templateCode);
}

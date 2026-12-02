package com.semple.manager.common.service.feishu;

import com.semple.manager.out.vo.resp.FeishuApprovalFileUploadRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * packageName com.semple.manager.common.service.feishu
 *
 * @author feilong
 * @version JDK 8
 * @interface FeishuApprovalService
 * @date 2024/8/2
 * @description 飞书审批服务
 */
public interface FeishuApprovalService {

    /***
     * @author feilong
     * @description //获取审批定义信息
     * @date  2024/8/2 下午2:46
     * @param tenantAccessToken
     * @param approvalCode  审批code
     * @return * @return {@link FeishuApprovalsRespVo }
     **/
    FeishuApprovalsRespVo getApprovals(String tenantAccessToken, String approvalCode);

    /***
     * @author feilong
     * @description // 创建审批实例
     * @date  2024/8/2 下午3:07
     * @param tenantAccessToken
     * @param approvalCode
     * @param createUserId
     * @param from
     * @return * @return {@link String } 审批实例id
     **/
    String createApprovalInstances(String tenantAccessToken, String approvalCode, String createUserId, String from);

    /***
     * @author feilong
     * @description //订阅审批事件
     * @date  2024/8/2 下午4:39
     * @param tenantAccessToken
     * @param approvalCode
     * @return * @return {@link Integer }
     **/
    Integer subscribeApproval(String tenantAccessToken, String approvalCode);

    /***
     * @author feilong
     * @description //取消订阅审批事件
     * @date  2024/8/2 下午4:40
     * @param tenantAccessToken
     * @param approvalCode
     * @return * @return {@link Integer }
     **/
    Integer unsubscribeApproval(String tenantAccessToken, String approvalCode);

    FeishuApprovalFileUploadRespVo upload(Long corporateId, MultipartFile file);
}

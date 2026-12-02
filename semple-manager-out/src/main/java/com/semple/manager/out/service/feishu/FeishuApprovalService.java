package com.semple.manager.out.service.feishu;

import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalFileUploadRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import com.semple.manager.out.vo.resp.GetApprovalInstanceStatusRespVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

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
    String createApprovalInstances(CreateApprovalInstancesReqVo createApprovalInstancesReqVo);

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




    /***
     * 批量获取审批实例详情
     * @author aofaming
     * @date 2024/11/29 16:03
       * @param list 
       * @return List<GetApprovalInstanceStatusRespVo> 
     */
    List<GetApprovalInstanceStatusRespVo> getApprovalInstanceStatus(List<GetApprovalInstanceStatusReqVo> list);

    /***
     * 获取单个审批实例详情
     * @author aofaming
     * @date 2024/11/29 12:02
       * @param approvalCode
 * @param tenantAccessToken 
       * @return FeishuApprovalInstanceRespVo 
     */
    FeishuApprovalInstanceRespVo getApprovalInstance(String tenantAccessToken, String approvalCode);
}

package com.semple.manager.out.controller.feishu;

import com.semple.manager.base.vo.req.GetApprovalStatusReqVo;
import com.semple.manager.out.service.feishu.FeishuApprovalService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalFileUploadRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import com.semple.manager.out.vo.resp.GetApprovalInstanceStatusRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * packageName com.semple.manager.out.controller.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuApprovalController
 * @date 2024/8/5
 * @description TODO
 */
@RestController
@RequestMapping("feishu/approval")
public class FeishuApprovalController {

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    /**
     * @author feilong
     * @description //获取飞书审批定义
     * @date  2024/8/5 下午2:41
     * @param tenantAccessToken
     * @param approvalCode
     * @return * @return {@link Result< FeishuApprovalsRespVo> }
     **/
    @GetMapping("/approvals")
    public Result<FeishuApprovalsRespVo> getApprovals(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode) {
        return Result.success(feishuApprovalService.getApprovals(tenantAccessToken, approvalCode));
    }

    @GetMapping("/subscribe")
    public Result<Integer> subscribeApproval(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode) {
        return Result.success(feishuApprovalService.subscribeApproval(tenantAccessToken, approvalCode));
    }

    @PostMapping("/createApprovalInstances")
    public Result<String> createApprovalInstances(@RequestBody CreateApprovalInstancesReqVo createApprovalInstancesReqVo) {
        return Result.success(feishuApprovalService.createApprovalInstances(createApprovalInstancesReqVo));
    }

    @GetMapping("/unsubscribe")
    public Result<Integer> unsubscribeApproval(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode) {
        return Result.success(feishuApprovalService.unsubscribeApproval(tenantAccessToken, approvalCode));
    }

    @PostMapping("/upload")
    public Result<FeishuApprovalFileUploadRespVo> upload(
            @RequestHeader Long corporateId,
            @RequestPart("file") MultipartFile file) {
        return Result.success(feishuApprovalService.upload(corporateId, file));
    }

    @PostMapping("/getApprovalInstanceStatus")
    public Result<List<GetApprovalInstanceStatusRespVo>> getApprovalInstanceStatus(@RequestBody GetApprovalStatusReqVo getApprovalStatusReqVo) {
        return Result.success(feishuApprovalService.getApprovalInstanceStatus(getApprovalStatusReqVo.getGetApprovalList()));
    }

    /**
     *
     * @param tenantAccessToken
     * @param approvalCode
     * @return 审批实例信息
     */
    @GetMapping("/getApprovalInstance")
    public Result<FeishuApprovalInstanceRespVo> getApprovalInstance(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode) {
        return Result.success(feishuApprovalService.getApprovalInstance(tenantAccessToken, approvalCode));
    }
}

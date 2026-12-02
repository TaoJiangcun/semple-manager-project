package com.semple.manager.feign.out;

import com.semple.manager.base.vo.req.GetApprovalStatusReqVo;
import com.semple.manager.feign.out.hystrix.FeishuApprovalHystrix;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import com.semple.manager.out.vo.resp.GetApprovalInstanceStatusRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @interface FeishuApprovalFeignService
 * @date 2024/8/5
 * @description TODO
 */
@FeignClient(name = "semple-manager-gateway", contextId = "FeishuApprovalFeignService", fallback = FeishuApprovalHystrix.class,path = "/api")
public interface FeishuApprovalFeignService {
    @GetMapping("/out/feishu/approval/approvals")
    Result<FeishuApprovalsRespVo> getApprovals(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode);

    @GetMapping("/out/feishu/approval/subscribe")
    Result<Integer> subscribeApproval(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode);

    @PostMapping("/out/feishu/approval/createApprovalInstances")
    Result<String> createApprovalInstances(@RequestBody CreateApprovalInstancesReqVo createApprovalInstancesReqVo);

    @GetMapping("/out/feishu/approval/unsubscribe")
    Result<Integer> unsubscribeApproval(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode);

    @PostMapping("/out/feishu/approval/getApprovalInstanceStatus")
    Result<List<GetApprovalInstanceStatusRespVo>> getApprovalInstanceStatus(@RequestBody GetApprovalStatusReqVo getApprovalStatusReqVo);

    @GetMapping("/out/feishu/approval/getApprovalInstance")
    Result<FeishuApprovalInstanceRespVo> getApprovalInstance(@RequestParam("tenantAccessToken") String tenantAccessToken, @RequestParam("approvalCode")String approvalCode);
}

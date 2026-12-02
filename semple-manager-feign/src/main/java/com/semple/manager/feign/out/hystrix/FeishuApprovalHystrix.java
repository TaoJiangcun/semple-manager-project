package com.semple.manager.feign.out.hystrix;

import com.semple.manager.base.vo.req.GetApprovalStatusReqVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.req.GetApprovalInstanceStatusReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import com.semple.manager.out.vo.resp.GetApprovalInstanceStatusRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * packageName com.semple.manager.feign.out.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuApprovalHystrix
 * @date 2024/8/5
 * @description TODO
 */
@Component
public class FeishuApprovalHystrix implements FeishuApprovalFeignService {
    @Override
    public Result<FeishuApprovalsRespVo> getApprovals(String tenantAccessToken, String approvalCode) {
        return Result.error();
    }

    @Override
    public Result<Integer> subscribeApproval(String tenantAccessToken, String approvalCode) {
        return Result.error();
    }

    @Override
    public Result<String> createApprovalInstances(CreateApprovalInstancesReqVo createApprovalInstancesReqVo) {
        return Result.error();
    }

    @Override
    public Result<Integer> unsubscribeApproval(String tenantAccessToken, String approvalCode) {
        return Result.error();
    }


    @Override
    public Result<List<GetApprovalInstanceStatusRespVo>> getApprovalInstanceStatus(GetApprovalStatusReqVo getApprovalStatusReqVo) {
        return Result.error();
    }

    @Override
    public Result<FeishuApprovalInstanceRespVo> getApprovalInstance(String tenantAccessToken, String approvalCode) {
        return Result.error();
    }
}

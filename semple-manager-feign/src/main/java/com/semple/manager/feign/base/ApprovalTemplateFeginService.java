package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.feign.base.hystrix.ApprovalTemplateFeginHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface ApprovalTemplateService
 * @date 2024/8/20
 * @description
 */
@FeignClient(value = "semple-manager-gateway", contextId = "approvalTemplateService", fallback = ApprovalTemplateFeginHystrix.class,path = "/api")
public interface ApprovalTemplateFeginService {
    @GetMapping("/base/approvalTemplate/find/list")
    Result<List<QueryApprovalTemplateRespVo>> findList(@RequestParam("corporateId")Long corporateId,
                                                       @RequestParam("templateCode") String templateCode);

}

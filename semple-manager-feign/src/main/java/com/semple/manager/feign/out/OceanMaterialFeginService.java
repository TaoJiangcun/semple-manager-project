package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanMaterialHystrix;
import com.semple.manager.out.vo.resp.GetAuditResultRespVo;
import com.semple.manager.out.vo.resp.OpenMaterialAuditRespVo;
import com.semple.manager.out.vo.resp.UploadVideoMaterialRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "oceanMaterialFeginService", fallback = OceanMaterialHystrix.class, path = "/api")
public interface OceanMaterialFeginService {


    @GetMapping("/out/ocean/material/uploadVideoMaterial")
    Result<UploadVideoMaterialRespVo> uploadVideoMaterial(@RequestParam(value = "acctId") Long acctId,
                                                                 @RequestParam(value = "agentId") Long agentId,
                                                                 @RequestParam(value = "videoUrl") String videoUrl,
                                                                 @RequestParam(value = "authOwner") String authOwner,
                                                                 @RequestParam(value = "platform") String platform,
                                                                 @RequestParam(value = "videoFileName") String videoFileName);



    @GetMapping("/out/ocean/material/openMaterialAudit")
    Result<OpenMaterialAuditRespVo> openMaterialAudit(@RequestParam(value = "advertierId") Long advertierId,
                                                             @RequestParam(value = "agentId") Long agentId,
                                                             @RequestParam(value = "authOwner") String authOwner,
                                                             @RequestParam(value = "platform") String platform,
                                                             @RequestParam(value = "videoId") String videoId,
                                                             @RequestParam(value = "objectId",required = false) Long objectId);


    @GetMapping("/out/ocean/material/getAuditResult")
    Result<GetAuditResultRespVo> getAuditResult(@RequestParam(value = "advertierId") Long advertierId,
                                                       @RequestParam(value = "agentId") Long agentId,
                                                       @RequestParam(value = "authOwner") String authOwner,
                                                       @RequestParam(value = "platform") String platform,
                                                       @RequestParam(value = "objectId") Long objectId);
}

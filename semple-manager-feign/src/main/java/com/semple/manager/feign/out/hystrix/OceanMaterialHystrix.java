package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanMaterialFeginService;
import com.semple.manager.out.vo.resp.GetAuditResultRespVo;
import com.semple.manager.out.vo.resp.OpenMaterialAuditRespVo;
import com.semple.manager.out.vo.resp.UploadVideoMaterialRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;


@Component
public class OceanMaterialHystrix implements OceanMaterialFeginService {


    @Override
    public Result<UploadVideoMaterialRespVo> uploadVideoMaterial(Long acctId, Long agentId, String videoUrl, String authOwner, String platform, String videoFileName) {
       return Result.error();
    }

    @Override
    public Result<OpenMaterialAuditRespVo> openMaterialAudit(Long advertierId, Long agentId, String authOwner, String platform, String videoId, Long objectId) {
        return  Result.error();
    }

    @Override
    public Result<GetAuditResultRespVo> getAuditResult(Long advertierId, Long agentId, String authOwner, String platform, Long objectId) {
        return  Result.error();
    }
}

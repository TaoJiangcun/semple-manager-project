package com.semple.manager.out.controller.ocean;

import com.semple.manager.common.service.OceanAdAcctInfoService;
import com.semple.manager.out.vo.resp.OceanAdAcctPublicInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author longfei
 * @classname OceanAdAcctInfoController
 * @date 2024-09-26 16:35
 * @description 巨量广告账户信息
 */
@RestController
@RequestMapping("/oceanAdAcctInfo")
public class OceanAdAcctInfoController {

    @Autowired
    private OceanAdAcctInfoService oceanAdAcctInfoService;

    @GetMapping("/getOneOceanAdAcctPublicInfo")
    Result<OceanAdAcctPublicInfoRespVo> getOneOceanAdAcctPublicInfo(
            @RequestParam String acctClassTypeName, @RequestParam Long agentId,
            @RequestParam String userId, @RequestParam Long advertiserId)
    {
        return Result.success(oceanAdAcctInfoService.getOneOceanAdAcctPublicInfo(acctClassTypeName, agentId,userId, advertiserId));
    }
}

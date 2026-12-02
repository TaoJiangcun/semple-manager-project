package com.semple.manager.out.controller.ocean;

import com.semple.manager.common.service.ocean.ad.OceanAgentAccountAdminService;
import com.semple.manager.out.vo.req.OceanAdGetAgentInfoReqVo;
import com.semple.manager.out.vo.resp.OceanAdAgentInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * packageName com.semple.manager.out.controller.juliang
 *
 * @author feilong
 * @version JDK 8
 * @className JuLiangAgentAccountAdminController
 * @date 2024/7/23
 * @description TODO
 */

@RestController
@RequestMapping("ocean/agentAccountAdmin")
public class OceanAdAgentAccountAdminController {
    @Autowired
    private OceanAgentAccountAdminService oceanAgentAccountAdminService;

    @PostMapping("/getAgentInfo")
    public Result<OceanAdAgentInfoRespVo> getAgentInfo(@RequestBody OceanAdGetAgentInfoReqVo req) {
        return Result.success(oceanAgentAccountAdminService.getAgentInfo(req.getAgentId(), req.getAccessToken()));
    }
}

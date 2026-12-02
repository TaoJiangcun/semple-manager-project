package com.semple.manager.common.service.ocean.ad;

import com.semple.manager.out.vo.resp.OceanAdAgentInfoRespVo;

/**
 * packageName com.semple.manager.out.service.juliang
 *
 * @author feilong
 * @version JDK 8
 * @interface JuLiangAgentAccountAdminService
 * @date 2024/7/23
 * @description TODO
 */
public interface OceanAgentAccountAdminService {

    OceanAdAgentInfoRespVo getAgentInfo(String agentId, String accessToken);
}

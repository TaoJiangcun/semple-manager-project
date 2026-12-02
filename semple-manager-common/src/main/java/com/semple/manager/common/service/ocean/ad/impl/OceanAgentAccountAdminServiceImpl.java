package com.semple.manager.common.service.ocean.ad.impl;

import com.semple.manager.common.config.OceanAdConfig;
import com.semple.manager.common.service.ocean.ad.OceanAgentAccountAdminService;
import com.semple.manager.out.vo.resp.OceanAdAgentInfoRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.*;

/**
 * packageName com.semple.manager.out.service.juliang.impl
 *
 * @author feilong
 * @version JDK 8
 * @className JuLiangAgentAccountAdminServiceImpl
 * @date 2024/7/23
 * @description 巨量广告代理商serviceImpl
 */
@Service
@Slf4j
public class OceanAgentAccountAdminServiceImpl implements OceanAgentAccountAdminService {

    @Autowired
    private OceanAdConfig oceanAdConfig;
    @Override
    public OceanAdAgentInfoRespVo getAgentInfo(String agentId, String accessToken) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        try {
            List<Long> agentIds = new ArrayList<>();
            agentIds.add(Long.valueOf(agentId));
            String result = HttpClientUtils.doGet(oceanAdConfig.getAgentInfoUrl +"?advertiser_ids=" + JsonUtils.toJson(agentIds), header);
            JSONObject resultJson = new JSONObject(result);
            if (resultJson.getInt("code") != 0){
                log.error("获取代理商信息错误，code{}, msg{}", resultJson.getInt("code"), resultJson.getString("message"));
                return null;
            }
            JSONArray rep = resultJson.getJSONArray("data");
            OceanAdAgentInfoRespVo respVo = new OceanAdAgentInfoRespVo();
            if (rep.getJSONObject(0).has("agent_id")){
                respVo.setAgentId(rep.getJSONObject(0).getLong("agent_id"));
            }
            if (rep.getJSONObject(0).has("agent_name")){
                respVo.setAgentName(rep.getJSONObject(0).getString("agent_name"));
            }
            if (rep.getJSONObject(0).has("customer_id")){
                respVo.setCustomerId(rep.getJSONObject(0).getLong("customer_id"));
            }
            if (rep.getJSONObject(0).has("company_id")){
                respVo.setCompanyId(rep.getJSONObject(0).getLong("company_id"));
            }
            if (rep.getJSONObject(0).has("company_name")){
                respVo.setCompanyName(rep.getJSONObject(0).getString("company_name"));
            }
            if (rep.getJSONObject(0).has("account_status")){
                respVo.setAccountStatus(rep.getJSONObject(0).getString("account_status"));
            }
            if (rep.getJSONObject(0).has("create_time")){
                respVo.setCreateTime(rep.getJSONObject(0).getString("create_time"));
            }
            return respVo;
        } catch (Exception e) {
            log.error("获取代理商信息错误，{}", e.toString());
        }
        return null;
    }
}

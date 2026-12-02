package com.semple.manager.common.service.impl;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.OceanAdAcctInfoService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.vo.resp.OceanAdAcctPublicInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.HashMap;
import java.util.Map;

/**
 * @author longfei
 * @classname OceanAdAcctInfoServiceImpl
 * @date 2024-09-26 15:43
 * @description 巨量广告账户信息serviceImpl
 */
@Service
@Slf4j
public class OceanAdAcctInfoServiceImpl implements OceanAdAcctInfoService {
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private BaseConfig baseConfig;
    @Override
    public OceanAdAcctPublicInfoRespVo getOneOceanAdAcctPublicInfo(String acctClassTypeName,  Long agentId, String userId, Long advertiserId) {
        String accessToken  = "";
        if (acctClassTypeName.equals("巨量广告")|| acctClassTypeName.equals("本地推")){
            accessToken = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY,agentId,userId),"accessToken");
        } else if (acctClassTypeName.equals("巨量千川")){
            accessToken = redisUtils.hget(String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY,agentId,userId),"accessToken");
        }
        if (!StringUtils.hasLength(accessToken)) {
            return null;
        }
        Map<String,String> headers = new HashMap<>();
        headers.put("Access-Token", accessToken);
//        JSONObject data  = new JSONObject();
//        data.put("advertiser_ids",new Long[]{advertiserId});
//        log.info("aaa:{}",data);
        try {
            String result = HttpClientUtils.doGet(baseConfig.getAdvertiserPublicInfoUrl+"?advertiser_ids=["+advertiserId+"]", headers);
            JSONObject resultJson = new JSONObject(result);
            if (resultJson.getInt("code") != 0){
                log.error("获取巨量广告信息失败{}",result);
                return null;
            }
            JSONArray dataList = resultJson.getJSONArray("data");
            if (dataList.isEmpty()){
                return null;
            }
            JSONObject dataJson = dataList.getJSONObject(0);
            OceanAdAcctPublicInfoRespVo respVo = new OceanAdAcctPublicInfoRespVo();
            respVo.setId(dataJson.get("id").toString());
            respVo.setName(dataJson.getString("name"));
            respVo.setCompany(dataJson.getString("company"));
            respVo.setFirstIndustryName(dataJson.getString("first_industry_name"));
            respVo.setSecondIndustryName(dataJson.getString("second_industry_name"));
            return respVo;
        } catch (Exception e) {
            log.error("获取巨量广告信息异常:{}", e.getMessage());
            return null;
        }
    }
}

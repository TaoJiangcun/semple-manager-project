package com.semple.manager.out.service.xhs.impl;

import com.semple.manager.out.config.XhsConfig;
import com.semple.manager.out.service.xhs.XhsToolService;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 * @author feilong
 * @date 2025年08月29日 14:23
 * @description
 */
@Slf4j
@Service
public class XhsToolServiceImpl implements XhsToolService {
    @Autowired
    private XhsConfig xhsConfig;
    @Override
    public List<XhsIndustryInfoRespVo> getXhsIndustryInfos(String token, Long advertiserId) {
        List<XhsIndustryInfoRespVo> industryInfoRespVos = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", token);
        header.put("Content-Type", "application/json");
        Map<String, Object> data = new HashMap<>();
        data.put("advertiser_id", advertiserId);
        try {
            String responseStr = HttpClientUtils.doPost(xhsConfig.getXhsIndustryInfosUrl, JsonUtils.toJson(data), header);
            JSONObject resultJson = new JSONObject(responseStr);
            int code = resultJson.getInt("code");
            boolean success = resultJson.getBoolean("success");
            if (code != 0 && !success) {
                log.error("获取行业列表失败，原因：{}",  resultJson.getString("msg"));
                return industryInfoRespVos;
            }
            JSONObject dataJson = resultJson.getJSONObject("data");
            if (dataJson == null){
                return industryInfoRespVos;
            }
            JSONObject adsIndustryTaxonomyDictDto = dataJson.getJSONObject("ads_industry_taxonomy_dict_dto");
            if (adsIndustryTaxonomyDictDto == null){
                return industryInfoRespVos;
            }
            JSONArray industryList = adsIndustryTaxonomyDictDto.getJSONArray("children");
            if (industryList == null || industryList.isEmpty()){
                return Collections.emptyList();
            }
            this.getXhsIndustryInfos(industryList,"0",industryInfoRespVos);
            return industryInfoRespVos;
        } catch (IOException e) {
            log.error("获取小红书行业列表失败，原因：{}",  e.getMessage());
            return industryInfoRespVos;
        }

    }

    private void getXhsIndustryInfos(JSONArray industryList,String parentTaxonomyId,List<XhsIndustryInfoRespVo> industryInfoRespVos) {
        for (int i = 0; i < industryList.length(); i++) {
            XhsIndustryInfoRespVo industryInfoRespVo = new XhsIndustryInfoRespVo();
            industryInfoRespVo.setTaxonomyId(industryList.getJSONObject(i).getString("taxonomy_id"));
            industryInfoRespVo.setTaxonomyName(industryList.getJSONObject(i).getString("taxonomy_name"));
            industryInfoRespVo.setTaxonomyLevel(industryList.getJSONObject(i).getInt("taxonomy_level"));
            if (industryList.getJSONObject(i).has("children")&& !industryList.getJSONObject(i).getJSONArray("children").isEmpty()){
                this.getXhsIndustryInfos(industryList.getJSONObject(i).getJSONArray("children"),industryInfoRespVo.getTaxonomyId(),industryInfoRespVos);
            }
            industryInfoRespVo.setParentTaxonomyId(parentTaxonomyId);
            industryInfoRespVos.add(industryInfoRespVo);
        }
    }

}

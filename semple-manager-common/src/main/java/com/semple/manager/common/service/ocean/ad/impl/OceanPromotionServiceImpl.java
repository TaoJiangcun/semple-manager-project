package com.semple.manager.common.service.ocean.ad.impl;

import com.semple.manager.common.config.OceanAdConfig;
import com.semple.manager.common.service.ocean.ad.OceanPromotionService;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年06月12日 14:02
 * @description
 */
@Slf4j
@Service
public class OceanPromotionServiceImpl implements OceanPromotionService {
    @Autowired
    private OceanAdConfig oceanAdConfig;

    @Override
    public Long updatePromotionStatus(String accessToken,Long advertiserId, Long promotionId, String promotionStatus) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> param = new HashMap<>();
        param.put("advertiser_id", advertiserId);
        List<Map<String, Object>> promotionList = new ArrayList<>();
        Map<String, Object> data = new HashMap<>();
        data.put("promotion_id", promotionId);
        data.put("opt_status", promotionStatus);
        promotionList.add(data);
        param.put("data", promotionList);
        try {
            String d = JsonUtils.toJson(data);
            String result = HttpClientUtils.doPost(oceanAdConfig.updatePromotionStatusUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code != 0 && !"OK".equals(message)) {
                log.error("更新广告启用状态状态失败，原因：{}", message);
                return null;
            }
            JSONObject  returnData = resultJson.getJSONObject("data");
            if (returnData != null && returnData.has("promotion_id")&& !returnData.isNull("promotion_id")){
                return (Long) returnData.getJSONArray("promotion_id").get(0);
            }
        } catch (IOException e) {
            log.error("更新广告启用状态状态失败，原因：{}", e.toString());
        }
        return null;
    }

    @Override
    public Boolean deletePromotionMaterial(String accessToken, Long advertiserId, Long promotionId, Long materialId) {
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, Object> param = new HashMap<>();
        param.put("advertiser_id", advertiserId);
        param.put("promotion_id", promotionId);
        List<Long> materialIds = new ArrayList<>();
        materialIds.add(materialId);
        param.put("material_ids", materialIds);
        try {
            String d = JsonUtils.toJson(param);
            String result = HttpClientUtils.doPost(oceanAdConfig.deletePromotionMaterialUrl, d, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code != 0 && !"OK".equals(message)) {
                log.error("更新广告启用状态状态失败，原因：{}", message);
                return false;
            }
            return true;
        } catch (IOException e) {
            log.error("更新广告启用状态状态失败，原因：{}", e.toString());
        }
        return false;
    }
}

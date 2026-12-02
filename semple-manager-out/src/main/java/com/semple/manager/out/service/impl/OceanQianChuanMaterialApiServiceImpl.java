package com.semple.manager.out.service.impl;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.config.OceanAdConfig;
import com.semple.manager.out.service.OceanAdMaterialApiService;
import com.semple.manager.out.service.OceanQianChuanMaterialApiService;
import com.semple.manager.out.vo.resp.OceanAdImageMaterialRespVo;
import com.semple.manager.out.vo.resp.OceanAdVideoMaterialRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年06月10日 17:18
 * @description
 */
@Slf4j
@Service
public class OceanQianChuanMaterialApiServiceImpl implements OceanQianChuanMaterialApiService {
    @Autowired
    private BaseConfig baseConfig;
    @Override
    public List<OceanAdImageMaterialRespVo> getImageMaterial(String accessToken, Long advertiserId, List<Long> materialIds) {
        List<OceanAdImageMaterialRespVo> imageMaterials = new ArrayList<>();
        int pageIndex = 1;
        int pageSize = 20;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String,Object> filtering = new HashMap<>();
        filtering.put("material_ids",materialIds);
        try {
            while (true){
                String url = baseConfig.getGetImageMaterialUrl + "?advertiser_id=" + advertiserId + "&filtering=" + JsonUtils.toJson(filtering)+  "&page=" + pageIndex + "&page_size=" + pageSize;
                String result = HttpClientUtils.doGet(url, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code != 0 || !"OK".equals(message)) {
                    log.error("获取千川图片素材失败，原因：{}", message);
                    return imageMaterials;
                }
                JSONObject data = resultJson.getJSONObject("data");
                JSONObject pageInfo = data.getJSONObject("page_info");
                JSONArray list = data.optJSONArray("list");
                if (list == null){
                    return imageMaterials;
                }
                for (int i = 0; i < list.length(); i++) {
                    OceanAdImageMaterialRespVo oceanAdImageMaterialRespVo = new OceanAdImageMaterialRespVo();
                    JSONObject jsonObject = list.getJSONObject(i);
                    oceanAdImageMaterialRespVo.setMaterialId(jsonObject.optLong("material_id"));
                    oceanAdImageMaterialRespVo.setImageId(jsonObject.optString("id"));
                    oceanAdImageMaterialRespVo.setSize(jsonObject.optInt("size"));
                    oceanAdImageMaterialRespVo.setWidth(jsonObject.optInt("width"));
                    oceanAdImageMaterialRespVo.setHeight(jsonObject.optInt("height"));
                    oceanAdImageMaterialRespVo.setUrl(jsonObject.optString("url"));
                    oceanAdImageMaterialRespVo.setFormat(jsonObject.optString("format"));
                    oceanAdImageMaterialRespVo.setSignature(jsonObject.optString("signature"));
                    oceanAdImageMaterialRespVo.setCreateTime(jsonObject.optString("create_time"));
                    oceanAdImageMaterialRespVo.setFilename(jsonObject.optString("filename"));
                    oceanAdImageMaterialRespVo.setAigc(jsonObject.optBoolean("aigc"));
                    imageMaterials.add(oceanAdImageMaterialRespVo);
                }
                if (pageInfo.getInt("total_page") == pageIndex-1){
                    return imageMaterials;
                }
                pageIndex++;
            }
        } catch (IOException e) {
            log.error("获取千川图片素材失败", e);
        }
        return imageMaterials;
    }

    @Override
    public List<OceanAdVideoMaterialRespVo> getVideoMaterial(String accessToken, Long advertiserId, List<Long> materialIds) {
        List<OceanAdVideoMaterialRespVo> videoMaterials = new ArrayList<>();
        int pageIndex = 1;
        int pageSize = 20;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String,Object> filtering = new HashMap<>();
        filtering.put("material_ids",materialIds);
        try {
            while (true){
                String url = baseConfig.getGetVideoMaterialUrl + "?advertiser_id=" + advertiserId + "&filtering=" + JsonUtils.toJson(filtering)+  "&page=" + pageIndex + "&page_size=" + pageSize;
                String result = HttpClientUtils.doGet(url, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code != 0 || !"OK".equals(message)) {
                    log.error("获取千川视频素材失败，原因：{}", message);
                    return videoMaterials;
                }
                JSONObject data = resultJson.getJSONObject("data");
                JSONObject pageInfo = data.getJSONObject("page_info");
                JSONArray list = data.optJSONArray("list");
                if (list == null){
                    return videoMaterials;
                }
                for (int i = 0; i < list.length(); i++) {
                    OceanAdVideoMaterialRespVo oceanAdVideoMaterialRespVo = new OceanAdVideoMaterialRespVo();
                    JSONObject jsonObject = list.getJSONObject(i);
                    oceanAdVideoMaterialRespVo.setMaterialId(jsonObject.optLong("material_id"));
                    oceanAdVideoMaterialRespVo.setVideoId(jsonObject.optString("id"));
                    oceanAdVideoMaterialRespVo.setSize(jsonObject.optInt("size"));
                    oceanAdVideoMaterialRespVo.setWidth(jsonObject.optInt("width"));
                    oceanAdVideoMaterialRespVo.setHeight(jsonObject.optInt("height"));
                    oceanAdVideoMaterialRespVo.setUrl(jsonObject.optString("url"));
                    oceanAdVideoMaterialRespVo.setFormat(jsonObject.optString("format"));
                    oceanAdVideoMaterialRespVo.setSignature(jsonObject.optString("signature"));
                    oceanAdVideoMaterialRespVo.setCreateTime(jsonObject.optString("create_time"));
                    oceanAdVideoMaterialRespVo.setFilename(jsonObject.optString("filename"));
                    oceanAdVideoMaterialRespVo.setPosterUrl(jsonObject.optString("poster_url"));
                    oceanAdVideoMaterialRespVo.setStarAuthorId(jsonObject.optString("star_author_id"));
                    oceanAdVideoMaterialRespVo.setBitRate(jsonObject.optInt("bit_rate"));
                    oceanAdVideoMaterialRespVo.setDuration(jsonObject.optBigDecimal("duration", BigDecimal.ZERO));
                    if (jsonObject.has("labels") && !jsonObject.isNull("labels")){
                        List<String> labels = new ArrayList<>();
                        JSONArray jsonArray = jsonObject.getJSONArray("labels");
                        for (int j = 0; j < jsonArray.length(); j++) {
                            labels.add(jsonArray.getString(j));
                        }
                        oceanAdVideoMaterialRespVo.setLabels(labels);
                    } else {
                        oceanAdVideoMaterialRespVo.setLabels(null);
                    }
                    oceanAdVideoMaterialRespVo.setSource(jsonObject.optString("source"));
                    videoMaterials.add(oceanAdVideoMaterialRespVo);
                }
                if (pageInfo.getInt("total_page") == pageIndex-1){
                    return videoMaterials;
                }
                pageIndex++;
            }
        } catch (IOException e) {
            log.error("获取千川视频素材列表失败", e);
        }
        return videoMaterials;
    }
}

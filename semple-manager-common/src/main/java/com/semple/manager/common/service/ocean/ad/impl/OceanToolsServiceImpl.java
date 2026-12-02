package com.semple.manager.common.service.ocean.ad.impl;

import com.semple.manager.common.config.OceanAdConfig;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.ocean.ad.OceanToolsService;
import com.semple.manager.out.vo.resp.OceanAdRiskPromotionListRespVo;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.OceanAdToolsIndustryRespVo;
import com.semple.manager.out.vo.resp.OceanScoreViolationEventRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;

/**
 * packageName com.semple.manager.common.service.ocean.ad.impl
 *
 * @author feilong
 * @version JDK 8
 * @className OceanToolsServiceImpl
 * @date 2024/7/24
 * @description TODO
 */
@Slf4j
@Service
public class OceanToolsServiceImpl implements OceanToolsService {

    @Autowired
    private OceanAdConfig oceanAdConfig;

    @Override
    public Map<String, List<OceanAdToolsIndustryRespVo>> getIndustryList(String accessToken) {
        Map<String,String> headers = new HashMap<>();
        headers.put("Access-Token", accessToken);
        try {
            String response = HttpClientUtils.doGet(oceanAdConfig.getIndustryListUrl, headers);
            JSONObject responseJson = new JSONObject(response);
            if (responseJson.getInt("code") != 0) {
                log.error("获取行业列表失败,{}", responseJson);
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),responseJson.getString("message"));
            }
            JSONArray list = responseJson.getJSONObject("data").getJSONArray("list");
            Map<String, List<OceanAdToolsIndustryRespVo>> responseMap = new HashMap<>();
            List<OceanAdToolsIndustryRespVo> industryList = new ArrayList<>();
            List<OceanAdToolsIndustryRespVo> secondIndustryList = new ArrayList<>();
            list.forEach(item -> {
                JSONObject itemJson = new JSONObject(item.toString());
                if (itemJson.getInt("level")==1){
                    OceanAdToolsIndustryRespVo industry = new OceanAdToolsIndustryRespVo();
                    industry.setFirstIndustryName(itemJson.getString("industry_name"));
                    industry.setFirstIndustryId(itemJson.get("industry_id").toString());
                    industryList.add(industry);
                } else if (itemJson.getInt("level")==2){
                    OceanAdToolsIndustryRespVo industry = new OceanAdToolsIndustryRespVo();
                    industry.setFirstIndustryName(itemJson.getString("first_industry_name"));
                    industry.setFirstIndustryId(itemJson.get("first_industry_id").toString());
                    industry.setSecondIndustryName(itemJson.getString("industry_name"));
                    industry.setSecondIndustryId(itemJson.get("industry_id").toString());
                    secondIndustryList.add(industry);
                }
            });
            responseMap.put("industryList", industryList);
            responseMap.put("secondIndustryList", secondIndustryList);
            return responseMap;
        } catch (IOException e) {
            log.error("获取行业列表失败,{}", e.toString());
        }
        return null;
    }

    @Override
    public List<OceanAdScoreTotalRespVo> getScoreTotalList(String accessToken, Long advertiserId, String businessLine, String year) {
        List<OceanAdScoreTotalRespVo> scoreTotalList = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String, String> filtering = new HashMap<>();
        filtering.put("year", year);
        int pageIndex = 1;
        int pageSize = 20;
        try {
            while (true){
                String url = oceanAdConfig.getScoreTotalUrl + "?advertiser_id=" + advertiserId + "&business_line=" + businessLine + "&page=" + pageIndex + "&page_size=" + pageSize + "&filtering=" + JsonUtils.toJson(filtering);
                String result = HttpClientUtils.doGet(url, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code != 0) {
                    log.error("获取广告主行业列表失败，原因：{}", message);
                    return scoreTotalList;
                }
                JSONObject data =  resultJson.getJSONObject("data");
                JSONObject pageInfo = data.getJSONObject("page_info");
                JSONArray scoreInfoList = data.getJSONArray("score_info_list");
                if (scoreInfoList == null) {
                    return scoreTotalList;
                }
                for (int i = 0; i < scoreInfoList.length(); i++) {
                    OceanAdScoreTotalRespVo scoreTotal = new OceanAdScoreTotalRespVo();
                    JSONObject scoreInfo = scoreInfoList.getJSONObject(i);
                    scoreTotal.setAdvertiserId(scoreInfo.optLong("advertiser_id"));
                    scoreTotal.setIllegalType(scoreInfo.optString("illegal_type"));
                    scoreTotal.setYear(scoreInfo.optString("year"));
                    scoreTotal.setScore(scoreInfo.isNull("score") ? null : scoreInfo.getInt("score"));
                    scoreTotalList.add(scoreTotal);
                }
                if (pageIndex >= pageInfo.getInt("total_page")) {
                    return scoreTotalList;
                }
                pageIndex++;
            }
        } catch (IOException e) {
            log.error("查询巨量广告账户积分信息失败{}", e.getMessage());
        }
        return scoreTotalList;
    }

    @Override
    public List<OceanScoreViolationEventRespVo> getScoreViolationEvent(String accessToken, Long advertiserId, String businessLine,String startDate, String endDate) {
        List<OceanScoreViolationEventRespVo> oceanScoreViolationEventRespVos = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        int pageIndex = 1;
        int pageSize = 20;
        try {
            while (true){
                String url = oceanAdConfig.getScoreViolationEventUrl + "?advertiser_id=" + advertiserId + "&business_line=" + businessLine + "&page=" + pageIndex + "&page_size=" + pageSize;
                Map<String, String> filtering = new HashMap<>();
                if (StringUtils.isNotBlank(startDate)){
                    filtering.put("start_time", startDate);
                } else if (StringUtils.isNotBlank(endDate)){
                    filtering.put("end_time", endDate);
                }
                if(!CollectionUtils.isEmpty( filtering)){
                    url += "&filtering=" + URLEncoder.encode(JsonUtils.toJson(filtering), "UTF-8");
                }
                String result = HttpClientUtils.doGet(url, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code != 0 && !"OK".equals(message)) {
                    log.error("查询违规积分明细失败，原因：{}", message);
                    return oceanScoreViolationEventRespVos;
                }
                JSONObject data = resultJson.getJSONObject("data");
                if (data == null || !data.has("adv_score_event")) {
                    return oceanScoreViolationEventRespVos;
                }
                JSONArray advScoreEvent = data.getJSONArray("adv_score_event");
                JSONObject pageInfo = data.getJSONObject("page_info");
                if (advScoreEvent == null) {
                    return oceanScoreViolationEventRespVos;
                }
                for (Object o : advScoreEvent) {
                    OceanScoreViolationEventRespVo oceanScoreViolationEventRespVo = new OceanScoreViolationEventRespVo();
                    JSONObject scoreInfo = (JSONObject) o;
                    oceanScoreViolationEventRespVo.setEventId(scoreInfo.optLong("event_id"));
                    oceanScoreViolationEventRespVo.setAdvertiserId(scoreInfo.optLong("advertiser_id"));
                    oceanScoreViolationEventRespVo.setAdId(scoreInfo.optLong("ad_id"));
                    oceanScoreViolationEventRespVo.setMaterialId(scoreInfo.optString("material_id"));
                    oceanScoreViolationEventRespVo.setViolationEvidenceImg(scoreInfo.optString("violation_evidence_img"));
                    oceanScoreViolationEventRespVo.setScore(scoreInfo.optBigDecimal("score", BigDecimal.ZERO));
                    oceanScoreViolationEventRespVo.setRejectReason(scoreInfo.optString("reject_reason"));
                    oceanScoreViolationEventRespVo.setCreateTime(scoreInfo.optString("create_time"));
                    oceanScoreViolationEventRespVo.setStatus(scoreInfo.optString("status"));
                    oceanScoreViolationEventRespVo.setIllegalType(scoreInfo.optString("illegal_type"));
                    oceanScoreViolationEventRespVos.add(oceanScoreViolationEventRespVo);
                }
                if (pageInfo.getInt("total_page")  == pageIndex-1){
                    return oceanScoreViolationEventRespVos;
                }
                pageIndex++;
            }
        } catch (IOException e) {
            log.error("查询违规积分明细失败{}", e.getMessage());
        }
        return oceanScoreViolationEventRespVos;
    }

    @Override
    public List<OceanAdRiskPromotionListRespVo> getRiskPromotionList(String accessToken, Long agentId, List<Long> materialIds, String businessLine, String startDate, String endDate) {
        List<OceanAdRiskPromotionListRespVo> riskPromotionList = new ArrayList<>();
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        Map<String,Object> filtering = new HashMap<>();
        filtering.put("illegal_material_ids",materialIds);
        long cursor = 0L;
        long count = 20L;
        try {
            while (true){
                String url = oceanAdConfig.getRiskPromotionListUrl + "?agent_id=" + agentId + "&business_type=" + businessLine + "&start_date=" + URLEncoder.encode(startDate, "UTF-8") + "&end_date=" + URLEncoder.encode(endDate, "UTF-8")
                        + "&cursor=" + cursor + "&count=" + count + "&filtering=" + JsonUtils.toJson(filtering);
                String result = HttpClientUtils.doGet(url, header);
                JSONObject resultJson = new JSONObject(result);
                int code = resultJson.getInt("code");
                String message = resultJson.getString("message");
                if (code != 0 && !"OK".equals(message)) {
                    log.error("获取广告主行业列表失败，原因：{}", message);
                    return riskPromotionList;
                }
                JSONObject  returnData = resultJson.getJSONObject("data");
                JSONObject cursorInfo = returnData.getJSONObject("cursor_info");
                JSONArray data = returnData.getJSONArray("data");
                if (data == null) {
                    return riskPromotionList;
                }
                for (Object o : data) {
                    OceanAdRiskPromotionListRespVo oceanAdRiskPromotionListRespVo = new OceanAdRiskPromotionListRespVo();
                    JSONObject  oceanAdRiskPromotion = (JSONObject) o;
                    oceanAdRiskPromotionListRespVo.setAdvertiserId(oceanAdRiskPromotion.optLong("advertiser_id"));
                    oceanAdRiskPromotionListRespVo.setPromotionName(oceanAdRiskPromotion.optString("promotion_name"));
                    oceanAdRiskPromotionListRespVo.setPromotionId(oceanAdRiskPromotion.optLong("promotion_id"));
                    oceanAdRiskPromotionListRespVo.setPromotionName(oceanAdRiskPromotion.optString("promotion_name"));
                    oceanAdRiskPromotionListRespVo.setPromotionStatus(oceanAdRiskPromotion.optString("promotion_status"));
                    oceanAdRiskPromotionListRespVo.setMaterialList(oceanAdRiskPromotion.optJSONArray("material_list"));
                    oceanAdRiskPromotionListRespVo.setCompanyId(oceanAdRiskPromotion.optLong("company_id"));
                    oceanAdRiskPromotionListRespVo.setCompanyName(oceanAdRiskPromotion.optString("company_name"));
                    oceanAdRiskPromotionListRespVo.setAgentId(oceanAdRiskPromotion.optLong("agent_id"));
                    oceanAdRiskPromotionListRespVo.setAgentName(oceanAdRiskPromotion.optString("agent_name"));
                    oceanAdRiskPromotionListRespVo.setAgentCompanyId(oceanAdRiskPromotion.optLong("agent_company_id"));
                    oceanAdRiskPromotionListRespVo.setAgentCompanyName(oceanAdRiskPromotion.optString("agent_company_name"));
                    oceanAdRiskPromotionListRespVo.setFirstAgentCompanyId(oceanAdRiskPromotion.optLong("first_agent_company_id"));
                    oceanAdRiskPromotionListRespVo.setFirstAgentCompanyName(oceanAdRiskPromotion.optString("first_agent_company_name"));
                    oceanAdRiskPromotionListRespVo.setBusinessType(oceanAdRiskPromotion.optString("business_type"));
                    oceanAdRiskPromotionListRespVo.setFinalOperatorTag(oceanAdRiskPromotion.optString("final_operator_tag"));
                    oceanAdRiskPromotionListRespVo.setOptimizerId(oceanAdRiskPromotion.optLong("optimizer_id"));
                    oceanAdRiskPromotionListRespVo.setOptimizerName(oceanAdRiskPromotion.optString("optimizer_name"));
                    List<Long> collaboratorIds = new ArrayList<>();
                    if (oceanAdRiskPromotion.has("collaborator_ids")&& !oceanAdRiskPromotion.isNull("collaborator_ids")){
                        for (int i =  0; i < oceanAdRiskPromotion.getJSONArray("collaborator_ids").length(); i++){
                            collaboratorIds.add(oceanAdRiskPromotion.getJSONArray("collaborator_ids").getLong(i));
                        }
                    }
                    oceanAdRiskPromotionListRespVo.setCollaboratorIds(collaboratorIds);
                    List<String> collaboratorNames = new ArrayList<>();
                    if (oceanAdRiskPromotion.has("collaborator_names") && !oceanAdRiskPromotion.isNull("collaborator_names")){
                        for (int i =  0; i < oceanAdRiskPromotion.getJSONArray("collaborator_names").length(); i++){
                            collaboratorNames.add(oceanAdRiskPromotion.getJSONArray("collaborator_names").getString(i));
                        }
                    }
                    oceanAdRiskPromotionListRespVo.setCollaboratorNames(collaboratorNames);
                    oceanAdRiskPromotionListRespVo.setSendTime(oceanAdRiskPromotion.optString("send_time"));
                    riskPromotionList.add(oceanAdRiskPromotionListRespVo);
                }
                if (!cursorInfo.getBoolean("has_more")){
                    return riskPromotionList;
                }
                cursor = cursorInfo.optLong("cursor");
                count  = cursorInfo.optLong("count");
            }
        } catch (IOException e) {
            log.error("查询巨量广告账户积分信息失败{}", e.getMessage());
        }
        return riskPromotionList;
    }
}

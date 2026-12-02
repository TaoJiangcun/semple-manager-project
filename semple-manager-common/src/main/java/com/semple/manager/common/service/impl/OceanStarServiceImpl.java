package com.semple.manager.common.service.impl;

import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanStarService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OceanStarServiceImpl implements OceanStarService {

    @Autowired
    private BaseConfig baseConfig;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Override
    public GetAdvAcctInfoRespVo getAccountInfo(String accessToken, Long starId) {
        GetAdvAcctInfoRespVo advAcctInfo = null;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        List<Long> starList = new ArrayList<>();
        starList.add(starId);
        String url = baseConfig.oceanStarGetStarInfoUrl + "?star_ids=" + JsonUtils.toJson(starList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray infoJsonArray = dataJson.getJSONArray("info_list");
                if(infoJsonArray.length()>0){
                    JSONObject starInfo = infoJsonArray.getJSONObject(0);
                    JSONObject firstInfoJson = starInfo.getJSONObject("first_info");
                    JSONObject secondInfoJson = starInfo.getJSONObject("second_info");
                    advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setStatus(starInfo.getString("status"));
                    advAcctInfo.setFirstIndustryName(firstInfoJson.getString("industry_name"));
                    advAcctInfo.setSecondIndustryName(secondInfoJson.getString("industry_name"));
                    advAcctInfo.setName(starInfo.getString("start_name"));
                    advAcctInfo.setCompany(starInfo.getString("company_name"));
                    advAcctInfo.setCode(code);
                    advAcctInfo.setMessage(message);
                    return advAcctInfo;
                }else {
                    advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setCode(code);
                    advAcctInfo.setMessage(message);
                    return advAcctInfo;
                }
            } else {
                log.error("调用巨量星图查询账户信息 返回失败！code:{},message:{}", code, message);
                advAcctInfo = new GetAdvAcctInfoRespVo();
                advAcctInfo.setCode(code);
                advAcctInfo.setMessage(message);
                return advAcctInfo;
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量星图查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public List<GetAdvAcctInfoRespVo> getAccountInfo(String accessToken, List<Long> advList, Long corporateId, String openUserId, String groupName, String custName, TransferTypeEnum typeEnum, int retry) {
        List<GetAdvAcctInfoRespVo> resultList = null;
        Map<String, String> header = new HashMap<>();
        header.put("Access-Token", accessToken);
        String url = baseConfig.oceanStarGetStarInfoUrl + "?star_ids=" + JsonUtils.toJson(advList);
        try {
            String result = HttpClientUtils.doGet(url, header);
            JSONObject resultJson = new JSONObject(result);
            int code = resultJson.getInt("code");
            String message = resultJson.getString("message");
            if (code == 0) {
                resultList= new ArrayList<>();
                JSONObject dataJson = resultJson.getJSONObject("data");
                JSONArray infoJsonArray = dataJson.getJSONArray("info_list");
                for (int i = 0; i < infoJsonArray.length(); i++){
                    JSONObject starInfo =infoJsonArray.getJSONObject(i);
                    JSONObject firstInfoJson = starInfo.getJSONObject("first_info");
                    JSONObject secondInfoJson = starInfo.getJSONObject("second_info");
                    GetAdvAcctInfoRespVo advAcctInfo = new GetAdvAcctInfoRespVo();
                    advAcctInfo.setStatus(starInfo.getString("status"));
                    advAcctInfo.setAccountId(starInfo.getLong("start_id"));
                    advAcctInfo.setFirstIndustryName(firstInfoJson.getString("industry_name"));
                    advAcctInfo.setSecondIndustryName(secondInfoJson.getString("industry_name"));
                    advAcctInfo.setName(starInfo.getString("start_name"));
                    advAcctInfo.setCompany(starInfo.getString("company_name"));
                    resultList.add(advAcctInfo);
                }
                return resultList;
            } else {
                retry++;
                if(retry>5){
                    feishuMessageTemplateUtil.sendGetAcctInfoFailMsg(corporateId,openUserId,groupName,custName,typeEnum,"code:"+code+",message:"+message);
                    return null;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    log.error("睡眠被打断！");
                }
                return getAccountInfo(accessToken, advList,corporateId, openUserId, groupName, custName, typeEnum,retry);
            }
        } catch (OutServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用巨量星图查询账户信息 异常：{}", ExceptionUtils.getStackTrace(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
    }
}

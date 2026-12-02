package com.semple.manager.out.service.xhs.impl;

import com.semple.manager.out.config.XhsConfig;
import com.semple.manager.out.service.xhs.XhsDataReportService;
import com.semple.manager.out.vo.resp.XhsReportOfflineAccountPageRespVo;
import com.semple.manager.out.vo.resp.XhsReportOfflineAccountRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年09月02日 14:31
 * @description
 */
@Slf4j
@Service
public class XhsDataReportServiceImpl implements XhsDataReportService {

    @Autowired
    private XhsConfig xhsConfig;

    @Override
    public XhsReportOfflineAccountPageRespVo getReportOfflineAccount(String token, Long advertiserId, String startDate, String endDate, String timeUnit, Integer pageNum, Integer pageSize) {
        XhsReportOfflineAccountPageRespVo xhsReportOfflineAccountPageRespVo = new XhsReportOfflineAccountPageRespVo();
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Token", token);
        Map<String,Object> params = new HashMap<>();
        params.put("advertiser_id", advertiserId);
        params.put("start_date", startDate);
        params.put("end_date", endDate);
        if (StringUtils.hasLength(timeUnit)){
            params.put("time_unit", timeUnit);
        }
        try {
            String responseStr = HttpClientUtils.doPost(xhsConfig.getReportOfflineAccountUrl, JsonUtils.toJson(params), headers);
            if (StringUtils.isEmpty(responseStr)){
                return null;
            }
            JSONObject responseJson = new JSONObject(responseStr);
            if (responseJson.getInt("code") != 0 && !responseJson.getBoolean("success")){
                log.error("查询小红书账户层级离线报表数据失败,{}", responseJson);
                return null;
            }
            JSONObject data = responseJson.getJSONObject("data");
            if (data == null){
                return null;
            }
            JSONArray jsonArray = data.getJSONArray("data_list");
            Long totalCount = data.getLong("total_count");
            xhsReportOfflineAccountPageRespVo.setTotal(totalCount);
            List<XhsReportOfflineAccountRespVo> list = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++){
                XhsReportOfflineAccountRespVo xhsReportOfflineAccountRespVo = new XhsReportOfflineAccountRespVo();
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                xhsReportOfflineAccountRespVo.setAdvertiserId(advertiserId);
                xhsReportOfflineAccountRespVo.setTime(jsonObject.getString("time"));
                xhsReportOfflineAccountRespVo.setFee(jsonObject.getString("fee"));
                list.add(xhsReportOfflineAccountRespVo);
            }
            xhsReportOfflineAccountPageRespVo.setList(list);
            return xhsReportOfflineAccountPageRespVo;
        } catch (IOException e) {
            log.error("查询小红书离线账户数据异常",e);
           return null;
        }
    }
}

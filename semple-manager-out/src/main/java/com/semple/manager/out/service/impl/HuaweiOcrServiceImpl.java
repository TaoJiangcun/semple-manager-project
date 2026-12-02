package com.semple.manager.out.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.config.OutConfig;
import com.semple.manager.out.constants.OutBaseConstant;
import com.semple.manager.out.service.HuaweiOcrService;
import com.semple.manager.out.vo.resp.HuaWeiOcrInvoiceDateRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: HuaweiOcrServiceImpl
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/24 19:45
 * @Version: 1.0
 */
@Service
@Slf4j
public class HuaweiOcrServiceImpl implements HuaweiOcrService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private OutConfig outConfig;

    @Override
    public String getToken() {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            // {\"auth\":{\"identity\":{\"methods\":[\"password\"],\"password\":{\"user\":{\"name\":\"api\",\"password\":\"Yml8866.\",\"domain\":{\"name\":\"hid_j9ess1usdqqd_e7\"}}}},\"scope\":{\"project\":{\"name\":\"cn-east-3\"}}}}
            String requestBody = "{\"auth\":{\"identity\":{\"methods\":[\"password\"],\"password\":{\"user\":{\"name\":\""+outConfig.huaweiApiUserName+"\",\"password\":\""+outConfig.huaweiApiPassword+"\",\"domain\":{\"name\":\""+outConfig.huaweiApiDomainName+"\"}}}},\"scope\":{\"project\":{\"name\":\"cn-north-4\"}}}}";
            String result = HttpClientUtils.doPostOcr(outConfig.huaweiGetTokenUrl, requestBody, headers);
            redisUtils.set(OutBaseConstant.HuaWeiApiTokenKey, result, 86400);
            return result;
        } catch (IOException e) {
            log.error("获取华为token失败", e);
            return "";
        }
    }

    @Override
    public HuaWeiOcrInvoiceDateRespVo invoiceDataExtraction(String data, String url) {
        if (!redisUtils.exists(OutBaseConstant.HuaWeiApiTokenKey)) {
            this.getToken();
        }
        String token = redisUtils.get(OutBaseConstant.HuaWeiApiTokenKey);
        Map<String, String> headers = new HashMap<>();
        headers.put("X-Auth-Token", token);
        headers.put("Content-Type", "application/json");
        Map<String, String> requestBody = new HashMap<>();
        if (StringUtils.hasLength(data)){
            requestBody.put("image", data);
        } else {
            requestBody.put("url", url);
        }
        String d = JsonUtils.toJson(requestBody);
        try {
            String result = HttpClientUtils.doPost(outConfig.huaWeiOcrVatInvoiceUrl, d, headers);
            JSONObject dataJson = new JSONObject(result);
            if (!dataJson.has("result")){
                log.error("发票数据为空{}", result);
                return null;
            }
            JSONObject rJson = dataJson.getJSONObject("result");
            HuaWeiOcrInvoiceDateRespVo huaWeiOcrInvoiceDateRespVo = new HuaWeiOcrInvoiceDateRespVo();
            huaWeiOcrInvoiceDateRespVo.setTitle(rJson.getString("title"));
            huaWeiOcrInvoiceDateRespVo.setType(rJson.getString("type"));
            huaWeiOcrInvoiceDateRespVo.setNumber(rJson.getString("number"));
            huaWeiOcrInvoiceDateRespVo.setBuyerName(rJson.getString("buyer_name"));
            huaWeiOcrInvoiceDateRespVo.setBuyerId(rJson.getString("buyer_id"));
            huaWeiOcrInvoiceDateRespVo.setSellerName(rJson.getString("seller_name"));
            huaWeiOcrInvoiceDateRespVo.setSellerId(rJson.getString("seller_id"));
            huaWeiOcrInvoiceDateRespVo.setSubtotalAmount(rJson.getString("subtotal_amount"));
            huaWeiOcrInvoiceDateRespVo.setSubtotalTax(rJson.getString("subtotal_tax"));
            huaWeiOcrInvoiceDateRespVo.setTotal(rJson.getString("total"));
            return huaWeiOcrInvoiceDateRespVo;
        } catch (IOException e) {
           log.error("华为OCR发票数据提取失败", e);
        }
        return null;
    }

}

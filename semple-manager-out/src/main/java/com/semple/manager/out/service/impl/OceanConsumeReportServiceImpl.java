package com.semple.manager.out.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.semple.manager.base.vo.req.OceanConsumeReqVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.out.service.OceanConsumeReportService;
import com.semple.manager.utils.util.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/6/17 18:24
 * @description: 巨量消耗实现类
 */
@Service
@Slf4j
public class OceanConsumeReportServiceImpl implements OceanConsumeReportService {

    @Autowired
    private BaseConfig baseConfig;


    @Override
    public String queryByAcctIdAndAdvertiserIds(OceanConsumeReqVo oceanConsumeReqVo) {

        Integer pageSize = 100;

        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json");
        header.put("Access-Token", oceanConsumeReqVo.getAccessToken());

        Map<String, Object> paramJson = new HashMap<>();
        paramJson.put("agent_id", oceanConsumeReqVo.getAcctId());
        paramJson.put("start_date", oceanConsumeReqVo.getQueryDay());
        paramJson.put("end_date", oceanConsumeReqVo.getQueryDay());

        JSONObject data = this.getData(header, paramJson, 1, pageSize, 0);
        Integer total = data.getJSONObject("page_info").getInt("total_number");
        if (total == 0) {
            return null;
        }
        JSONArray jsonArray = data.getJSONArray("list");
        if (total > pageSize) {
            //计算总页数
            int totalPages = (int) Math.ceil((double) total / pageSize);
            for (int pageIndex = 2; pageIndex <= totalPages; pageIndex++) {
                data = this.getData(header, paramJson, pageIndex, pageSize, 0);
                jsonArray.addAll(data.getJSONArray("list"));
            }
        }
        return JSONUtil.toJsonStr(jsonArray);
    }

    /**
     * 获取数据
     * @param header
     * @param paramJson
     * @param pageIndex
     * @param pageSize
     * @return
     */
    public JSONObject getData(Map<String, String> header, Map<String, Object> paramJson, Integer pageIndex, Integer pageSize, Integer tally) {
        paramJson.put("page", pageIndex);
        paramJson.put("page_size", pageSize);

        try {
            log.info("开始调用接口获取巨量消耗报表，入参：{}", JSONUtil.toJsonStr(paramJson));
            if (tally > 0) {
                log.info("重试第{}次", tally);
            }
            String sendResult = HttpClientUtils.doPost(baseConfig.consumeReportUrl, JSONUtil.toJsonStr(paramJson), header);
            JSONObject jsonObject = new JSONObject(sendResult);
            Integer code = jsonObject.getInt("code");
            if (ObjectUtil.equals(code, 50000)) {
                //失败重试3次
                if (tally >= 3) {
                    log.error("重试次数耗尽！code：{}，message：{}", code, jsonObject.getStr("message"));
                    throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), jsonObject.getStr("message"));
                }
                Thread.sleep(300);
                tally++;
                return getData(header, paramJson, pageIndex, pageSize, tally);
            } else if (code != 0) {
                log.error("获取巨量消耗报表异常！code：{}，message：{}", code, jsonObject.getStr("message"));
                throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), jsonObject.getStr("message"));
            }
            return jsonObject.getJSONObject("data");
        } catch (IOException e) {
            log.error("获取巨量消耗报表异常！异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取巨量消耗报表异常");
        } catch (InterruptedException e) {
            log.error("获取巨量消耗报表异常！异常信息：{}", ExceptionUtils.getThrowables(e));
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取巨量消耗报表异常");
        }
    }
}

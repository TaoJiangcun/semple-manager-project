package com.semple.manager.hotmaterialderive.controller;


import com.semple.manager.hotmaterialderive.annotation.PreAuthorize;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAdvAllRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialAdvertiserService;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import com.semple.manager.utils.util.ThreadPoolUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/adv/")
@Slf4j
public class HotMaterialAdvertiserController {


    @Autowired
    private HotMaterialAdvertiserService advertiserService;

    @PreAuthorize(prems = "material:queryList")
    @GetMapping("/queryAll")
    public Result<List<QueryAdvAllRespVo>> queryAll(@RequestParam("agentId") Long agentId) {
        return Result.success(advertiserService.queryAll(agentId));
    }


    @GetMapping("/synAgentAdvertiser")
    public Result synAgentAdvertiser(@RequestParam("corporateId") Long corporateId) {
        ThreadPoolUtil.getPool().execute(() ->advertiserService.synAgentAdvertiser(corporateId));
        return Result.success();
    }

    @GetMapping("/synAdvertiserMaterial")
    public Result synAdvertiserMaterial(@RequestParam("corporateId") Long corporateId) {
        advertiserService.synAdvertiserMaterial(corporateId);
        return Result.success();
    }

    @RequestMapping(value = "/pushAdvMaterialMsg",method = { RequestMethod.GET, RequestMethod.POST })
    public Map<String, Object> pushAdvMaterialMsg(HttpServletRequest request,
                                                  @RequestParam(value = "challenge", defaultValue = "0") int challenge,
                                                  @RequestParam(value = "event", defaultValue = "") String event) throws IOException {
        Map<String, Object> baseResp = new HashMap<>();
        // 处理 verify 事件
        if (null != event && event.equals("verify_webhook")) {
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 200);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp",response);
            baseResp.put("challenge", challenge);
            return baseResp;
        }else {
            // 数据处理流程...
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            // 直接构造 JSONObject
            JSONObject msgJson = new JSONObject(sb.toString());
            log.info("pushAdvMaterialMsg:{}", JsonUtils.toJson(msgJson));
        }
        return baseResp;
    }
}

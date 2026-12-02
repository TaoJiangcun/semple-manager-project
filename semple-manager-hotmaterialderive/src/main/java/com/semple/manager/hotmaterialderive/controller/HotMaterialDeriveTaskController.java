package com.semple.manager.hotmaterialderive.controller;


import com.semple.manager.hotmaterialderive.annotation.PreAuthorize;
import com.semple.manager.hotmaterialderive.req.vo.QueryTaskReqVo;
import com.semple.manager.hotmaterialderive.req.vo.SubmitDeriveTaskReqVo;
import com.semple.manager.hotmaterialderive.req.vo.TaskStatusMsgReqVo;
import com.semple.manager.hotmaterialderive.req.vo.UploadMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.DeriveTaskRespVo;
import com.semple.manager.hotmaterialderive.service.HotMaterialDeriveTaskService;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/task/")
@Slf4j
public class HotMaterialDeriveTaskController {


    @Autowired
    private HotMaterialDeriveTaskService hotMaterialDeriveTaskService;

    /***
     *
     * @param reqVo
     * @param corporateId
     * @return
     */
    @PreAuthorize(prems = "material:queryList")
    @PostMapping("/find/page")
    public Result<DeriveTaskRespVo> findPage(@RequestBody QueryTaskReqVo reqVo, @RequestHeader(value = "corporateId") Long corporateId) {
        return Result.success(hotMaterialDeriveTaskService.findPage(reqVo,corporateId));
    }


    /***
     * 删除
     * @param id
     * @return
     */

    @GetMapping("/delete/{ids}")
    public Result<Integer>  delete(@PathVariable("ids") String ids){
        List<String> idList = Arrays.asList(ids.split(","));
        List<Long> longList = idList.stream()
                .map(Long::parseLong)
                .collect(Collectors.toList());
        return Result.success(hotMaterialDeriveTaskService.delete(longList));
    }


    /***
     *
     * @return
     */
    @PostMapping("/submit")
    public Result  submitDeriveTask(@RequestBody SubmitDeriveTaskReqVo reqVo,@RequestHeader(value = "corporateId") Long corporateId){
        hotMaterialDeriveTaskService.submitDeriveTask(reqVo,corporateId);
        return Result.success();
    }


    /****
     * 接收任务状态消息
     * @param reqVo
     * @return
     */
    @RequestMapping(value = "/taskStatusMsg",method = { RequestMethod.GET, RequestMethod.POST })
    public Map<String, Object> taskStatusMsg(HttpServletRequest request,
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
        }else{
            // 数据处理流程...
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            // 直接构造 JSONObject
            JSONObject accountViolationDetailsPushReqVo1 = new JSONObject(sb.toString());
            log.info("accountViolationDetailsPushReqVo1:{}", JsonUtils.toJson(accountViolationDetailsPushReqVo1));
            String messageId = accountViolationDetailsPushReqVo1.getString("message_id");
            String dataJson = accountViolationDetailsPushReqVo1.getString("data");
            JSONObject dataJsonObject = new JSONObject(dataJson);
            log.info("dataJsonObject:{}", JsonUtils.toJson(dataJsonObject));
            JSONObject contentJson = new  JSONObject(dataJsonObject.getString("content"));
            hotMaterialDeriveTaskService.taskStatusMsg(contentJson, messageId);
        }
        return baseResp;
    }


    @PostMapping("/batchUpload")
    public Result batchUpload(@RequestBody UploadMaterialReqVo reqVo){
        hotMaterialDeriveTaskService.upload(reqVo);
        return Result.success();
    }
 }

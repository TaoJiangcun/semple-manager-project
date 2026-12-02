package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.AccountViolationDetails;
import com.semple.manager.base.bean.ocean.RiskPromotionListRespVo;
import com.semple.manager.base.bean.vo.ExportPointsAccountInfoRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.AdvertriserAcctPointsAccountInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.AccountViolationDetailsService;
import com.semple.manager.base.vo.req.MaterialStatusReqVo;
import com.semple.manager.base.vo.req.QueryPointsAccountInfoReqVo;
import com.semple.manager.base.vo.resp.AccountViolationDetailCountRespVo;
import com.semple.manager.base.vo.resp.PointsAccountInfo;
import com.semple.manager.utils.util.OceanSpiAuthTokenUtil;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年06月16日 14:29
 * @description
 */
@Slf4j
@RestController
@RequestMapping("/accountViolationDetails")
public class AccountViolationDetailsController {
    @Autowired
    private BaseConfig baseConfig;
    @Autowired
    private AccountViolationDetailsService accountViolationDetailsService;
    @Autowired
    private AdvertriserAcctPointsAccountInfoExportServiceImpl pointsAccountInfoExportService;

    @RequestMapping(value = "/push/{agentId}", method = {RequestMethod.GET, RequestMethod.POST})
    public Map<String, Object> pushAccountViolationDetails(HttpServletRequest request,
                                                           @PathVariable Long agentId,
                                                           @RequestParam(value = "challenge", defaultValue = "0") int challenge,
                                                           @RequestParam(value = "event", defaultValue = "") String event) throws IOException {

        Map<String, Object> baseResp = new HashMap<>();
        // 处理 verify 事件
        if (null != event && event.equals("verify_webhook")) {
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 200);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp", response);
            baseResp.put("challenge", challenge);
            return baseResp;
        } else if (null != event && event.equals("test")) {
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
            accountViolationDetailsService.pushAccountViolationDetails(agentId, accountViolationDetailsPushReqVo1);
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 0);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp", response);
            baseResp.put("challenge", 0);
            return baseResp;
        } else {
            // 数据接收，验证消息
            OceanSpiAuthTokenUtil.InputStreamCacher cacher = new OceanSpiAuthTokenUtil.InputStreamCacher(request.getInputStream());
            boolean isValidToken = OceanSpiAuthTokenUtil.isValidToken(baseConfig.pushAccountViolationDetailsKey, cacher, request.getHeader("X-Open-Signature"));
            if (!isValidToken) {
                Map<String, Object> response = new HashMap<>();
                response.put("StatusCode", 400);
                response.put("StatusMessage", "invalid token");
                baseResp.put("BaseResp", response);
                baseResp.put("challenge", 0);
                return baseResp;
            }
            // 数据处理流程...
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(cacher.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            // 直接构造 JSONObject
            JSONObject accountViolationDetailsPushReqVo1 = new JSONObject(sb.toString());
            accountViolationDetailsService.pushAccountViolationDetails(agentId, accountViolationDetailsPushReqVo1);
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 0);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp", response);
            baseResp.put("challenge", 0);
            return baseResp;
        }

    }

    @RequestMapping(value = "/pushScoreDisposal/{agentId}", method = {RequestMethod.GET, RequestMethod.POST})
    public Map<String, Object> pushScoreDisposal(HttpServletRequest request,
                                                 @PathVariable Long agentId,
                                                 @RequestParam(value = "challenge", defaultValue = "0") int challenge,
                                                 @RequestParam(value = "event", defaultValue = "") String event) throws IOException {

        Map<String, Object> baseResp = new HashMap<>();
        // 处理 verify 事件
        if (null != event && event.equals("verify_webhook")) {
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 200);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp", response);
            baseResp.put("challenge", challenge);
            return baseResp;
        } else if (null != event && event.equals("test")) {
            // 数据处理流程...
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            // 直接构造 JSONObject
            JSONObject scoreDisposalPushReqVo = new JSONObject(sb.toString());
            accountViolationDetailsService.pushScoreDisposal(agentId, scoreDisposalPushReqVo);
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 0);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp", response);
            baseResp.put("challenge", 0);
            return baseResp;
        } else {
            // 数据接收，验证消息
            OceanSpiAuthTokenUtil.InputStreamCacher cacher = new OceanSpiAuthTokenUtil.InputStreamCacher(request.getInputStream());
            boolean isValidToken = OceanSpiAuthTokenUtil.isValidToken(baseConfig.pushScoreDisposalKey, cacher, request.getHeader("X-Open-Signature"));
            if (!isValidToken) {
                Map<String, Object> response = new HashMap<>();
                response.put("StatusCode", 400);
                response.put("StatusMessage", "invalid token");
                baseResp.put("BaseResp", response);
                baseResp.put("challenge", 0);
                return baseResp;
            }
            // 数据处理流程...
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(cacher.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            // 直接构造 JSONObject
            JSONObject scoreDisposalPushReqVo = new JSONObject(sb.toString());
            accountViolationDetailsService.pushScoreDisposal(agentId, scoreDisposalPushReqVo);
            Map<String, Object> response = new HashMap<>();
            response.put("StatusCode", 0);
            response.put("StatusMessage", "ok");
            baseResp.put("BaseResp", response);
            baseResp.put("challenge", 0);
            return baseResp;
        }
    }

    @GetMapping("/syncAccountViolationDetails")
    public Result<Boolean> syncAccountViolationDetails() {
        accountViolationDetailsService.syncAccountViolationDetails();
        return Result.success(true);
    }

    @GetMapping("/queryPointsAccountInfo")
    @PreAuthorize(prems = "adv:queryPointsAccountInfo")
    public Result<Page<PointsAccountInfo>> queryPointsAccountInfo(@RequestHeader Long corporateId, QueryPointsAccountInfoReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(accountViolationDetailsService.queryPointsAccountInfo(reqVo));
    }

    @GetMapping("/export/queryPointsAccountInfo")
    @PreAuthorize(prems = "adv:queryPointsAccountInfo:export")
    public Result<Boolean> exportPointsAccountInfo(@RequestHeader Long corporateId,
                                                   @RequestHeader String userId,
                                                   QueryPointsAccountInfoReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(pointsAccountInfoExportService.executeExport(reqVo, ExportTypeEnum.POINTS_ACCOUNT_INFO_LIST, userId, ExportPointsAccountInfoRecordVo.class, ExportSourceTypeEnum.OCEAN));

    }

    /**
     * @author feilong
     * @date 2025/9/24 18:14
     * @description 风控账户详情接口
     */
    @GetMapping("/find/page")
    public Result<Page<AccountViolationDetails>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex") Integer pageIndex,
            @RequestParam(value = "pageSize") Integer pageSize,
            @RequestParam(value = "advertiserId") Long advertiserId,
            @RequestParam(value = "illegalType", required = false) Integer illegalType,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "eventId", required = false) Long eventId) {
        return Result.success(accountViolationDetailsService.findPage(corporateId, pageIndex, pageSize, advertiserId, illegalType, status, eventId));
    }

    @GetMapping("/getAccountViolationDetailCount")
    public Result<AccountViolationDetailCountRespVo> getAccountViolationDetailCount(@RequestHeader Long corporateId, @RequestParam(value = "advertiserId") Long advertiserId) {
        return Result.success(accountViolationDetailsService.getAccountViolationDetailCount(corporateId, advertiserId));
    }

    @PostMapping("/disableMaterialStatus")
    public Result<Boolean> disableMaterialStatus(@RequestHeader("corporateId") Long corporateId, @RequestBody MaterialStatusReqVo materialStatusReqVo) {
        return Result.success(accountViolationDetailsService.disableMaterialStatus(corporateId, materialStatusReqVo.getAdvertiserId(), materialStatusReqVo.getPromotionId(), materialStatusReqVo.getMaterialId()));
    }

    @PostMapping("/deletedMaterialStatus")
    public Result<Boolean> deletedMaterialStatus(@RequestHeader("corporateId") Long corporateId, @RequestBody MaterialStatusReqVo materialStatusReqVo) {
        return Result.success(accountViolationDetailsService.deletedMaterialStatus(corporateId, materialStatusReqVo.getAdvertiserId(), materialStatusReqVo.getPromotionId(), materialStatusReqVo.getMaterialId()));
    }

    // 获取违规素材列表
    @GetMapping("/getRiskPromotionList")
    public Result<List<RiskPromotionListRespVo>> getRiskPromotionList(@RequestHeader("corporateId") Long corporateId,
                                                                      @RequestParam(value = "advertiserId") Long advertiserId,
                                                                      @RequestParam(value = "promotionId") Long promotionId,
                                                                      @RequestParam(value = "materialId") Long materialId) {
        return Result.success(accountViolationDetailsService.getRiskPromotionList(corporateId,advertiserId, promotionId, materialId));
    }

    @GetMapping("/checkUnAppealViolation")
    public Result<Boolean> checkUnAppealViolation() {
        return Result.success(accountViolationDetailsService.checkUnAppealViolation());
    }

}

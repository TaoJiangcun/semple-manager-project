package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.OneStopAuthInfo;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className OneStopAuthInfoController
 * @date 2024/7/29
 * @description 一站式授权控制器
 */
@RestController
@RequestMapping("/oneStopAuth")
public class OneStopAuthInfoController {

    @Autowired
    private OneStopAuthInfoService oneStopAuthInfoService;

    @PostMapping
    @PreAuthorize(prems = "oneStopAuth:add")
    public Result<Long> insert(@RequestHeader String userId, @Valid @RequestBody OneStopAuthInfo oneStopAuthInfo) {
        return Result.success(oneStopAuthInfoService.insert(userId, oneStopAuthInfo));
    }

    @PutMapping("/{id}")
    @PreAuthorize(prems = "oneStopAuth:update")
    public Result<String> update(
            @RequestHeader String userId,
            @PathVariable Long id,
            @Valid @RequestBody OneStopAuthInfo oneStopAuthInfo
    ) {
        if (!oneStopAuthInfoService.update(userId, id, oneStopAuthInfo)) {
            return Result.error();
        }
        return Result.success();
    }

    @GetMapping("/auth/{id}")
    @PreAuthorize(prems = "oneStopAuth:auth")
    public Result<String> auth(@RequestHeader String userId, @PathVariable Long id) {
        return Result.success(oneStopAuthInfoService.auth(userId, id));
    }

    @PutMapping("/update/authStatusCode")
    public Result<String> updateAuthStatusCode(
            @RequestParam("agentId") Long agentId,
            @RequestParam("authUser") String authUser,
            @RequestParam("authTypeCode") String authTypeCode,
            @RequestParam("authStatusCode") String authStatusCode
    ) {
        if (!oneStopAuthInfoService.updateAuthStatusCode(agentId, authUser, authTypeCode, authStatusCode)) {
            return Result.error();
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "oneStopAuth:findPage")
    public Result<Page<OneStopAuthInfoRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "accountOwner", required = false) String accountOwner) {
        return Result.success(oneStopAuthInfoService.findPage(corporateId, pageIndex, pageSize, accountOwner));
    }

    /***
     * @author feilong
     * @description //根据代理商id和授权类型查询授权信息
     * @date 2024/8/15 下午5:48
     * @param agentId
     * @param authTypeCode
     * @return * @return {@link Result<List<OneStopAuthInfoRespVo>> }
     **/
    @GetMapping("/find/agentIdAndAuthTypeCode")
    public Result<List<OneStopAuthInfoRespVo>> findAgentIdAndAuthTypeCode(
            @RequestParam("agentId") Long agentId,
            @RequestParam("authTypeCode") String authTypeCode
    ) {
        return Result.success(oneStopAuthInfoService.findByAgentIdAndAuthTypeCode(agentId, authTypeCode));
    }

    /**
     * 修改授权信息（授权账号、账号所属人）
     * @return
     */
    @PostMapping("/updateAuthInfo")
    public Result<Boolean> updateAuthInfo(@RequestBody OneStopAuthInfo oneStopAuthInfo) {
        return Result.success(oneStopAuthInfoService.updateAuthInfo(oneStopAuthInfo));
    }

    /**
     * 小红书app下拉列表
     * @param agentId
     * @return
     */
    @GetMapping("/queryXhsAppTypeList")
    public Result<List<String>> queryXhsAppTypeList(Long agentId) {
        return Result.success(oneStopAuthInfoService.queryXhsAppTypeList(agentId));
    }

    /**
     * 根据appId查询小红书secret
     * @param appId
     * @return
     */
    @GetMapping("/querySecretByAppId")
    public Result<String> querySecretByAppId(String appId) {
        XhsAppConfigInfo xhsAppConfigInfo = oneStopAuthInfoService.querySecretByAppId(appId);
        if (xhsAppConfigInfo==null){
            return Result.success();
        }else{
            return Result.success(xhsAppConfigInfo.getSecret());
        }
    }

    /**
     * 更新小红书一站式授权状态码
     * @return
     */
    @GetMapping("/changeAuthStatusCode")
    public Result<Boolean> changeAuthStatusCode(String appId, String authStatusCode, @RequestParam(required = false) String acctId, @RequestParam(required = false) String virtualSellerId) {
        return Result.success(oneStopAuthInfoService.changeAuthStatusCode(appId, authStatusCode, acctId, virtualSellerId));
    }

}

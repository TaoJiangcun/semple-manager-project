package com.semple.manager.out.controller.feishu;

import com.semple.manager.common.service.feishu.FeishuAuthService;
import com.semple.manager.out.vo.req.FeiShuGetAppAccessToken;
import com.semple.manager.out.vo.req.FeiShuGetUserAccessToken;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * packageName com.semple.manager.out.controller.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuAuthController
 * @date 2024/7/16
 * @description 飞书鉴权
 */
@RestController
@RequestMapping("feishu/auth/")
public class FeiShuAuthController {
    @Autowired
    private FeishuAuthService feishuAuthService;
    @PostMapping("appAccessToken")
    public Result<Map<String, Object>> getAppAccessToken(@RequestBody FeiShuGetAppAccessToken req){
        return Result.success(feishuAuthService.getAppAccessToken(
                req.getAppId(),
                req.getAppSecret()
        ));
    }


    @PostMapping("userAccessToken")
    public Result<Map<String, String>> getUserAccessToken(@RequestBody FeiShuGetUserAccessToken req){
        Map<String,String> token = feishuAuthService.getUserAccessToken(
                req.getAppAccessToken(),
                req.getCode()
        );
        return Result.success(token);
    }

    @PostMapping("refreshAccessToken")
    public Result<Map<String, String>> refreshAccessToken(@RequestBody FeiShuGetUserAccessToken req){
        Map<String,String> token = feishuAuthService.refreshUserAccessToken(
                req.getAppAccessToken(),
                req.getRefreshAccessToken()
        );
        return Result.success(token);
    }

    @PostMapping("userInfo")
    public Result<FeiShuUserInfoRespVo> userInfo(@RequestBody FeiShuGetUserAccessToken req){
        FeiShuUserInfoRespVo loginUserInfo = feishuAuthService.getLoginUserInfo(
                req.getAccessToken()
        );
        return Result.success(loginUserInfo);
    }

    @GetMapping("batchRefreshAppAccessToken")
    public Result<String> batchRefreshAppAccessToken(){
        feishuAuthService.BatchRefreshAppAccessToken();
        return Result.success("任务执行成功");
    }
    @GetMapping("batchRefreshUserAccessToken")
    public Result<String> batchRefreshUserAccessToken(){
        feishuAuthService.BatchRefreshUserAccessToken();
        return Result.success("任务执行成功");
    }

    @GetMapping("batchRefreshTenantAccessToken")
    public Result<String> batchRefreshTenantAccessToken(){
        feishuAuthService.BatchRefreshTenantAccessToken();
        return Result.success("任务执行成功");
    }

}

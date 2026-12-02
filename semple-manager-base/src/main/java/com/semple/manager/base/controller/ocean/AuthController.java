package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.AuthService;
import com.semple.manager.base.vo.req.FeiShuLoginReqVo;
import com.semple.manager.base.vo.resp.LoginRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className LoginController
 * @date 2024/7/16
 * @description
 */
@RestController
@RequestMapping("auth/")
public class AuthController {
    @Autowired
    private AuthService authService;

    /***
     * @author feilong
     * @description // 飞书登录时调用
     * @date  2024/7/17 下午5:47
     * @param req
     * @return * @return {@link Result<LoginRespVo> }
     **/
    @PostMapping("feishu/login")
    public Result<LoginRespVo> feishuLogin(@RequestHeader(value = "user-agent") String userAgent, @RequestBody FeiShuLoginReqVo req) {
        return Result.success(authService.FeiShuLogin(userAgent, req));
    }

    /***
     * @author feilong
     * @description // token过期时刷新token使用
     * @date  2024/7/17 下午5:47
     * @param refreshToken
     * @return * @return {@link Result< LoginRespVo> }
     **/
    @PostMapping("/refreshToken")
    public Result<LoginRespVo> feishuRefresh(
            @RequestHeader(value = "user-agent") String userAgent,
            @RequestHeader("refreshToken") String refreshToken,
            @RequestHeader("corporateId") String corporateId)
    {
        return Result.success(authService.RefreshToken(userAgent, Long.parseLong(corporateId), refreshToken));
    }

    /***
     * @author feilong
     * @description //飞书登出时调用
     * @date  2024/7/17 下午5:48
     * @return * @return {@link Result<String> }
     **/
    @PostMapping("feishu/logout")
    public Result<String> feishuLogout(@RequestHeader(value = "user-agent") String userAgent, @RequestHeader Long corporateId, @RequestHeader String userId) {
        authService.FeiShuLogout(userAgent, corporateId, userId);
        return Result.success("退出成功");
    }

}

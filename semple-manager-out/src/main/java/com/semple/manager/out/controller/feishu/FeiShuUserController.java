package com.semple.manager.out.controller.feishu;

import com.semple.manager.common.service.feishu.FeiShuUserService;
import com.semple.manager.out.vo.req.FeiShuGetUserInfo;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * packageName com.semple.manager.out.controller.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuUserController
 * @date 2024/7/16
 * @description 飞书用户信息
 */
@RestController
@RequestMapping("feishu/user/")
public class FeiShuUserController {
    @Autowired
    private FeiShuUserService feiShuUserService;
    @PostMapping("info")
    public Result<FeiShuUserInfoRespVo> getUserByID(@RequestBody FeiShuGetUserInfo params){
        FeiShuUserInfoRespVo userInfo = feiShuUserService.getUserInfo(
                params.getOpenId(),
                params.getUserAccessToken()
        );
        return Result.success(userInfo);
    }
}

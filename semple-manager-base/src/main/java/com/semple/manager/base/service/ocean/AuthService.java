package com.semple.manager.base.service.ocean;

import com.semple.manager.base.vo.req.FeiShuLoginReqVo;
import com.semple.manager.base.vo.resp.LoginRespVo;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface LoginService
 * @date 2024/7/16
 * @description 登录服务
 */
public interface AuthService {

    /***
     * @author feilong
     * @description //通过第三方飞书登录
     * @date  2024/7/18 下午2:19
     * @param req
     * @return * @return {@link LoginRespVo }
     **/
    LoginRespVo FeiShuLogin(String userAgent, FeiShuLoginReqVo req);

    /***
     * @author feilong
     * @description // 刷新平台用户token
     * @date  2024/7/18 下午2:20
     * @param corporateId
     * @param refreshToken
     * @return * @return {@link LoginRespVo }
     **/
    LoginRespVo RefreshToken(String userAgent, Long corporateId, String refreshToken);

    /***
     * @author feilong
     * @description //飞书退出登录
     * @date  2024/7/18 下午2:23
     * @param corporateId
     * @param userId
     * @return * @return {@link boolean }
     **/
    boolean FeiShuLogout(String userAgent, Long corporateId, String userId);

}

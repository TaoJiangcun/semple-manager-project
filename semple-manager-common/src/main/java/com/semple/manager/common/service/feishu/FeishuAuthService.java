package com.semple.manager.common.service.feishu;

import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import org.json.JSONObject;

import java.util.Map;

/**
 * @ClassName FeishuAuthService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/30 18:37
 * @Version 1.0
 */
public interface FeishuAuthService {




    /***
     *
     * @author aofaming
     * @date 2024/5/30 19:33


     */
    Map<String, Object>  getTenantAccessToken(String appid, String appSecret);



    /***
     * @author feilong
     * @description //获取应用token
     * @date  2024/7/16 上午9:49
     * @param appid
     * @param appSecret
     * @return * @return {@link java.lang.String }
     **/
    Map<String, Object> getAppAccessToken(String appid, String appSecret);

    /***
     * @author feilong
     * @description // 获取飞书用户token
     * @date  2024/7/16 上午10:06
     * @param appAccessToken
     * @param code
     * @return * @return {@link Map<String, String> }
     **/
    Map<String, String> getUserAccessToken(String appAccessToken, String code);

    /***
     * @author feilong
     * @description // 刷新用户token
     * @date  2024/7/16 上午10:18
     * @param appAccessToken
     * @param refreshToken
     * @return * @return {@link Map< String, String> }
     **/
    Map<String, String> refreshUserAccessToken(String appAccessToken, String refreshToken);


    /***
     * @author feilong
     * @description //获取登录用户信息
     * @date  2024/7/18 下午2:15
     * @param userAccessToken
     * @return * @return {@link FeiShuUserInfoRespVo }
     **/
    FeiShuUserInfoRespVo getLoginUserInfo(String userAccessToken);

    /***
     * @author feilong
     * @description //批量刷新应用token
     * @date  2024/7/18 下午2:18
     **/
    void BatchRefreshAppAccessToken();

    /***
     * @author feilong
     * @description //刷新飞书用户token
     * @date  2024/7/18 下午2:27
     **/
    void BatchRefreshUserAccessToken();

    void BatchRefreshTenantAccessToken();
}

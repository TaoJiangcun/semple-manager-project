package com.semple.manager.common.service.feishu;

import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import org.json.JSONObject;

import java.util.Map;

/**
 * packageName com.semple.manager.common.service.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuUserServcie
 * @date 2024/7/16
 * @description TODO
 */

public interface FeiShuUserService {
    /***
     * @author feilong
     * @description //获取单个用户信息
     * @date  2024/7/16 下午3:23
     * @param openUserId
     * @param userAccessToken
     * @return * @return {@link Map< String, Object> }
     **/
    FeiShuUserInfoRespVo getUserInfo(String openUserId, String userAccessToken);
}

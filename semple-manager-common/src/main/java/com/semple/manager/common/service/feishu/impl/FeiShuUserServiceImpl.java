package com.semple.manager.common.service.feishu.impl;

import com.semple.manager.common.config.FeishuConfig;
import com.semple.manager.common.service.feishu.FeiShuUserService;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 * packageName com.semple.manager.common.service.feishu.impl
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuUserServiceImpl
 * @date 2024/7/16
 * @description TODO
 */
@Slf4j
@Service
public class FeiShuUserServiceImpl implements FeiShuUserService {
    @Autowired
    private FeishuConfig feishuConfig;
    @Override
    public FeiShuUserInfoRespVo getUserInfo(String openUserId,String userAccessToken) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer "+userAccessToken);
        try {
            String result = HttpClientUtils.doGet(String.format(feishuConfig.getUserInfoUrl, openUserId), headers);
            JSONObject resultJson = new JSONObject(result);
            int respCode =resultJson.getInt("code");
            String msg =resultJson.getString("msg");
            if(respCode == 0) {
                JSONObject user = resultJson.getJSONObject("data").getJSONObject("user");
                FeiShuUserInfoRespVo feiShuUserInfoRespVo = new FeiShuUserInfoRespVo();
                feiShuUserInfoRespVo.setOpenID(user.getString("open_id"));
                if (user.getInt("gender") == 0 || user.getInt("gender") == 3) {
                    feiShuUserInfoRespVo.setGender("CONFIDENTIALITY");
                } else if (user.getInt("gender") == 1) {
                    feiShuUserInfoRespVo.setGender("MALE");
                } else if (user.getInt("gender") == 2) {
                    feiShuUserInfoRespVo.setGender("FEMALE");
                }
                feiShuUserInfoRespVo.setName(user.getString("name"));
                feiShuUserInfoRespVo.setEmail(user.getString("email"));
                feiShuUserInfoRespVo.setMobile(user.getString("mobile").substring(3));
                feiShuUserInfoRespVo.setAvatarUrl(user.getJSONObject("avatar").getString("avatar_origin"));
                List<String> deptIdList = new ArrayList<>();
                if (user.has("department_ids")){
                    for (int i = 0; i < user.getJSONArray("department_ids").length(); i++) {
                        deptIdList.add(user.getJSONArray("department_ids").getString(i));
                    }
                }
                feiShuUserInfoRespVo.setDeptIdList(deptIdList);
                if (user.has("leader_user_id")){
                    feiShuUserInfoRespVo.setLeaderOpenID(user.getString("leader_user_id"));
                }
                return feiShuUserInfoRespVo;
            }
            log.error("获取用户信息错误code{},msg{}", respCode, msg);
        } catch (IOException e) {
            log.error("获取用户信息异常e {}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }
}

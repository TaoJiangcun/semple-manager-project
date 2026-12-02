package com.semple.manager.out.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName GetAccessTokenRespVo
 * @Description 巨量广告获取accessToken 返回vo
 * @Author aofaming
 * @Date 2023/12/4 17:27
 * @Version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetAccessTokenRespVo implements Serializable {

    /**access_toke**/
    private String accessToke;

    /**refresh_token**/
    private String refreshToken;

    /**access_token剩余有效时间,单位(秒)**/
    private Integer exipreIn;

    /**refresh_token剩余有效时间,单位(秒)**/
    private Integer refreshTokenExpiresIn;
}

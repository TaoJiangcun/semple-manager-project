package com.semple.manager.base.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className LoginRespVo
 * @date 2024/7/16
 * @description 登录返回值
 */
@Data
@AllArgsConstructor
public class LoginRespVo implements Serializable {
    private String accessToken;
    private String refreshToken;
}

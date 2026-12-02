package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuGetUserAccessToken
 * @date 2024/7/16
 * @description TODO
 */
@Data
public class FeiShuGetUserAccessToken implements Serializable {
    private String Code;
    private String refreshAccessToken;
    private String accessToken;
    private String appAccessToken;
}

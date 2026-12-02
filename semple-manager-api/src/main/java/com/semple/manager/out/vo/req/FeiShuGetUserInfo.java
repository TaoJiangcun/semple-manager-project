package com.semple.manager.out.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.out.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuGetUserInfo
 * @date 2024/7/16
 * @description TODO
 */
@Data
public class FeiShuGetUserInfo implements Serializable {
    private String openId;
    private String userAccessToken;
}

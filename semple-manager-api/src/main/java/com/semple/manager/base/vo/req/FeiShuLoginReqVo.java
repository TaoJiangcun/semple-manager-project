package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuLoginReqVo
 * @date 2024/7/16
 * @description 登录参数
 */
@Data
public class FeiShuLoginReqVo implements Serializable {
    // 授权码
    private String code;

    private Long corporateId;
}

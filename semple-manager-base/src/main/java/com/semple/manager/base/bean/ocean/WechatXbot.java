package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/***
 * 企微xbot
 */
@Data
public class WechatXbot extends BaseEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String wechatUserId;

    private String wechatName;

    private String wechatAvatar;

    private String name;

    private String ip;

    private String port;

    private String callbackUrl;

    private Long corporateId;

    private String guid;

    private Integer clientId;
}

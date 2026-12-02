package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class XbotChangeRecordRespVo implements Serializable {


    private Long id;


    private String wechatUserId;

    private String wechatUserName;

    private String wechatUserAvatar;

    /**新机器人企微userid**/
    private String newWechatUserId;

    /**新机器人企微用户名称**/
    private String newWechatUserName;

    /**新机器人企微用户头像**/
    private String newWechatUserAvatar;

    /**
     * xbot name
     **/
    private String name;

    /**
     * 更换成功
     **/
    private Integer successNum;

    /**
     * 更换失败
     **/
    private Integer failNum;

    /**
     * 执行状态 1 执行中 ，2 执行失败，3 执行成功
     **/
    private String  execStatusStr;


    private Integer execStatus;


    private String createBy;

    private String createTime;
}

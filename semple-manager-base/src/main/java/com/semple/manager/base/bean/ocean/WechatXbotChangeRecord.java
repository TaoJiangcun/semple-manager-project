package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class WechatXbotChangeRecord extends BaseEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long xbotId;

    /**机器人企微userid**/
    private String wechatUserId;

    private String wechatUserName;

    private String wechatUserAvatar;

    /**新机器人企微userid**/
    private String newWechatUserId;

    /**新机器人企微用户名称**/
    private String newWechatUserName;

    /**新机器人企微用户头像**/
    private String newWechatUserAvatar;

    /**xbot name**/
    private String name;

    /**更换成功**/
    private Integer successNum;

    /**更换失败**/
    private Integer failNum;

    /**执行状态 1 执行中 ，2 执行失败，3 执行成功 4.部分成功部分失败**/
    private Integer execStatus;
}

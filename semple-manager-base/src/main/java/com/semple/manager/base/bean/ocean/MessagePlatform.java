package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className MessageType
 * @date 2024/6/28
 * @description TODO
 */
@Data
public class MessagePlatform implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 消息类型名称
    @NotBlank(message = "消息平台编码不可为空")
    private String messagePlatformCode;

    @Version
    private Integer version;
    @TableLogic
    private Integer deleted;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
}

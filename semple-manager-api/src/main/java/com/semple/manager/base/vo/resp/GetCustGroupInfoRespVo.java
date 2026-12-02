package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerGroupInfo
 * @date 2024/6/28
 * @description TODO
 */

@Data
public class GetCustGroupInfoRespVo {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 客户id
    private  String custId;

    // 客户消息类型id
    private String messagePlatformCode;

    // 群名称
    private String groupName;

    // 群id
    private String groupId;

    private Integer clientId;

    private String guid;

    private String wechatUserId;

    private String ip;
}

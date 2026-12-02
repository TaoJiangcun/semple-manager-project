package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName SystemTagInfo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 17:50
 * @Version 1.0
 */
@Data
public class SystemTagInfo extends BaseEntity implements Serializable {



    //id
    @TableId(type= IdType.AUTO)
    private Long id;
    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //系统标签名称
    private String systemTagName;

}

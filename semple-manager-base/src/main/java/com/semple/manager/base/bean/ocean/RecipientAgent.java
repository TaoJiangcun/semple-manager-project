package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName RecipientAgent
 * @Description 收款账户代理商关联表
 * @Author aofaming
 * @Date 2024/8/2 15:52
 * @Version 1.0
 */
@Data
public class RecipientAgent extends BaseEntity{

    @TableId(type = IdType.AUTO)
    private Long id;

    //收款账户id
    private Long recipientId;


    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
}

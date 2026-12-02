package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName ApplyAdvertiser
 * @Description 开户申请广告账户关联表
 * @Author aofaming
 * @Date 2024/8/13 16:03
 * @Version 1.0
 */
@Data
public class ApplyAdvertiser extends BaseEntity {


    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //广告账户
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    //申请id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long applyId;

}

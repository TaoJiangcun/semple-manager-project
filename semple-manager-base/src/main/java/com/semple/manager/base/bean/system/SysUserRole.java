package com.semple.manager.base.bean.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

/**
 * @ClassName SysUserRole
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/15 18:39
 * @Version 1.0
 */
@Data
public class SysUserRole extends BaseEntity {


    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;


}

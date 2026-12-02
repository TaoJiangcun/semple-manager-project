package com.semple.manager.base.bean.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

/**
 * @ClassName SysRoleDept
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/15 18:53
 * @Version 1.0
 */
@Data
public class SysRoleDept extends BaseEntity {


    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    private String deptId;
}

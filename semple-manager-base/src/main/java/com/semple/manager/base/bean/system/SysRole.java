package com.semple.manager.base.bean.system;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

/**
 * @ClassName SysRole
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/10 14:45
 * @Version 1.0
 */
@Data
public class SysRole  extends BaseEntity {


    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;

    /**公司id**/
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /** 角色名称 */
    private String roleName;

    /** 角色权限 */
    private String roleKey;

    /** 角色排序 */
    private Integer roleSort;
}

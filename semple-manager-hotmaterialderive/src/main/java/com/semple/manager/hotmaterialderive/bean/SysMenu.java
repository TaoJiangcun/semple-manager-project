package com.semple.manager.hotmaterialderive.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ClassName SysMenu
 * @Description 菜单表
 * @Author aofaming
 * @Date 2024/7/10 14:46
 * @Version 1.0
 */
@Data
public class SysMenu extends BaseEntity {


    /** 菜单ID */
    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;

    /** 菜单名称 */
    private String menuName;

    /** 父菜单名称 */
    private String parentName;

    /** 父菜单ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    /** 显示顺序 */
    private Integer orderNum;

    /** 路由地址 */
    private String path;

    /** 路由地址key */
    private String pathKey;

    /** 类型（M目录 C菜单 F按钮） */
    private String menuType;

    /**备注**/
    private String remark;

    /**权限标识**/
    private String perms;


    private String dataSelection;

}

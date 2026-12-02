package com.semple.manager.base.vo.resp;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.node.INode;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/4 11:33
 * @description: 菜单树
 */
@Data
public class MenuTreeRespVo implements INode<MenuTreeRespVo> {

    /** 菜单ID */
    @TableId(type= IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;

    /** 菜单名称 */
    private String menuName;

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

    //子菜单及功能
    private List<MenuTreeRespVo> children;

    /**
     * 是否有子孙节点
     */
    private Boolean hasChildren;

    @Override
    public List<MenuTreeRespVo> getChildren() {
        if (CollectionUtil.isEmpty(this.children)) {
            this.children = new ArrayList<>();
        }
        return this.children;
    }

    public Boolean getHasChildren() {
        if (CollectionUtil.isEmpty(this.children)) {
            return false;
        }
        return true;
    }

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
}

package com.semple.manager.base.vo.resp;

import cn.hutool.core.collection.CollectionUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.node.INode;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2026/3/3 14:01
 * @description: 菜单权限
 */
@Data
public class MenuPermissionRespVo implements INode<GetMenusRespVo> {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 父ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    /**
     * 父级名称
     */
    private String parentName;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 数据权限筛选标识
     */
    private String dataSelection;

    /**
     * 菜单类型（M目录 C菜单 F按钮）
     */
    private String menuType;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 菜单是否选中
     */
    private Boolean menuSelect;

    /**
     * 超管全选 0:无权限  3:查看全部
     */
    private Integer isSelect;

    /**
     * 子菜单及功能
     */
    private List<MenuPermissionRespVo> children;

    /**
     * 是否有子孙节点
     */
    private Boolean hasChildren;


    /**
     * 数据权限选择下拉
     */
    private List<Map<String, String>> dataSelectArr;

    /**
     * 数据权限选中的value
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer selectPermission;


    @Override
    public List<MenuPermissionRespVo> getChildren() {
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
}

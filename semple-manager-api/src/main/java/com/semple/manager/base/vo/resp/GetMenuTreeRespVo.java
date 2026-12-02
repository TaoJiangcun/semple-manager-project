package com.semple.manager.base.vo.resp;

import cn.hutool.core.collection.CollectionUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.node.INode;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName GetMenuTreeRespVo
 * @Description 获取菜单树接口
 * @Author aofaming
 * @Date 2024/7/16 10:17
 * @Version 1.0
 */
@Data
public class GetMenuTreeRespVo implements INode<GetMenuTreeRespVo> {

    /**
     * 菜单ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long menuId;

    /**
     * 菜单名称
     */
    private String menuName;


    /**
     * 路由地址key
     */
    private String pathKey;

    /**
     * 类型（M目录 C菜单 F按钮）
     */
    private String menuType;


    /***
     * 子菜单
     * @author aofaming
     * @date 2024/7/16 10:35
       * @param null 
       
     */
    private List<GetMenuTreeRespVo> children;

    /**
     * 是否有子孙节点
     */
    private Boolean hasChildren;

    @Override
    public List<GetMenuTreeRespVo> getChildren() {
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

    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
}

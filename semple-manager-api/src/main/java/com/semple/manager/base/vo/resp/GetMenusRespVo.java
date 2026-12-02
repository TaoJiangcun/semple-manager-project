package com.semple.manager.base.vo.resp;

import cn.hutool.core.collection.CollectionUtil;
import com.semple.manager.node.INode;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ClassName GetMenusRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/12 11:00
 * @Version 1.0
 */
@Data
public class GetMenusRespVo implements INode<GetMenusRespVo> {


    //菜单名称
    private String label;

    //菜单key
    private String value;

    //菜单类型
    private String menuType;


    //数据权限选中的value
    private String isSelect;

    //数据权限选择下拉
    private List<Map<String,String>> dataSelectArr;

    //子菜单及功能
    private List<GetMenusRespVo> children;

    /**
     * 是否有子孙节点
     */
    private Boolean hasChildren;

    @Override
    public List<GetMenusRespVo> getChildren() {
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

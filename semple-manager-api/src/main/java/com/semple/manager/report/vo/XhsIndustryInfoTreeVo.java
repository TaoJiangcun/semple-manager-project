package com.semple.manager.report.vo;

import cn.hutool.core.collection.CollectionUtil;
import com.semple.manager.node.INodeString;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/10 9:28
 * @description: 小红书行业分类树
 */
@Data
public class XhsIndustryInfoTreeVo implements INodeString<XhsIndustryInfoTreeVo> {

    /**
     * 子菜单
     */
    private List<XhsIndustryInfoTreeVo> children;

    /**
     * 是否有子孙节点
     */
    private Boolean hasChildren;

    @Override
    public List<XhsIndustryInfoTreeVo> getChildren() {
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

    private String parentId;

    private String id;

    private String name;
}

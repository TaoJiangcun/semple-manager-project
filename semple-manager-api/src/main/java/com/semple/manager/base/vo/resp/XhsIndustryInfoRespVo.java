package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/9/9 17:42
 * @description: 小红书行业分类
 */
@Data
public class XhsIndustryInfoRespVo {

    /**
     * ID
     */
    private String id;

    /**
     * 名称
     */
    private String name;

    /**
     * 父id
     */
    private String parentId;

    /**
     * 节点名称
     */
    private String parentName;
}

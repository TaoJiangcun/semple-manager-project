package com.semple.manager.base.bean.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zengzhewen
 * @date 2025/5/28 10:20
 * @description: 字段信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColumnInfoVo {

    /**
     * 字段名
     */
    private String columnName;

    /**
     * 字段描述
     */
    private String describe;

    /**
     * 是否图片
     */
    private Boolean isImage;

    /**
     * 类型
     */
    private Class<?> clazz;
}

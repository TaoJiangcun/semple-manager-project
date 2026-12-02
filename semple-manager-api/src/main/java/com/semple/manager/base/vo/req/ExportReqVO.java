package com.semple.manager.base.vo.req;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/1/1 15:18
 * @description: 导出接口入参
 */
@Data
@AllArgsConstructor
public class ExportReqVO {

    /**
     * 页码
     */
    private Integer pageIndex;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 参数对象
     * cn.hutool.json.JSONUtil.toJsonStr(Object)转化而来
     * 用的时候 JSONUtil.toBean(reqVO.getJsonParam(), Class.class)
     */
    private String jsonParam;
}

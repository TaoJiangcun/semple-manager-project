package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/10/22 9:09
 * @description: 飞书下拉框接口入参
 */
@Data
public class FeishuSelectReqVo {

    /**
     * 内部 ID（推荐使用 employee_id 参数传入用户 ID）
     */
    private String user_id;

    /**
     * 用户的 user_id
     */
    private String employee_id;

    /**
     *
     */
    private String token;

    /**
     * 联动选项参数
     */
    private Map<String, String> linkage_params;

    /**
     * 分页标记，第一次请求不填
     */
    private String page_token;

    /**
     * 搜索关键词，只对设置了支持模糊、分页搜索的数据源有效。
     */
    private String query;

    /**
     * 语言环境，只对设置了支持模糊、分页搜索
     */
    private String locale;


}

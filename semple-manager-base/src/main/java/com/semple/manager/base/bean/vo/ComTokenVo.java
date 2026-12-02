package com.semple.manager.base.bean.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 收款关联信息请求参数
 */
@Data
public class ComTokenVo implements Serializable {
    private String user_id;
    private String employee_id;
    private Map<String,String> linkage_params;
    private String token;
    private String page_token;
    private String query;
    private String locale;

    // 账户类型(退款时对公对私都要获取)
    private String accountType;
}

package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryLittleRedBookAcctApplyReqVo
 * @Description 查询小红书开户申请请求参数vo
 * @Author aofaming
 * @Date 2024/7/1 13:43
 * @Version 1.0
 */
@Data
public class QueryLittleRedBookAcctApplyReqVo implements Serializable {

    // 第几页
    @NotBlank(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotBlank(message = "每页条数不能为空")
    private Integer pageSize;

    //所属客户
    private String custId;

    //客户负责人
    private String responsId;

    //代理商
    private String agentCode;
}

package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryAdvAcctReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/2 15:42
 * @Version 1.0
 */
@Data
public class QueryAdvAcctReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    /**
     * 模糊参数：账号id、账号名称、账号主体
     */
    private String filterParam;

    /**
     * 所属客户
     */
    private String custId;

    /**
     * 公司id
     */
    @NotNull(message = "公司id不能为空")
    private Long corporateId;

    /**
     * 账户id
     */
    private Long advertiserId;

    /**
     * 运营平台（用于区分 巨量、小红书等，目前前端写死）
     */
    @NotBlank(message = "运营平台不能为空")
    private String plaftormId;

    //账户类型
    private Long acctTypeId;
    //系统标签ID
    private Long systemTagId;

    /**
     * 代理商列表
     */
    @JsonIgnore
    private List<Long> agents;

    private Long agentId;
}

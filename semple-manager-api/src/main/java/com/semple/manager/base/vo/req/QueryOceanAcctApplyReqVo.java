package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryOceanAcctApplyReqVo
 * @Description 查询巨量开户申请请求参数 vo
 * @Author aofaming
 * @Date 2024/7/1 13:42
 * @Version 1.0
 */
@Data
public class QueryOceanAcctApplyReqVo implements Serializable {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    //所属客户
    private String custId;

    //客户负责人
    private String responsId;

    //代理商
    private Long agentId;

    //账户分类
    private String acctTypeId;

    //行业分类
    private String industryTypeId;

    //系统标签
    private Long systemTagId;

    List<Long> agents;





}

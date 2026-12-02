package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName UpdateAdvAcctInfoReqVo
 * @Description 批量更新广告账户信息请求vo
 * @Author aofaming
 * @Date 2024/7/2 17:36
 * @Version 1.0
 */
@Data
public class UpdateBatchAdvAcctInfoReqVo implements Serializable {

    private List<Long> ids;

    @NotEmpty(message = "广告账户所属客户不能为空")
    private String custId;

    // 查询广告账户的选项,1:查询全部账户，2:筛选账户 3：指定账户
    private Integer option;

    /**
     * 指定id,录入时换行
     */
    private String idStr;

    //代理商
    private Long agentId;

    private String editCustId;

    //系统标签
    private Long systemTagId;

    //一级行业id
    private Long firstIndustryId;

    //二级行业id
    private Long secondIndustryId;
}

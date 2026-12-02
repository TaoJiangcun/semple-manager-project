package com.semple.manager.out.vo.req;


import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName OceanAdRechargeReqVo
 * @Description 巨量千川充值vo
 * @Author aofaming
 * @Date 2023/12/5 10:33
 * @Version 1.0
 */
@Data
public class OceanQianchuanRechargeReqVo implements Serializable {


    /**用户ID**/
    @NotBlank(message = "用户ID不能为空")
    private String userId;

//    /**用户ID**/
//    @ApiModelProperty(value = "用户ID",required = true)
//    @NotBlank(message = "部门负责人用户ID不能为空")
//    private String departmentUserId;

    /**广告主id**/
    @NotNull(message = "广告主ID不能为空")
    private Long advertiserId;


    /**代理商类型**/
    @NotBlank(message = "代理商类型不能为空")
    private String agentType;

    /**转账金额**/
    @NotNull(message = "转账金额不能为空")
    private BigDecimal amount;

    @NotNull(message = "广告主名称不能为空")
    private String advertiserName;


}

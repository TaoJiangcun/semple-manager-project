package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName RecharegReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2023/12/13 16:51
 * @Version 1.0
 */
@Data
public class RecharegReqVo  implements Serializable {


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

    private String recordId;
}

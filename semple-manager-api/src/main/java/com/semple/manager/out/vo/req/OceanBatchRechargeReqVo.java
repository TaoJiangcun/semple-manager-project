package com.semple.manager.out.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName OceanAdBatchRechargeReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2023/12/13 16:50
 * @Version 1.0
 */
@Data
public class OceanBatchRechargeReqVo implements Serializable {



    /**用户ID**/
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    /**充值实体vo**/
    private List<RecharegReqVo> list;
}

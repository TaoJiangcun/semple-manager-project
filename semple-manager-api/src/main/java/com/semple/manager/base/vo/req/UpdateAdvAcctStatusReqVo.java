package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UpdateAdvAcctStatusReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 11:10
 * @Version 1.0
 */
@Data
public class UpdateAdvAcctStatusReqVo implements Serializable {

    @NotNull(message = "状态必填")
    private Integer acctStatus;
}

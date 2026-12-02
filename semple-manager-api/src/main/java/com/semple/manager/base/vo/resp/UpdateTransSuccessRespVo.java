package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName UpdateTransSuccessRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 17:01
 * @Version 1.0
 */
@Data
public class UpdateTransSuccessRespVo implements Serializable {

    //备款账户名称
    private String reserveName;

    //备款账户余额
    private BigDecimal reserveAmount;
}

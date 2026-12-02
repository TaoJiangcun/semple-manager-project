package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName GetNoTransferOrTransferIngReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/22 10:43
 * @Version 1.0
 */

@Data
public class GetNoTransferOrTransferIngReqVo  implements Serializable {


    private String agent;

    private String accountType;
}

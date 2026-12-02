package com.semple.manager.base.vo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName QueryAdvertiserAcctInfoVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/28 17:11
 * @Version 1.0
 */
@Data
public class QueryAllAdvAcctReqVo implements Serializable {

    //账户名称
    private String advertiserName;

    //账户id
    private String advertiserId;

    //账户主体
    private String advertiserSubject;
}

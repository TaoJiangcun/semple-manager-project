package com.semple.manager.data.vo.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;

@Data
public class AddXhsAcctsReqVo implements Serializable {

    @NotEmpty(message = "广告账户不可为空")
    private String accts;

    private String platform;

    private String agentType;
}

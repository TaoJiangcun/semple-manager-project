package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;


@Data
public class AddWechatXbotReqVo implements Serializable {


    @NotBlank(message = "xbot 名称不能为空")
    private String name;

    @NotBlank(message = "Xbot IP不能为空")
    private String ip;

    @NotBlank(message = "Xbot ID不能为空")
    private Integer clientId;
}

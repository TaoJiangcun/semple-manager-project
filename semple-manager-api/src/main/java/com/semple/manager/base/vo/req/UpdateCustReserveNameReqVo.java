package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UpdateCustReserveNameReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/26 14:26
 * @Version 1.0
 */
@Data
public class UpdateCustReserveNameReqVo implements Serializable {

    @NotBlank(message = "名称不可为空")
    private String name;
}

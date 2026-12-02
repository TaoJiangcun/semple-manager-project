package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddSystemTagInfoReqVo
 * @date 2024/8/7
 * @description TODO
 */
@Data
public class AddSystemTagInfoReqVo implements Serializable {
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    //系统标签名称
    @NotEmpty(message = "系统标签名称不能为空")
    private List<String> systemTagNames;
}

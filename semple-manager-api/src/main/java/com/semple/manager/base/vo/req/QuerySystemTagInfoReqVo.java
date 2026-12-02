package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryPlatformInfoReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:15
 * @Version 1.0
 */
@Data
public class QuerySystemTagInfoReqVo implements Serializable {


    // 第几页
    @NotBlank(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotBlank(message = "每页条数不能为空")
    private Integer pageSize;
}

package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryPayRecordApproveListReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/5 14:56
 * @Version 1.0
 */
@Data
public class QueryPayRecordApproveListReqVo implements Serializable {

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;
}

package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author zengzhewen
 * @date 2025/5/27 17:51
 * @description: 修改日志分页入参
 */
@Data
public class SysModifyLogReqVo {

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 类型 {link ModifyTypeEnum}
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

    /**
     * 关联id
     */
    private Long relationId;

    /**
     * 营销平台
     */
    private String platformId;

    /**
     * 操作人
     */
    private String userId;

    /**
     * 操作时间
     */
    private String startTime;

    /**
     * 操作时间
     */
    private String endTime;

    /**
     * 分页参数
     */
    private Integer pageIndex;

    /**
     * 分页参数
     */
    private Integer pageSize;

}

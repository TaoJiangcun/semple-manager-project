package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/7/28 15:13
 * @description: 批量编辑客户
 */
@Data
public class BatchUpdateCustomerInfoReqVo {

    /**
     * ID列表
     */
    @NotEmpty(message = "客户id不能为空")
    private List<String> ids;

    /**
     * 商务id
     */
    private String businessId;

    /**
     * 负责人id
     */
    private String responsId;

    /**
     * 媒介id
     */
    private String mediumId;
}

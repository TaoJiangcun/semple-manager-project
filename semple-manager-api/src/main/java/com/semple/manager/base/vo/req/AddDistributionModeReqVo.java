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
 * @className AddDistributionModeReqVo
 * @date 2024/8/7
 * @description 新增投放形式
 */
@Data
public class AddDistributionModeReqVo implements Serializable {

    // 账户分类id
    @NotNull(message = "账户分类不能为空")
    private Long acctTypeId;

    @NotEmpty(message = "投放形式名不能为空")
    private List<String> distributionModeNames;

}

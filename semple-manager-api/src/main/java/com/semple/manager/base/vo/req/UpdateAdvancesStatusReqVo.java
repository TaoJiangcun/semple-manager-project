package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * @author longfei
 * @classname UpdateAdvancesStatusReqVo
 * @date 2024-10-17 22:27
 * @description TODO
 */
@Data
public class UpdateAdvancesStatusReqVo implements Serializable {
    @NotNull(message = "id不能为空")
    private Long id;
    private String remark;
}

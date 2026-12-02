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
 * @className UpdateBatchRebateInfoReqVo
 * @date 2024/7/3
 * @description TODO
 */
@Data
public class UpdateBatchRebateInfoReqVo implements Serializable {
    @NotNull(message = "更新内容不可为空")
    private UpdateRebateInfoReqVo rebateUpdate;

    @NotEmpty(message = "更新列表不可为空")
    private List<UpdateRebateInfoReqVo> rebateInfos;
}

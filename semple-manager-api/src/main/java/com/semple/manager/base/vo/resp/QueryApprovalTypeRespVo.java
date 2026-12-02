package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryApprovalTypeRespVo
 * @date 2024/8/6
 * @description TODO
 */
@Data
public class QueryApprovalTypeRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String approvalTypeName;
    private String platformName;
    private String platformId;
}

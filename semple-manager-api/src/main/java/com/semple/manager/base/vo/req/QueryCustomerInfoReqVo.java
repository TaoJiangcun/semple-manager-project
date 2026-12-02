package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className QueryCustomerInfo
 * @date 2024/7/5
 * @description TODO
 */

@Data
public class QueryCustomerInfoReqVo implements Serializable {
    private String custName;

    //客户类型id
    private String  custTypeCode;

    // 打款类型id
    private Long paymentTypeId;

    // 客户媒介id
    private String mediumId;

    // 客户所属公司id
    private Long corporateId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
    private Date endTime;

    @NotNull(message = "分页索引不可为空")
    private Integer pageIndex;
    @NotNull(message = "分页大小不可为空")
    private Integer pageSize;
}

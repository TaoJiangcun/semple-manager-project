package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryCustomerGroupCount
 * @date 2024/7/11
 * @description TODO
 */
@Data
public class QueryCustomerTypeGroupCountRespVo implements Serializable {
    private Long count;
    private String custType;
    private String custTypeCode;
}

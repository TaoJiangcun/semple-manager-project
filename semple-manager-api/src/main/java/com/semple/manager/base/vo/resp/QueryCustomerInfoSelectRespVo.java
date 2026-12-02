package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className QueryCustomerInfoSelectRespVo
 * @date 2024/9/6
 * @description 客户信息选择器返回值
 */
@Data
public class QueryCustomerInfoSelectRespVo implements Serializable {
    private String id;
    private String custName;
    // 客户标识
    private String custMarker;
    private String tagStr;
    private List<String> tags;
}

package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年09月01日 17:21
 * @description 小红书子账户信息
 */
@Data
public class XhsReportOfflineAccountPageRespVo {
    private Long total;
    private List<XhsReportOfflineAccountRespVo> list;
}

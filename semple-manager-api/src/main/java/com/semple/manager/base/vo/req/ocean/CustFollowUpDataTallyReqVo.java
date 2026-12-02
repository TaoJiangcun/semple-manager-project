package com.semple.manager.base.vo.req.ocean;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/1/16 10:20
 * @description:
 */
@Data
public class CustFollowUpDataTallyReqVo extends PageReqVo {

    /**
     * 公司id
     */
    private Long corporateId;

    /**
     * 日期类型 昨日:1  本周:3  本月:4  自定义:5
     * 最大日期昨天
     */
    private Integer dateType;

    /**
     * 指标类型 1:新增商机数、2:已开户主体、3:已充值主体、4:已消耗主体、5:已充值金额、6:已消耗金额
     */
    private Integer quotaType;

}

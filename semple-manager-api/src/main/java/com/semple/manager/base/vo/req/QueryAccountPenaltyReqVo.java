package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author feilong
 * @date 2025年08月04日 17:01
 * @description
 */
@Data
public class QueryAccountPenaltyReqVo {
    private Integer approvalStatus;
    private String custId;
    private String advertiserName;
    private Long corporateId;
    private Integer pageIndex;
    private Integer pageSize;

}

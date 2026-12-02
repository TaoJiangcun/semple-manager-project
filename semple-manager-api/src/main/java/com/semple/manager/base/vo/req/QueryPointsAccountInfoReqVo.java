package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年06月20日 10:34
 * @description
 */
@Data
public class QueryPointsAccountInfoReqVo {
    private Long corporateId;
    private Long custId;
    private Long agentId;
    private String advertiserName;
    private Long responsId;
    private Integer pageIndex;
    private Integer pageSize;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endTime;
    }

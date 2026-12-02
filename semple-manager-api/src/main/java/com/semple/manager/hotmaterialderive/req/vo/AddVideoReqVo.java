package com.semple.manager.hotmaterialderive.req.vo;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;


@Data
public class AddVideoReqVo {

    private Long agentId;

    private Long acctTypeId;

    private String accts;

    private Long advertiserId;
}

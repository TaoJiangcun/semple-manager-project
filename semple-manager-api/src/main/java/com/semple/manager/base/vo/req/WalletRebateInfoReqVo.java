package com.semple.manager.base.vo.req;

import lombok.Data;
import java.util.List;

@Data
public class WalletRebateInfoReqVo {


    private Integer pageIndex;

    private Integer pageSize;

    private Long corporateId;

    private Long custId;

    private String effectiveStatus;

    private String id;


    private List<String> effectiveStatusList;
}

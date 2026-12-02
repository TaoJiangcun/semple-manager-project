package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年03月13日 9:47
 * @description
 */
@Data
public class WalletTransRecordExportReqVo {
    private Long corporateId;
    private Integer tranType;
    private Integer tranStatus;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date tranStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date tranEndTime;
    private String custId;
    private Long acctTypeId;
    private String tranInWalletName;
    private String tranOutWalletName;
    private String transNo;
    private Integer orderType;
    private Integer pageIndex;
    private Integer pageSize;

    private List<Long> agentIds;
}

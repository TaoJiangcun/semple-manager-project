package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.utils.enums.TransferTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/2/26 15:27
 * @description: 查询转账记录入参
 */
@Data
public class QueryTransferInfoReqVo {

    /**
     * 代理商账户id，acct_type_info表acct_id
     */
    @NotNull(message = "代理商账户id不能为空")
    private Long acctId;

    /**
     * 转账单号
     */
    @NotBlank(message = "转账单号不能为空")
    private String transferSerial;

    /**
     * 转账日期 yyyy-MM-dd
     */
    @NotBlank(message = "转账日期不能为空")
    private String queryDateStr;

    /**
     * 转账类型 {@link TransferTypeEnum#getCode()}
     */
    @NotBlank(message = "转账类型不能为空")
    private String transferType;

    /**
     * 目标账户id列表，仅用在转账场景，没查到充值记录的时候，计算充值记录信息需要指定资金账户id
     * key：转出账户id+转入账户id
     * value：广告账户对应的资金账户id（充值转账取收款账户，充值转打款账户）
     */
    private Map<String, String> targetAccountIdMap;

    /**
     * 创建人
     */
    @JsonIgnore
    private String userId;

    /**
     * 公司ID
     */
    private Long corporateId;

}

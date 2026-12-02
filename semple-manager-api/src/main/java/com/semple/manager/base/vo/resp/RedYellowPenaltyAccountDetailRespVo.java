package com.semple.manager.base.vo.resp;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 选中原账户扣罚记录后的表单回填信息及可选资金账户。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RedYellowPenaltyAccountDetailRespVo extends RedYellowPenaltyAccountOptionRespVo {

    /**
     * 当前客户下未删除的资金账户；最终可用余额在提交时实时校验。
     */
    private List<ReserveAccount> reserveAccounts;

    /**
     * 红黄牌扣罚表单可选择的客户资金账户。
     *
     * @author  huyao
     * @date    2026/10/27
     */
    @Data
    public static class ReserveAccount {

        /**
         * 资金账户 ID，作为新增请求的 custReserveAcctId 使用。
         */
        private String id;

        /**
         * 资金账户名称。
         */
        private String name;
    }
}

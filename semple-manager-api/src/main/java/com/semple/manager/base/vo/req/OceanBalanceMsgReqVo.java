package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class OceanBalanceMsgReqVo implements Serializable {

    private List<AdvBalanceMsgReqVo>  advBalanceWarn;

    private List<WalletBalanceReqVo> walletBalanceWarn;
}

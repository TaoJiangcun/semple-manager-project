package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class GetWalletInfosReqVo implements Serializable {

    private List<Long>  walletIds;
}

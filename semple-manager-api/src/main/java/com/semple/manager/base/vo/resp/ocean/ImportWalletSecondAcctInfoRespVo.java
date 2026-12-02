package com.semple.manager.base.vo.resp.ocean;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/12/3 14:33
 * @description: 导入巨量二代钱包
 */
@Data
public class ImportWalletSecondAcctInfoRespVo {

    /**
     * 钱包名称
     */
    @ExcelColumn(title = "钱包名称", value = 0)
    private String walletName;

    /**
     * 钱包id
     */
    @ExcelColumn(title = "钱包id", value = 1)
    private String walletId;

    /**
     * 所属客户名称
     */
    @ExcelColumn(title = "所属客户名称", value = 2)
    private String custName;

    /**
     * 所属代理商名称
     */
    @ExcelColumn(title = "所属代理商名称", value = 3)
    private String agentName;

    /**
     * 账户分类 (1:巨量千川  2:巨量广告  3:巨量本地推)
     */
    @ExcelColumn(title = "账户分类", value = 4)
    private String acctType;

    /**
     * 标签（1:品牌 2:白牌）
     */
    @ExcelColumn(title = "标签", value = 5)
    private String tag;

}

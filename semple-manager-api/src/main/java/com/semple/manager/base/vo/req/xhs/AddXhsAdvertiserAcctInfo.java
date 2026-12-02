package com.semple.manager.base.vo.req.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月18日 18:10
 * @description
 */
@Data
public class AddXhsAdvertiserAcctInfo {
    // 子账户名称
    @NotBlank(message = "子账户名称不能为空")
    private String subAdvertiserName;

    // 子账户id
    @NotBlank(message = "子账户id不能为空")
    private String subAdvertiserId;

    // 投放账号id
    @NotBlank(message = "投放账号id不能为空")
    private String campaignAccountId;

    // 品牌广告主
    private String brandAdvertiser;

    // 开户主体
    private String openSubject;

    // 账户行业
    private String accountIndustry;

    private String email;

    // 代理商
    @NotNull(message = "代理商不能为空")
    private Long agentId;

    // 开户时间
    @NotNull(message = "开户时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date openTime;

    // 所属客户
    @NotBlank(message = "所属客户不能为空")
    private String custId;

    @NotNull(message = "操作类型不能为空")
    private Integer operationType;
}

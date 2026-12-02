package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddCoutomerInfoReqVo
 * @date 2024/8/12
 * @description TODO
 */
@Data
public class AddCustomerInfoReqVo implements Serializable {
    @NotBlank(message = "客户名称不可为空")
    private String custName;

    // 客户标识
    private String custMarker;

    // 客户联系电话
    @NotBlank(message ="客户联系电话不可为空")
    private String phone;

    //客户联系人
    @NotBlank(message = "客户联系人不可为空")
    private String liaison;

    //客户类型id
    @NotBlank(message = "客户类型不可为空")
    private String  custTypeCode;

    // 打款类型id
    @NotBlank(message = "打款类型不可为空")
    private String paymentTypeCode;

    // 客户商务id
    private String businessId;

    //客户负责人
    @NotBlank(message = "客户负责人不可为空")
    private String responsId;

    // 客户媒介id
    @NotBlank(message = "客户媒介不可为空")
    private String mediumId;

//    @NotNull(message = "客户所属代理商不可为空")
    private Long agentId;

    // 客户标签 1巨量、2小红书、3快手、4腾讯
    @NotNull(message = "客户标签不可为空")
    private List<String> tags;

    /**
     * 商机ID {link CustFollowUpRecord#getId()}
     */
    private Long followUpId;

    //收款账户
    private List<String> recipientIds;

    /**
     * 客户信息
     */
    private List<AddCustomerReserveAcctReqVo> customerReserveAcctList;
}

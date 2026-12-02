package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/***
 * @description: 添加运营服务结算表请求vo
 */
@Data
public class AddServiceSettleReqVo implements Serializable {


    private String id;
    /**
     * 结算开始时间
     **/
    private String settleStartTime;

    /**
     * 结算结束时间
     **/
    private String settleEndTime;


    /**计算方式 1 服务费，2 消耗+服务费**/
    private String calculateType;


    /**1 手动添加， 2 导入***/
    private String  addAdvType;

    /**所属客户**/
    private String custId;

    /**资金账户id**/
    private String customerReserveId;

    /**账户信息**/
    private List<AddSettleAdvInfoVo> advInfoList;

    /**附件地址**/
    private List<String> fileList;

    /**备注**/
    private String remark;

    /**1.提交审批，2。保存草稿***/
    private String addType;
}

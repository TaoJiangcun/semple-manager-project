package com.semple.manager.base.vo.req;

import lombok.Data;

@Data
public class UpdatePayRecordCustReqVo implements java.io.Serializable{

    private String id;

    //1.更换客户 2，取消认领
    private String optType;

    private String newCustId;
}

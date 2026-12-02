package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;


@Data
public class RpaCallbackReqVo  implements Serializable {


    private String id;


    private String message;


    private String status;


    private String order_id;


    private String transfer_time;


    private RpaTransferDetailReqVo transfer_details;
}

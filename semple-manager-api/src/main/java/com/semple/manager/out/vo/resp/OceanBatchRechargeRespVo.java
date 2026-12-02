package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName OceanBatchRechargeRespVo
 * @Description 批量充值结果实体vo
 * @Author aofaming
 * @Date 2023/12/13 18:00
 * @Version 1.0
 */
@Data
public class OceanBatchRechargeRespVo implements Serializable {

    private String code;

    private String msg;


    private String recordId;

    private String picUrl;
}

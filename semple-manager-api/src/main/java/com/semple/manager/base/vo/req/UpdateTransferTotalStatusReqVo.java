package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName UpdateTransferTotalStatusReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 17:51
 * @Version 1.0
 */
@Data
public class UpdateTransferTotalStatusReqVo implements Serializable {



    /**
     * 主键
     */
    private Integer id;


    /**
     * 转账单号
     */
    private String  transferSerial;



    /**
     * 转账状态
     */
    private String  transferStatus;


    /**
     * 转账创建时间
     */
    private String transferCreateDatetime;


    /**
     * 转账完成时间
     */
    private String transferFinishTime;



    /***
     *
     * @author aofaming
     * @date 2024/5/17 12:15
       * @param null

     */
    private List<UpdateTransferTransaStatusReqVo> updateTransaStatusList;
}

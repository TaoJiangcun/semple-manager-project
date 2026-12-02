package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName QueryCanTransferResultBean
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/14 11:41
 * @Version 1.0
 */
@Data
public class QueryCanTransferResultRespVo implements Serializable {


    private RemitterCapitalDetailRespVo remitterCapitalDetail;


    private List<PayeeTransferAmoutDetailRespVo> payeeTransferAmountDetailList;
}

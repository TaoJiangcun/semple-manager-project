package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryPayRecordRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/30 16:22
 * @Version 1.0
 */
@Data
public class QueryPayRecordRespVo implements Serializable {

    Page<QueryCustPayRecordListRespVo> page;

    BigDecimal totalAmount;
}

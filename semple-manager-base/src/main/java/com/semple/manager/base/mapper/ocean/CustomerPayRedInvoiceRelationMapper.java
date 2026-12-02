package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.CustomerPayRedInvoiceRelation;
import com.semple.manager.base.vo.resp.InvoicePayRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/19 10:18
 * @description: 打款—红票记录关联表 Mapper 接口
 */
@MapperScan
public interface CustomerPayRedInvoiceRelationMapper extends BaseMapper<CustomerPayRedInvoiceRelation> {

    /**
     * id查询（可以查已删数据）
     * @param payRecordIds
     * @return
     */
    List<CustomerPayRedInvoiceRelation> queryByPayRecordIds(@Param("payRecordIds") List<String> payRecordIds, @Param("refundTime") Date refundTime);

    /***
     * 通过打款id查询红字发票记录
     * @param payRecordId
     * @return
     */
    List<InvoicePayRecordRespVo> queryInvoiceRedByPayRecordId(@Param("payRecordIds") List<String> payRecordIds, @Param("invoiceTime") Date invoiceTime, @Param("approvalStatusCodes")List<String> approvalStatusCodes);

}

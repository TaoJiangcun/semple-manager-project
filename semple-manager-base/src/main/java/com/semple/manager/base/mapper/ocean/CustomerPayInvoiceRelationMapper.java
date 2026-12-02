package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.CustomerPayInvoiceRelation;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/19 10:18
 * @description:  打款—开票记录关联表 Mapper 接口
 */
@MapperScan
public interface CustomerPayInvoiceRelationMapper extends BaseMapper<CustomerPayInvoiceRelation> {

    @Update("update customer_pay_invoice_relation set deleted=0 where invoice_id=#{invoiceId} and deleted=1")
    boolean deleteByInvoiceId(@Param("invoiceId") Long invoiceId);

    @Select("SELECT * FROM customer_pay_invoice_relation WHERE invoice_id=#{invoiceId} and deleted=1")
    List<CustomerPayInvoiceRelation> selectByInvoiceId(@Param("invoiceId") Long invoiceId);
}

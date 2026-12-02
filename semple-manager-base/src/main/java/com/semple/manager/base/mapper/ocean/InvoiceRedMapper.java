package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.InvoiceRed;
import com.semple.manager.base.vo.resp.InvoicePayRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mybatis.spring.annotation.MapperScan;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/19 10:16
 * @description: 红字发票表 Mapper 接口
 */
@MapperScan
public interface InvoiceRedMapper extends BaseMapper<InvoiceRed> {


    /***
     * 通过打款id查询红字发票记录
     * @param payRecordId
     * @return
     */
    List<InvoicePayRecordRespVo> queryInvoiceRedByPayRecordId(@Param("payRecordIds") List<String> payRecordIds, @Param("invoiceTime") Date invoiceTime);

    /**
     * id查询（可以查已删数据）
     * @param ids
     * @return
     */
    @Select("select * from invoice_red where id = #{id}")
    InvoiceRed queryById(@Param("id") Long id);

    /**
     * id查询（可以查已删数据）
     * @param ids
     * @return
     */
    List<InvoiceRed> queryByIds(@Param("ids") List<Long> ids);

}

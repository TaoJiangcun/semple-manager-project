package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.CustomerPayRefundRelation;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/19 10:18
 * @description: 打款—退款记录关联表 Mapper 接口
 */
@MapperScan
public interface CustomerPayRefundRelationMapper extends BaseMapper<CustomerPayRefundRelation> {

    /**
     * id查询（可以查已删数据）
     * @param refundRecordId
     * @return
     */
    @Select("select * from customer_pay_refund_relation where refund_record_id = #{refundRecordId}")
    List<CustomerPayRefundRelation> queryByRefundRecordId(@Param("refundRecordId") Long refundRecordId);

}

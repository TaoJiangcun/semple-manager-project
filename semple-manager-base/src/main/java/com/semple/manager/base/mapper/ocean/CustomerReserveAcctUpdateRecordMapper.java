package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctUpdateRecord;
import com.semple.manager.base.bean.vo.CustomerReserveUpdateRecordVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.CustomerReserveUpdateRecordRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;


public interface CustomerReserveAcctUpdateRecordMapper extends BaseMapper<CustomerReserveAcctUpdateRecord> {


    @DataPermission(alias = "r", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<CustomerReserveUpdateRecordRespVo> queryList(Page page, @Param("custId") String custId, @Param("optType") Integer optType,@Param("id") String id,
                                                      @Param("corporateId") Long corporateId, @Param("approvalStatus") Integer approvalStatus);



    @DataPermission(alias = "r", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal getIncrTotalAmount(@Param("custId") String custId, @Param("optType") Integer optType, @Param("corporateId") Long corporateId);



    @DataPermission(alias = "r", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal getReduceTotalAmount(@Param("custId") String custId, @Param("optType") Integer optType, @Param("corporateId") Long corporateId);


    CustomerReserveUpdateRecordVo queryById(String id);
}
package com.semple.manager.base.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.GetCustBillReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerBillRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CustomerBillMapper extends BaseMapper<CustomerBill> {

    @DataPermission(alias = "b",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustomerBillRespVo> queryList(Page page, @Param("getCustBillReqVo") GetCustBillReqVo reqVo);
}

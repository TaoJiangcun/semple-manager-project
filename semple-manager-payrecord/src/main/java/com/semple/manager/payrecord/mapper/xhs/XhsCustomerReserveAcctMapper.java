package com.semple.manager.payrecord.mapper.xhs;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.payrecord.bean.xhs.XhsCustomerReserveAcct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/12 17:42
 * @description: 客户备款账户mapper
 */
@Mapper
public interface XhsCustomerReserveAcctMapper extends BaseMapper<XhsCustomerReserveAcct> {


    /**
     * 通过客户id 查询备款账户
     * @param custId
     * @param businessType
     * @return
     */
    List<GetCustReserveAcctRespVo> queryByCustId(@Param("custId") String custId, @Param("businessType") String businessType);
}

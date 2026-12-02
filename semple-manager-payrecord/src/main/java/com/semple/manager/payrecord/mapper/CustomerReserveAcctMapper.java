package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.payrecord.bean.CustomerReserveAcct;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * @ClassName CustomerReserveAcct
 * @Description 客户备款账户mapper
 * @Author aofaming
 * @Date 2024/7/26 11:46
 * @Version 1.0
 */
@Repository
public interface CustomerReserveAcctMapper extends BaseMapper<CustomerReserveAcct> {





    /***
     * 通过客户id 查询备款账户
     * @author aofaming
     * @date 2024/8/23 14:06
       * @param custId
       * @return List<GetCustReserveAcctRespVo>
     */
    List<GetCustReserveAcctRespVo> queryByCustId(@Param("custId") String custId,@Param("businessType") String businessType);
}

package com.semple.manager.base.mapper.ocean;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.base.vo.resp.GetReserveAcctRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerReserveAcctListRespVo;
import com.semple.manager.base.vo.resp.ocean.QueryCustReserveAcctAmountRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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




    /****
     * 查询分页
     * @author aofaming
     * @date 2024/7/29 14:48
     * @param page
     * @return Page<QueryCustomerReserveAcctListRespVo>
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustomerReserveAcctListRespVo> queryList(Page<?> page, @Param("corporateId") Long corporateId, @Param("custId") String custId, @Param("reserveAcctName") String reserveAcctName, @Param("mediumId") String mediumId, @Param("endTime") String endTime);

    /***
     * 通过客户id 查询备款账户
     * @author aofaming
     * @date 2024/8/23 14:06
       * @param custId
       * @return List<GetCustReserveAcctRespVo>
     */
    List<GetCustReserveAcctRespVo> queryByCustId(@Param("custId") String custId,@Param("businessType") String businessType);


    /***
     * 通过备款账户id备款账户可用余额
     * @author aofaming
     * @date 2024/8/27 14:01
       * @param id 
       * @return GetReserveAmoutRespVo 
     */
    GetReserveAmoutRespVo getReserveAmount(@Param("id") String id);

    
    /****
     *  通过id 增加冻结金额
     * @author aofaming
     * @date 2024/8/27 14:17
       * @param id 
     * @param amount 
       * @return int 
     */
    int updateIncrFrozenAmount(@Param("id")String id,@Param("amount") BigDecimal amount);


    /***
     * 通过id 减冻结金额
     * @author aofaming
     * @date 2024/8/27 14:25
       * @param id
 * @param amount
       * @return int
     */
    int updateReduceFrozenAmount(@Param("id")String id,@Param("amount") BigDecimal amount);
    
    
    /***
     * 通过id  扣减备款账户总金额 和 冻结金额
     * @author aofaming
     * @date 2024/8/27 14:41
     * @param id
     * @param amount
     * @return int
     */
    int updateReduceTotalAmount(@Param("id")String id,@Param("amount") BigDecimal amount);



    /***
     * 通过id  增加备款金额
     * @author aofaming
     * @date 2024/8/29 10:45
       * @param id
     * @param amount
       * @return int
     */
    int updateIncrTotalAmount(@Param("id")String id,@Param("amount") BigDecimal amount);

    /**
     * id列表查询
     * @param ids
     * @return
     */
    List<CustomerReserveAcct> queryByIds(@Param("ids") List<String> ids);

    List<QueryCustReserveAcctAmountRespVo> queryUsedAdvancesAmountByCustIds(@Param("custIds") List<String> custIds);


    GetReserveAcctRespVo getReserveAcctByRechargeId(@Param("advertiserId") Long advertiserId, @Param("agentId") Long agentId);


    GetReserveAcctRespVo getSecondReserveAcctByRechargeId(@Param("advertiserId") Long advertiserId, @Param("agentId") Long agentId);


    void  updateReserveAmount(CustomerReserveAcct customerReserveAcct);


    CustomerReserveAcct selectByIdForUpdate(@Param("id") String id);
}

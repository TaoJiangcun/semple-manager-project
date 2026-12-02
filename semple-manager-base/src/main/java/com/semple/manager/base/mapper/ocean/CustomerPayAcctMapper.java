package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerPayAcct;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryCustomerPayAcctListReqVo;
import com.semple.manager.base.vo.resp.GetPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryAllPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryCustPayAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryPayAcctRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName CustomerPayAcct
 * @Description 客户打款账户mapper
 * @Author aofaming
 * @Date 2024/7/26 11:45
 * @Version 1.0
 */
@Repository
public interface CustomerPayAcctMapper extends BaseMapper<CustomerPayAcct> {



    /***
     * 查询 客户银行卡号是否存在
     * @author aofaming
     * @date 2024/7/26 14:29
       * @param custId 
 * @param bankNo 
       * @return int 
     */
    int  queryCount(@Param("custId") String custId,@Param("bankNo") String bankNo);



    /***
     * 查询 客户银行卡号是否存在
     * @author aofaming
     * @date 2024/7/26 14:31
       * @param id
 * @param bankNo
       * @return int
     */
    int  queryCountById(@Param("id") Long id,@Param("bankNo") String bankNo);
    
    
    
    
    /***
     * 查询所有的打款账户
     * @author aofaming
     * @date 2024/8/30 11:24
       
       * @return List<QueryAllPayAcctRespVo> 
     */
    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<QueryAllPayAcctRespVo> queryAll(@Param("custId") String custId,@Param("businessType") String businessType,@Param("corporateId") Long corporateId);


    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<QueryPayAcctRespVo> queryPayAcct(@Param("custId") String custId, @Param("businessType") String businessType, @Param("corporateId") Long corporateId);




    /***
     * 查询打款列表
     * @author aofaming
     * @date 2024/7/26 16:06
       * @param page 
     * @param customerPayAcct
       * @return Page<QueryCustPayAcctListRespVo> 
     */
    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustPayAcctListRespVo>  queryList(Page<QueryCustomerPayAcctListReqVo> page,@Param("queryCustomerPayAcctListReqVo") QueryCustomerPayAcctListReqVo queryCustomerPayAcctListReqVo);




    /***
     * 根据条件查询打款账户
     * @author aofaming
     * @date 2024/8/8 11:16
       * @param customerPayAcct
       * @return CustomerPayAcct
     */
    CustomerPayAcct queryCustPayAcct(CustomerPayAcct customerPayAcct);

    /**
     * 查询客户打款账户当前名称及历史名称
     *
     * @param id 客户打款账户ID
     * @return 当前名称及历史名称列表
     */
    List<String> queryPayAcctNamesById(String id);



    /***
     * 根据主体名称查询打款账户
     * @author aofaming
     * @date 2024/8/8 11:16
       * @param list 主体名称列表
       * @return GetPayAcctRespVo
     */
    List<GetPayAcctRespVo> queryBySubjectNames(@Param("list") List<String> list,@Param("custId") String custId);
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustomerPayAcct;
import com.semple.manager.base.bean.vo.GetInvoiceAmountVo;
import com.semple.manager.base.vo.req.AddCustomerPayAcctReqVo;
import com.semple.manager.base.vo.req.QueryBySubjectNamesReqVo;
import com.semple.manager.base.vo.req.QueryCustomerPayAcctListReqVo;
import com.semple.manager.base.vo.req.UpdateCustomerPayAcctReqVo;
import com.semple.manager.base.vo.resp.GetPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryAllPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryCustPayAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryPayAcctRespVo;
import com.semple.manager.base.vo.resp.SubjectInvoiceAmountRespVo;

import java.util.List;
import java.util.Map;

/**
 * @ClassName CustomerPayAcctService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/26 11:48
 * @Version 1.0
 */
public interface CustomerPayAcctService {




    /***
     * 新增打款账户
     * @author aofaming
     * @date 2024/7/26 11:56
       * @param reqVo 
       * @return int 
     */
    int add(AddCustomerPayAcctReqVo reqVo);




    /****
     * 更新打款账户
     * @author aofaming
     * @date 2024/7/26 13:52
       * @param reqVo 
       * @return int 
     */
    int update(Long id,UpdateCustomerPayAcctReqVo reqVo);



    /***
     * 删除打款账户
     * @author aofaming
     * @date 2024/7/26 14:07
       * @param id 
       * @return int 
     */
    int delete(Long id);




    /***
     * 查询打款账户列表
     * @author aofaming
     * @date 2024/7/26 15:55
       * @param reqVo
       * @return Page<QueryCustPayAcctListRespVo>
     */
    Page<QueryCustPayAcctListRespVo>  queryList(QueryCustomerPayAcctListReqVo reqVo);





    /***
     * 查询所有的打款账户
     * @author aofaming
     * @date 2024/8/30 11:23

     * @return List<QueryAllPayAcctRespVo>
     */
    List<QueryAllPayAcctRespVo> queryAll(String custId,String businessType);


    List<QueryPayAcctRespVo> queryPayAcct(String custId, String businessType);


    List<QueryAllPayAcctRespVo> queryBusinss(String custId,String businessType);




    /***
     *
     * @author aofaming
     * @date 2024/8/2 16:59
       * @param id
       * @return CustomerPayAcct
     */
    CustomerPayAcct queryById(Long id);
    /***
     * 根据主体名称查询打款账户
     * @author aofaming
     * @date 2024/8/8 11:16
     * @param list 主体名称列表
     * @return GetPayAcctRespVo
     */
    Map<String,GetPayAcctRespVo> queryBySubjectNames(QueryBySubjectNamesReqVo reqVo);
}

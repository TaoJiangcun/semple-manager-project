package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.vo.req.AddCustomerReserveAcctReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @ClassName CustomerReserveAcct
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/26 17:27
 * @Version 1.0
 */
public interface CustomerReserveAcctService extends IService<CustomerReserveAcct> {




    /***
     * 添加备款账户
     * @author aofaming
     * @date 2024/7/26 18:20
       * @param reqVo 
       * @return int 
     */
    int addCustomerReserveAcct(AddCustomerReserveAcctReqVo reqVo);



    /***
     * 更新备款账户名称
     * @author aofaming
     * @date 2024/7/29 10:37
       * @param id 
 * @param name 
       * @return int 
     */
    int updateName(String id,String name);




    /***
     * 更新备款账户金额
     * @author aofaming
     * @date 2024/7/29 11:29
       * @param id 
 * @param amount 
       * @return int 
     */
    @Deprecated
    int updatAmount(String id, BigDecimal amount);

    /**
     * @author longfei
     * @date 2024-12-09 17:00:29
     * @description  修改垫款已用金额
     */
    @Deprecated
    int updateUsedAdvancesAmount(String id, BigDecimal amount);




    /**
     * @param corporateId
     * @param pageIndex
     * @param pageSize
     * @param custId 客户id
     * @param reserveAcctName 备款账户名称
     * @author longfei
     * @date 2024-10-18 11:46:42
     * @description 查询客户备款账户列表
     */
    Page<QueryCustomerReserveAcctListRespVo> queryList(Long corporateId, Integer pageIndex, Integer pageSize, String custId, String reserveAcctName, String mediumId);




    /**
     * @author longfei
     * @date 2024-10-18 13:52:05
     */
    Page<QueryCustReserveAcctTranDetailRespVo> queryTranDetailList(String id, Long corporateId, Integer pageIndex, Integer pageSize, String tranType,
                                                                   LocalDate startTime, LocalDate endTime);




    /***
     * 获取客户的备款账户
     * @author aofaming
     * @date 2024/8/13 16:20
       * @param custId 
       * @return List<CustomerPayAcct> 
     */
    List<GetCustReserveAcctRespVo> getCustReserveAcct(String custId,String businessType);





    /***
     * 通过备款账户id获取备款账户
     * @author aofaming
     * @date 2024/10/21 17:08
       * @param reserveId
       * @return GetReserveAcctRespVo
     */
    GetReserveAcctRespVo getReserveAcct(String reserveId);


    GetReserveAcctRespVo getReserveAcctByRechargeId(Long advertiserId, Long agentId);


    GetReserveAcctRespVo getSecondReserveAcctByRechargeId(Long advertiserId, Long agentId);




    /***
     * 通过备款id 获取备款账户可用金额
     * @author aofaming
     * @date 2024/8/27 14:06
       * @param id 
       * @return GetReserveAmoutRespVo 
     */
    @Deprecated
    GetReserveAmoutRespVo getReserveAmount(String id);



    BigDecimal getReserveAmount(String custId,String businessType);


    /***
     * 通过id 增加冻结金额
     * @author aofaming
     * @date 2024/8/27 14:28
       * @param id
 * @param amount
       * @return int
     */
    int updateIncrFrozenAmount(String id, BigDecimal amount);



    /***
     * 通过id 减冻结金额
     * @author aofaming
     * @date 2024/8/27 14:29
       * @param id
 * @param amount
       * @return int
     */
    int updateReduceFrozenAmount(String id,BigDecimal amount);



    /***
     * 通过id 添加 资金账户金额
     * @author aofaming
     * @date 2024/8/27 14:38
       * @param id
     * @param amount
       * @return int
     */
    BigDecimal updateIncrTotalAmount(String id, BigDecimal amount, String transNo, String tranType);


    /**
     * 通过id 减少  资金账户余额
     * @param id
     * @param amount
     * @param tranNo
     * @param tranType
     * @param isbulu 是否补录（补录时不需要变更资金冻结金额，直接操作备款余额）（true：不变更  false：变更）
     * @return
     */
    BigDecimal updateReduceTotalAmount(String id, BigDecimal amount, String tranNo, String tranType, Boolean isbulu);


    /**
     * 删除资金账户
     * @param id
     * @return
     */
    Boolean remove(String id);

    /**
     * 分组统计分类金额
     * @param id
     * @param startTime
     * @param endTime
     * @return
     */
    List<ReserceAcctTranDetailGroupRespVo> groupTranTypeAmount(String id, String startTime, String endTime, String tranType);


    /**
     * 删除校验，判断是否有关联的审批中或者生效中的垫款记录
     * @return 1：存在关联的垫款记录
     */
    Integer removeVerification(String reserveAcctId);
}

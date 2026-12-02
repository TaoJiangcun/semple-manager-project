package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.GetCustReserveAcctRespVo;
import com.semple.manager.base.vo.resp.GetReserveAcctRespVo;
import com.semple.manager.feign.base.hystrix.CustomerReserveHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName CustomerReserveFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/23 14:09
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "customerReserveFeignService", fallback = CustomerReserveHystrix.class,path = "/api")
public interface CustomerReserveFeignService {




    /***
     * 通过客户id 获取备款账户
     * @author aofaming
     * @date 2024/8/23 14:16
       * @param custId 
       * @return Result<List<GetCustReserveAcctRespVo>> 
     */
    @GetMapping("/base/customer/reserve/getCustReserveAcct")
    Result<List<GetCustReserveAcctRespVo>> getCustReserveAcct(@RequestParam("custId") String custId);
    
    
    
    /***
     * 通过备款账户id获取备款
     * @author aofaming
     * @date 2024/10/21 17:13
       * @param reserveId 
       * @return Result<List<GetCustReserveAcctRespVo>> 
     */
    @GetMapping("/base/customer/reserve/findReserveAcct")
    Result<GetReserveAcctRespVo> getReserveAcct(@RequestParam("reserveId") String reserveId);



    @GetMapping("/base/customer/reserve/findReserveAcctByRechargeId")
    Result<GetReserveAcctRespVo> getReserveAcctByRechargeId(@RequestParam("advertiserId") Long advertiserId, @RequestParam("agentId") Long agentId);




    @GetMapping("/base/customer/reserve/findSecnodReserveAcctByRechargeId")
    Result<GetReserveAcctRespVo> getSecondReserveAcctByRechargeId(@RequestParam("advertiserId") Long advertiserId, @RequestParam("agentId") Long agentId);


    /***
     * 查询客户的备款账户
     * @author aofaming
     * @date 2024/8/27 16:37
       * @param id
       * @return Result<GetReserveAmoutRespVo>
     */
    @GetMapping("/base/customer/reserve/getReserveAmount")
    Result<GetReserveAmoutRespVo>  getReserveAmount(@RequestParam("id") String id);



    /***
     * 通过id 增加冻结金额
     * @author aofaming
     * @date 2024/8/27 16:32
     * @param id
     * @param amount
     * @return Result<Integer>
     */
    @GetMapping("/base/customer/reserve/updateIncrFrozenAmount")
    Result<Integer>   updateIncrFrozenAmount(@RequestParam("id") String id,@RequestParam("amount") BigDecimal amount);





    /***
     * 通过id 减少冻结金额
     * @author aofaming
     * @date 2024/8/27 16:33
     * @param id
     * @param amount
     * @return Result<Integer>
     */
    @GetMapping("/base/customer/reserve/updateReduceFrozenAmount")
    Result<Integer>   updateReduceFrozenAmount(@RequestParam("id") String id,@RequestParam("amount") BigDecimal amount);




    /***
     * 通过id 添加 备款金额
     * @author aofaming
     * @date 2024/8/27 16:34
     * @param id
     * @param amount
     * @return Result<Integer>
     */
    @GetMapping("/base/customer/reserve/updateIncrTotalAmount")
    Result<Integer>   updateIncrTotalAmount(@RequestParam("id") String id,@RequestParam("amount") BigDecimal amount);



    /***
     * 通过id 减少  备款余额
     * @author aofaming
     * @date 2024/8/27 16:34
     * @param id
     * @param amount
     * @return Result<Integer>
     */
    @GetMapping("/base/customer/reserve/updateReduceTotalAmount")
    Result<Integer>   updateReduceTotalAmount(@RequestParam("id") String id,@RequestParam("amount") BigDecimal amount);


    /**
     * 加款逻辑（提供给对公打款邮件监听服务使用）
     * @param id
     * @param amount
     * @param transNo
     * @param tranType
     * @return
     */
    @GetMapping("/base/customer/reserve/incrTotalAmount")
    Result<BigDecimal> incrTotalAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount, @RequestParam("transNo") String transNo, @RequestParam("tranType") String tranType);


    @PostMapping("/base/customer/reserve/queryEffectiveIds")
    Result<List<String>> queryEffectiveIds(@RequestBody List<String> ids);

}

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
 * @author zengzhewen
 * @date 2025/5/12 09:53
 * @description: 小红书备款账户feign
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsCustomerReserveFeignService", fallback = CustomerReserveHystrix.class,path = "/api")
public interface XhsCustomerReserveFeignService {


    /**
     * 通过客户id 获取备款账户
     * @param custId
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/getCustReserveAcct")
    Result<List<GetCustReserveAcctRespVo>> getCustReserveAcct(@RequestParam("custId") String custId);


    /**
     * 通过备款账户id获取备款
     * @param reserveId
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/findReserveAcct")
    Result<GetReserveAcctRespVo> getReserveAcct(@RequestParam("reserveId") String reserveId);


    /**
     *
     * @param advertiserId
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/findReserveAcctByRechargeId")
    Result<GetReserveAcctRespVo> getReserveAcctByRechargeId(@RequestParam("advertiserId") Long advertiserId);


    /**
     * 查询客户的备款账户
     * @param id
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/getReserveAmount")
    Result<GetReserveAmoutRespVo> getReserveAmount(@RequestParam("id") String id);


    /**
     * 通过id 增加冻结金额
     * @param id
     * @param amount
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/updateIncrFrozenAmount")
    Result<Integer> updateIncrFrozenAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount);


    /**
     * 通过id 减少冻结金额
     * @param id
     * @param amount
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/updateReduceFrozenAmount")
    Result<Integer> updateReduceFrozenAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount);


    /**
     * 通过id 添加 备款金额
     * @param id
     * @param amount
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/updateIncrTotalAmount")
    Result<Integer> updateIncrTotalAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount);


    /**
     * 通过id 减少  备款余额
     * @param id
     * @param amount
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/updateReduceTotalAmount")
    Result<Integer> updateReduceTotalAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount);

    /**
     * 查询有效id（退款时校验资金账户是否被删）
     * @param ids
     * @return
     */
    @PostMapping("/base/xhs/customer/reserve/queryEffectiveIds")
    Result<List<String>> queryEffectiveIds(@RequestBody List<String> ids);

    /**
     * 加款逻辑（提供给对公打款邮件监听服务使用）
     * @param id
     * @param amount
     * @param transNo
     * @param tranType
     * @return
     */
    @GetMapping("/base/xhs/customer/reserve/incrTotalAmount")
    Result<BigDecimal> incrTotalAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount, @RequestParam("transNo") String transNo, @RequestParam("tranType") String tranType);

}

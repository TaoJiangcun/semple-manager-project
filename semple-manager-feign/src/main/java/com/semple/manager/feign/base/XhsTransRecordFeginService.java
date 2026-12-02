package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.UpdateTransStatusReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordWalletDetailReqVo;
import com.semple.manager.base.vo.req.xhs.XhsUpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.feign.base.hystrix.TransRecordHystrix;
import com.semple.manager.feign.base.hystrix.XhsTransRecordFeginServiceHistrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName TransRecordFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:52
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsTransRecordFeginService", fallback = XhsTransRecordFeginServiceHistrix.class,path = "/api")
public interface XhsTransRecordFeginService {


    @PostMapping("/base/xhs/trans/add")
    Result add(@RequestBody List<AddXhsTransRecordReqVo> list);


    @PostMapping("/base/xhs/trans/updateFailStatus")
    Result<Integer> updateFailStatus(@RequestBody XhsUpdateTransRecordFailStatusReqVo reqVo);


    @GetMapping("/base/xhs/trans/updateStatus")
    Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
                                 @RequestParam("tranStatus") int tranStatus,
                                 @RequestParam("reason") String reason);


    @PostMapping("/base/xhs/trans/updateSuccessStatus")
    Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateTransStatusReqVo reqVo);


    @GetMapping("/base/xhs/trans/queryAdvRechagreList.do")
    Result<Map<String,List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<String> advertiserIds);



    @GetMapping("/base/xhs/trans/getRecordStatus")
    Result<Integer> getRecordStatus(@RequestParam("id") String id);

    /**
     * 写入小红书交易资金类型明细
     * @param param
     * @return
     */
    @PostMapping("/base/xhs/trans/addXhsTransRecordWalletDetail")
    public Result<Boolean> addXhsTransRecordWalletDetail(@RequestBody AddXhsTransRecordWalletDetailReqVo param);

    /**
     * 更新小红书交易资金类型明细状态
     * @param id
     * @param isSuccess
     * @return 2笔交易全部成功返回1，全部失败返回2，其余null
     */
    @GetMapping("/base/xhs/trans/updateXhsTransRecordWalletStatus")
    public Result<Integer> updateXhsTransRecordWalletStatus(@RequestParam("id") Long id, @RequestParam("isSuccess") Boolean isSuccess);
}

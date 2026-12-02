package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.AdvertiserAcctInfoService;
import com.semple.manager.base.service.ocean.OceanAcctApplyService;
import com.semple.manager.base.vo.req.AddOceanAcctApplyReqVo;
import com.semple.manager.base.vo.req.OceanAcctApplyApprovalReqVo;
import com.semple.manager.base.vo.req.QueryOceanAcctApplyReqVo;
import com.semple.manager.base.vo.resp.GetAdvAcctRespVo;
import com.semple.manager.base.vo.resp.GetAdvInfoRespVo;
import com.semple.manager.base.vo.resp.GetOceanApplyRespVo;
import com.semple.manager.base.vo.resp.QueryOceanAcctApplyRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @ClassName OceanAcctApplyController
 * @Description 巨量开户申请
 * @Author aofaming
 * @Date 2024/7/1 15:59
 * @Version 1.0
 */

@RestController
@RequestMapping("/ocean/acct/apply/")
@Slf4j
public class OceanAcctApplyController {


    @Autowired
    private OceanAcctApplyService oceanAcctApplyService;
    
    
    @Autowired
    private AdvertiserAcctInfoService advertiserAcctInfoService;


    /***
     * 添加开户申请
     * @author aofaming
     * @date 2024/7/1 16:13
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("add")
    @PreAuthorize(prems = "ocean:acct:apply:add")
    public Result<Integer> add(@RequestBody AddOceanAcctApplyReqVo reqVo) {
        return Result.success(oceanAcctApplyService.add(reqVo));
    }


    /***
     * 删除开户申请
     * @author aofaming
     * @date 2024/7/1 16:13
     * @param id
     * @return Result<Integer>
     */
    @DeleteMapping("deleteById/{id}")
    @PreAuthorize(prems = "ocean:acct:apply:deleteById")
    public Result<Integer> deleteById(@PathVariable("id") Long id) {
        return Result.success(oceanAcctApplyService.deleteById(id));
    }


    /***
     * 列表分页查询
     * @author aofaming
     * @date 2024/7/1 16:25
     * @param queryOceanAcctApplyReqVo
     * @return Result<Page < QueryOceanAcctApplyRespVo>>
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "ocean:acct:apply:list")
    public Result<Page<QueryOceanAcctApplyRespVo>> queryList(@RequestBody @Valid QueryOceanAcctApplyReqVo queryOceanAcctApplyReqVo) {
        return Result.success(oceanAcctApplyService.queryList(queryOceanAcctApplyReqVo));
    }


    /***
     * 订单详情
     * @author aofaming
     * @date 2024/7/8 9:36
     * @param id
     * @return Result<GetOceanApplyRespVo>
     */
    @GetMapping("queryById/{id}")
    @PreAuthorize(prems = "ocean:acct:apply:queryById")
    public Result<GetOceanApplyRespVo> queryById(@PathVariable("id") Long id) {
        return Result.success(oceanAcctApplyService.queryById(id));
    }


    /***
     * 获取广告账户一，二级行业
     * @author aofaming
     * @date 2024/8/15 18:42
     * @param applyId
     * @param advertiserId
     * @return Result<Map < String>>
     */
    @GetMapping("getAcctIndustry")
    public Result<GetAdvInfoRespVo> getAcctIndustry(@RequestParam("applyId") Long applyId, @RequestParam("advertiserId") Long advertiserId) {
        return Result.success(oceanAcctApplyService.getAcctIndustry(applyId, advertiserId));
    }


    /****
     * 提交申请审批
     * @author aofaming
     * @date 2024/8/16 9:54
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("submitApproval")
    @PreAuthorize(prems = "ocean:acct:apply:submitApproval")
    public Result submitApproval(@Valid @RequestBody OceanAcctApplyApprovalReqVo reqVo) {
        oceanAcctApplyService.submitApproval(reqVo);
        return Result.success();
    }


    /***
     * 分页获取开户申请对应的广告账户
     * @author aofaming
     * @date 2024/8/16 15:43
       * @param pageIndex 
 * @param pageSize 
 * @param id 
       * @return Result<Page<GetAdvAcctRespVo>> 
     */
    @GetMapping("getAdvAcct")
    @PreAuthorize(prems = "ocean:acct:apply:getAdvAcct")
    public Result<Page<GetAdvAcctRespVo>> getAdvAcct(@RequestParam("pageIndex")Long pageIndex,
                                                     @RequestParam("pageSize")Long pageSize,
                                                     @RequestParam("id") Long id){
        return Result.success(advertiserAcctInfoService.queryApplyAdv(pageIndex,pageSize,id));
    }


}

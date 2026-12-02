package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.service.ocean.CustomerGroupInfoService;
import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.base.vo.resp.CustomerGroupInfoRespVo;
import com.semple.manager.out.vo.resp.WechatMsgRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerGroupInfoController
 * @date 2024/6/28
 * @description 客户群信息控制器
 */

@RestController
@RequestMapping("/customerGroupInfo")
public class CustomerGroupInfoController {
    @Autowired
    private CustomerGroupInfoService customerGroupInfoService;

    @PostMapping
    public Result<String> insert(@Valid @RequestBody AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo){
        return customerGroupInfoService.insert(addCustomerGroupInfoReqVo) ? Result.success() : Result.error();
    }


    @PostMapping(value = "/insert")
    public Result<String> add(@Valid @RequestBody AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo){
        return customerGroupInfoService.insert(addCustomerGroupInfoReqVo) ? Result.success() : Result.error();
    }

    /**
     * @author feilong
     * @description // 修改群名称
     * @date  2024/7/1 下午7:45
     * @param id
     * @param customerGroupInfo
     * @return * @return {@link Result<String> }
     **/
    @PutMapping("/{id}")
    @PreAuthorize(prems = "customerGroupInfo:find")
    public Result<String> updateGroupName(@PathVariable Long id, @RequestBody CustomerGroupInfo customerGroupInfo){
        return customerGroupInfoService.updateGroupName(id, customerGroupInfo);
    }

    /**
     * @author feilong
     * @description //分页获取所有群信息
     * @date  2024/7/1 下午7:47
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List<CustomerGroupInfoRespVo>> }
     **/
    @GetMapping
    @PreAuthorize(prems = "customerGroupInfo:find")
    public Result<Page<CustomerGroupInfoRespVo>> findAll(
            @RequestParam(value = "pageIndex", defaultValue = "1")Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10")Integer pageSize,
            @RequestParam(value = "custId", required = false)String custId){
        return Result.success(customerGroupInfoService.findAll(pageIndex, pageSize, custId));
    }


    @GetMapping("/updateGroupName/{id}")
    public Result<Integer> updateGroupName(@PathVariable Long id,@RequestParam("wechatUserId") String wechatUserId){
        return Result.success(customerGroupInfoService.updateGroupName(id,wechatUserId));
    }


    /***
     * 解除绑定
     * @param custId
     * @param groupId
     * @return
     */
    @GetMapping("/unbind")
    public Result<Integer>  unbind(@RequestParam("custId")String custId, @RequestParam("groupId")String groupId){
        return Result.success(customerGroupInfoService.unbind(custId, groupId));
    }


    @GetMapping("/getMsgRecord")
    @PreAuthorize(prems = "customerGroupInfo:getMsgRecord")
    public Result<Page<WechatMsgRespVo>> getMsgRecord(@RequestParam("id") String id,
                                                      @RequestParam(value = "sendTime",required = false) String sendTime,
                                                      @RequestParam(value = "pageIndex",required = true)Integer pageIndex,
                                                      @RequestParam(value = "pageSize",required = true)Integer pageSize) {
        return Result.success(customerGroupInfoService.getMsgRecord(id, sendTime, pageIndex, pageSize));
    }


    /***
     * 撤回消息
     * @param guid
     * @param ip
     * @param messageId
     * @param conversationId
     * @return
     */
    @GetMapping("/revokeMsg")
    public Result<Boolean> revokeMsg(@RequestParam("guid") String guid,
                                     @RequestParam("ip") String ip,
                                     @RequestParam("messageId") String messageId,
                                     @RequestParam("conversationId") String conversationId) {
        return Result.success(customerGroupInfoService.revokeMsg(guid,ip,messageId,conversationId));
    }
}

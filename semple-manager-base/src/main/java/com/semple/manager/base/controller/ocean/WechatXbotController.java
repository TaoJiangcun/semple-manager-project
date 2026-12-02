package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.WechatXbotService;
import com.semple.manager.base.vo.req.AddWechatXbotReqVo;
import com.semple.manager.base.vo.req.UpdateWechatXbotReqVo;
import com.semple.manager.base.vo.req.UpdateXbotRecordReqVo;
import com.semple.manager.base.vo.resp.ChangeProcessRespVo;
import com.semple.manager.base.vo.resp.GetBindGroupsRespVo;
import com.semple.manager.base.vo.resp.QueryWechatXbotRespVo;
import com.semple.manager.base.vo.resp.WechatUserListRespVo;
import com.semple.manager.base.vo.resp.WechatXbotRespVo;
import com.semple.manager.base.vo.resp.XbotChangeRecordRespVo;
import com.semple.manager.base.vo.resp.XbotChangeSuccessRecordRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/wechat/xbot/")
public class WechatXbotController {

    @Autowired
    private WechatXbotService wechatXbotService;


    /***
     * 添加xbot
     * @param reqVo
     * @return
     */
    @PostMapping("add")
    @PreAuthorize(prems = "wechat:xbot:add")
    public Result<Integer> add(@RequestBody AddWechatXbotReqVo reqVo){
        return  Result.success(wechatXbotService.add(reqVo));
    }
    /****
     * 查询xbot列表
     * @param pageIndex
     * @param pageSize
     * @return
     */
    @GetMapping("queryList")
    @PreAuthorize(prems = "wechat:xbot:queryList")
    public Result<Page<QueryWechatXbotRespVo>> queryList(
                                                         @RequestHeader("corporateId") Long corporateId,
                                                         @RequestParam("pageIndex")Integer pageIndex,
                                                         @RequestParam("pageSize") Integer pageSize){
         return Result.success(wechatXbotService.queryList(corporateId,pageIndex,pageSize));
    }
    /***
     * 更新机器人
     * @param reqVo
     * @return
     */
    @PutMapping ("update/{id}")
    @PreAuthorize(prems = "wechat:xbot:update")
    public Result<Integer> update(@PathVariable("id") Long id,@RequestBody UpdateWechatXbotReqVo reqVo){
        return Result.success(wechatXbotService.update(id,reqVo));
    }



    @PostMapping ("updateRecord")
    public Result<Integer> updateRecord(@RequestBody UpdateXbotRecordReqVo reqVo){
        return Result.success(wechatXbotService.updateRecord(reqVo));
    }

    /***
     * 获取切换记录
     * @param id
     * @return
     */
    @GetMapping("getChangeRecord/{id}")
    @PreAuthorize(prems = "wechat:xbot:getChangeRecord")
    public Result<Page<XbotChangeRecordRespVo>> getChangeRecord(@PathVariable("id") Long id,
                                                          @RequestParam("pageIndex")Integer pageIndex,
                                                          @RequestParam("pageSize") Integer pageSize){
        return Result.success(wechatXbotService.getChangeRecord(id,pageIndex,pageSize));
    }


    /***
     * 获取微信用户列表
     * @param id
     * @return
     */
    @GetMapping("queryWechatUserList/{id}")
    public Result<List<WechatUserListRespVo>>  queryWechatUserList(@PathVariable("id") Long id){
        List<WechatUserListRespVo> list =new ArrayList<>();
        wechatXbotService.queryWechatUserList(id,1,250,list);
        return Result.success(list);
    }


    /***
     * 获取 切换进度
     * @param id
     * @return
     */
    @GetMapping("getChangeProgress/{id}")
    public Result<ChangeProcessRespVo>  getChangeProgress(@PathVariable("id") Long id){
        return Result.success(wechatXbotService.getChangeProgress( id));
    }


    @GetMapping("getBindGroups/{id}")
    public Result<Page<GetBindGroupsRespVo>> getBingGroups(@PathVariable("id") Long id,
                                                           @RequestParam("pageIndex")Integer pageIndex,
                                                           @RequestParam("pageSize") Integer pageSize){
        return Result.success(wechatXbotService.getBingGroups(id,pageIndex,pageSize));
    }


    @GetMapping("getChangeSuccessRecord/{id}")
    public Result<Page<XbotChangeSuccessRecordRespVo>> getChangeSuccessRecord(@PathVariable("id") Long recordId,
                                                                              @RequestParam("pageIndex")Integer pageIndex,
                                                                              @RequestParam("pageSize") Integer pageSize){
        return Result.success(wechatXbotService.getChangeSuccessRecord(recordId,pageIndex,pageSize));
    }


    @GetMapping("getChangeFailRecord/{id}")
    public Result<Page<XbotChangeSuccessRecordRespVo>> getChangeFailRecord(@PathVariable("id") Long recordId,
                                                                              @RequestParam("pageIndex")Integer pageIndex,
                                                                              @RequestParam("pageSize") Integer pageSize){
        return Result.success(wechatXbotService.getChangeFailRecord(recordId,pageIndex,pageSize));
    }
    /***
     * 切换机器人重试
     * @param id
     * @return
     */
    @GetMapping("changeRetry/{id}")
    public Result   changeRetry(@PathVariable("id") Long id){
        wechatXbotService.changeRetry(id);
        return Result.success();
    }
    @GetMapping("getWechatXbotConfig")
    public Result<QueryWechatXbotRespVo> getWechatXbotConfig(@RequestParam(value = "ip", required = false) String ip,
                                                             @RequestParam(value = "wechatUserId",required = false) String wechatUserId,
                                                             @RequestParam(value = "clientId",required = false) Integer clientId){
        return Result.success(wechatXbotService.getWechatXbotConfig(ip,wechatUserId,clientId));
    }


    @GetMapping("queryAll")
    public Result<List<WechatXbotRespVo>> queryAll(){
        return Result.success(wechatXbotService.queryAll());
    }
}

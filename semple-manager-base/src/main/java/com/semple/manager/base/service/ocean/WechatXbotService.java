package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.WechatXbot;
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

import java.util.List;

public interface WechatXbotService extends IService<WechatXbot> {




    int add(AddWechatXbotReqVo reqVo);




    Page<QueryWechatXbotRespVo> queryList(Long corporateId,Integer pageIndex, Integer pageSize);





    Integer update(Long id, UpdateWechatXbotReqVo reqVo);



    Integer updateRecord(UpdateXbotRecordReqVo reqVo);


    /***
     * 分页查询更换记录
     * @param id
     * @param pageIndex
     * @param pageSize
     * @return
     */
    Page<XbotChangeRecordRespVo> getChangeRecord(Long id, Integer pageIndex, Integer pageSize);



    void queryWechatUserList(Long id, Integer pageIndex, Integer pageSize,List<WechatUserListRespVo> list);


    ChangeProcessRespVo getChangeProgress(Long id);



    Page<GetBindGroupsRespVo> getBingGroups(Long id,Integer pageIndex,Integer pageSize);



    Page<XbotChangeSuccessRecordRespVo> getChangeSuccessRecord(Long xbotId,Integer pageIndex,Integer pageSize);


    Page<XbotChangeSuccessRecordRespVo> getChangeFailRecord(Long xbotId,Integer pageIndex,Integer pageSize);


    void  changeRetry(Long id);


    QueryWechatXbotRespVo getWechatXbotConfig(String ip,String wechatUserId, Integer clientId);



    List<WechatXbotRespVo> queryAll();
}

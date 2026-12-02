package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.OceanAcctApply;
import com.semple.manager.base.vo.req.AddOceanAcctApplyReqVo;
import com.semple.manager.base.vo.req.OceanAcctApplyApprovalReqVo;
import com.semple.manager.base.vo.req.QueryOceanAcctApplyReqVo;
import com.semple.manager.base.vo.resp.GetAdvInfoRespVo;
import com.semple.manager.base.vo.resp.GetOceanApplyRespVo;
import com.semple.manager.base.vo.resp.QueryOceanAcctApplyRespVo;

/**
 * @ClassName OceanAcctApplyService
 * @Description 巨量引擎开户申请
 * @Author aofaming
 * @Date 2024/6/28 15:30
 * @Version 1.0
 */
public interface OceanAcctApplyService {




    /***
     * 添加开户申请
     * @author aofaming
     * @date 2024/6/28 15:45
       * @param reqVo
       * @return int
     */
    int  add(AddOceanAcctApplyReqVo reqVo);




    /***
     * 根据id更新巨量引擎开户申请记录
     * @author aofaming
     * @date 2024/6/28 16:37
       * @param oceanAcctApply
       * @return int
     */
    int updateOceanAcctApply(OceanAcctApply oceanAcctApply);



    /***
     * 删除开户申请
     * @author aofaming
     * @date 2024/6/28 17:45
       * @param id 
       * @return int 
     */
    int deleteById(Long id);







    /***
     * 
     * @author aofaming
     * @date 2024/7/1 14:33
       * @param reqVo 
       * @return Page<QueryOceanAcctApplyRespVo> 
     */
    Page<QueryOceanAcctApplyRespVo> queryList(QueryOceanAcctApplyReqVo reqVo);




    /***
     * 获取申请详情
     * @author aofaming
     * @date 2024/7/5 16:27
       * @param id
       * @return GetOceanApplyRespVo
     */
    GetOceanApplyRespVo queryById(Long id);



    /***
     * 获取广告账户一级行业 ，二级行业
     * @author aofaming
     * @date 2024/8/15 17:29
       * @param applyId
       * @return Map<String>
     */
    GetAdvInfoRespVo getAcctIndustry(Long applyId, Long advertiserId);




    /***
     *
     * @author aofaming
     * @date 2024/8/16 9:59
       * @param reqVo 
       
     */
    void submitApproval(OceanAcctApplyApprovalReqVo reqVo);

}

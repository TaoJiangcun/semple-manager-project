package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.LittleredbookAcctApply;
import com.semple.manager.base.vo.req.AddLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryLittleRedBookAcctApplyRespVo;

/**
 * @ClassName LittleRedBookAcctApplyService
 * @Description 小红书广告账户申请service
 * @Author aofaming
 * @Date 2024/6/28 17:52
 * @Version 1.0
 */
public interface LittleRedBookAcctApplyService {



    /***
     * 添加开户申请
     * @author aofaming
     * @date 2024/6/28 15:45
     * @param reqVo
     * @return int
     */
    int  add(AddLittleRedBookAcctApplyReqVo reqVo);




    /***
     * 根据id更新小红书开户申请记录
     * @author aofaming
     * @date 2024/6/28 16:37
     * @param oceanAcctApply
     * @return int
     */
    int updateLittleRedBookAcctApply(LittleredbookAcctApply littleRedbookAcctApply);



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
    Page<QueryLittleRedBookAcctApplyRespVo> queryList(QueryLittleRedBookAcctApplyReqVo reqVo);
}

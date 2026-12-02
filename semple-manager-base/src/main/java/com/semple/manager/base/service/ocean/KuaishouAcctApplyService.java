package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.KuaishouAcctApply;
import com.semple.manager.base.vo.req.AddKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryKuaishouAcctApplyRespVo;

/**
 * @ClassName KuaishouAcctApplyService
 * @Description 快手开户申请
 * @Author aofaming
 * @Date 2024/6/28 18:25
 * @Version 1.0
 */
public interface KuaishouAcctApplyService {



    /***
     * 添加开户申请
     * @author aofaming
     * @date 2024/6/28 15:45
     * @param reqVo
     * @return int
     */
    int  add(AddKuaishouAcctApplyReqVo reqVo);




    /***
     * 根据id更新小红书开户申请记录
     * @author aofaming
     * @date 2024/6/28 16:37
     * @param oceanAcctApply
     * @return int
     */
    int updateKuaishouAcctApply(KuaishouAcctApply kuaishouAcctApply);



    /***
     * 删除开户申请
     * @author aofaming
     * @date 2024/6/28 17:45
     * @param id
     * @return int
     */
    int deleteById(Long id);
    
    
    
    /***
     * 分页查询
     * @author aofaming
     * @date 2024/7/1 15:59
       * @param reqVo 
       * @return Page<QueryKuaishouAcctApplyRespVo> 
     */
    Page<QueryKuaishouAcctApplyRespVo>  queryList(QueryKuaishouAcctApplyReqVo  reqVo);
}

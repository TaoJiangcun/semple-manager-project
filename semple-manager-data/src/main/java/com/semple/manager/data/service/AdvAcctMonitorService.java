package com.semple.manager.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.vo.req.AddAdvAcctReqVo;
import com.semple.manager.data.vo.req.AddXhsAcctsReqVo;
import com.semple.manager.data.vo.req.QueryAcctListReqVo;
import com.semple.manager.data.vo.req.QueryMonitorAcctListReqVo;

public interface AdvAcctMonitorService {


    /***
     * 分页查询账户
     * @author aofaming
     * @date 2024/11/5 11:04
     * @param reqVo
     * @return Page<AdvAcct>
     */
    Page<AdvAcctMonitor> queryList(QueryMonitorAcctListReqVo reqVo);


    void  batchDelete(String[] ids);


    /***
     * 添加广告账户
     * @param reqVo
     * @return
     */

    int add(AddAdvAcctReqVo reqVo);


    /***
     * 添加小红书账户
     * @param reqVo
     * @return
     */
    int addXhs(AddXhsAcctsReqVo reqVo);
}

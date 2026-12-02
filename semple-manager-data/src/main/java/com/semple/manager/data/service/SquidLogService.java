package com.semple.manager.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.vo.req.SquidLogReqVo;
import com.semple.manager.data.vo.resp.SquidLogRespVo;
import com.semple.manager.data.vo.resp.SquidUserPageRespVo;

import java.util.Date;

public interface SquidLogService {





    void  countSquidLog(Date date);


    /**
     * 获取用户访问日志
     * @param reqVo
     * @return
     */
    Page<SquidLogRespVo> getUserAccessLog(SquidLogReqVo reqVo);




    Page<SquidUserPageRespVo> getUserViewPage(String periodType, String day,String userAccount,String serverIp,Integer pageNum, Integer pageSize);

}

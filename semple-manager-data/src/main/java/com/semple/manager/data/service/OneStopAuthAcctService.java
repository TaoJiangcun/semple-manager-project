package com.semple.manager.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.vo.req.AddOneStopAuthAcctReqVo;
import com.semple.manager.data.vo.resp.OneStopAuthAcctRespVo;

public interface OneStopAuthAcctService {


    void  add(AddOneStopAuthAcctReqVo reqVo);



    Page<OneStopAuthAcctRespVo> queryList(Integer pageIndex, Integer pageSize,String  platform);


    Integer deleteById(Long id);
}

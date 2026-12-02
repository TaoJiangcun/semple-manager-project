package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.QueryAdvSubjectConsumeReqVo;
import com.semple.manager.base.vo.resp.AdvSubjectContractRespVo;
import com.semple.manager.base.vo.resp.AdvSujectConsumeRespVo;

import java.util.Map;

public interface AdvSubjectConsumeService {



    /**
     * 主体消耗列表
     * @param reqVo
     * @return
     */
    Page<AdvSujectConsumeRespVo> queryList(QueryAdvSubjectConsumeReqVo reqVo);




    Map<String,Long> getAssconciaNum(String companyName,String startDate,String endDate, Long corporateId);
}

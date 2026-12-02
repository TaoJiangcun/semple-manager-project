package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxIndustryClassInfo;
import com.semple.manager.base.vo.req.tx.AddTxIndustryClassInfoReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxIndustryClassInfoRespVo;

import java.util.List;

public interface TxIndustryClassInfoService extends IService<TxIndustryClassInfo> {
    Boolean add(AddTxIndustryClassInfoReqVo reqVo, String userId);
    Boolean delete(Long id, String userId);

    Page<QueryTxIndustryClassInfoRespVo> findPage(Long agentId,Integer pageIndex, Integer pageSize);

    List<QueryTxIndustryClassInfoRespVo> findList(Long agentId);

}

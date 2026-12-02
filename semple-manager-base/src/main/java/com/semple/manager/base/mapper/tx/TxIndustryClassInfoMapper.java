package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxIndustryClassInfo;
import com.semple.manager.base.vo.resp.tx.QueryTxIndustryClassInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TxIndustryClassInfoMapper extends BaseMapper<TxIndustryClassInfo> {
    TxIndustryClassInfo queryIndustryClassByName(@Param("agentId") Long agentId,@Param("industryClassName") String industryClassName);
    Page<QueryTxIndustryClassInfoRespVo> findPage(Page<?> page, @Param("agentId") Long agentId);
    List<QueryTxIndustryClassInfoRespVo> findList(@Param("agentId") Long agentId);
}

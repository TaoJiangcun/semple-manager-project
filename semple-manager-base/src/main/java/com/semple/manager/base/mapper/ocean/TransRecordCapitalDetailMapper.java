package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.TransRecordCapitalDetail;
import com.semple.manager.base.vo.resp.TransRecordCapitalDetailRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransRecordCapitalDetailMapper extends BaseMapper<TransRecordCapitalDetail> {


    List<TransRecordCapitalDetailRespVo> findListByTranId(@Param("tranId")String tranId);
}

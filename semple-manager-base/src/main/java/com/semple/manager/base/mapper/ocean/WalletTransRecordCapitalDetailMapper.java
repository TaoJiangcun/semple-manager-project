package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.WalletTransRecordCapitalDetail;
import com.semple.manager.base.vo.resp.WalletTransRecordCapitalDetailRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface WalletTransRecordCapitalDetailMapper extends BaseMapper<WalletTransRecordCapitalDetail> {
    List<WalletTransRecordCapitalDetailRespVo> findListByTranId(@Param("tranId")String tranId);
}

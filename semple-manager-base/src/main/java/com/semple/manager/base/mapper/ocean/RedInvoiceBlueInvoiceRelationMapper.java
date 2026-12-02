package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.RedInvoiceBlueInvoiceRelation;
import com.semple.manager.base.vo.resp.RedInvoiceBlueInvoiceRelationResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RedInvoiceBlueInvoiceRelationMapper extends BaseMapper<RedInvoiceBlueInvoiceRelation> {

    List<RedInvoiceBlueInvoiceRelationResp> findAllByBlueInvoiceId(@Param("blueInvoiceId") Long blueInvoiceId);

}

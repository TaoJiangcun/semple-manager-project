package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AdvertiserAcctEditRecordDetail;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordDetailRespVo;
import org.apache.ibatis.annotations.Param;

public interface AdvertiserAcctEditRecordDetailMapper extends BaseMapper<AdvertiserAcctEditRecordDetail> {
    Page<QueryAdvertiserAcctEditRecordDetailRespVo> findPage(Page<?>page, @Param("advertiserAcctEditRecordId") Long advertiserAcctEditRecordId);
}

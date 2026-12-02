package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AdvertiserAcctEditRecord;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordRespVo;
import org.apache.ibatis.annotations.Param;

public interface AdvertiserAcctEditRecordMapper extends BaseMapper<AdvertiserAcctEditRecord> {
    Page<QueryAdvertiserAcctEditRecordRespVo> findPage(Page<?>page, @Param("corporateId")Long corporateId);
}

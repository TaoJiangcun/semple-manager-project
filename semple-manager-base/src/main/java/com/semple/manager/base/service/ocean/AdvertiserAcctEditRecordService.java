package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvertiserAcctEditRecord;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordRespVo;

public interface AdvertiserAcctEditRecordService extends IService<AdvertiserAcctEditRecord> {
    Page<QueryAdvertiserAcctEditRecordRespVo> findPage(Long corporateId,Integer pageIndex, Integer pageSize);
}

package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvertiserAcctEditRecordDetail;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordDetailRespVo;

public interface AdvertiserAcctEditRecordDetailService extends IService<AdvertiserAcctEditRecordDetail> {
    Page<QueryAdvertiserAcctEditRecordDetailRespVo> findPage(Long advertiserAcctEditRecordId,Integer pageIndex,Integer pageSize);
}

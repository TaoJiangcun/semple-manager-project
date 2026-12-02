package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvancesStatusRecord;
import com.semple.manager.base.vo.resp.QueryAdvancesStatusRecordRespVo;

/**
 * @author longfei
 * @classname AdvancesStatusRecordService
 * @date 2024-10-15 11:04
 * @description 垫款状态变更service
 */
public interface AdvancesStatusRecordService extends IService<AdvancesStatusRecord> {

    Page<QueryAdvancesStatusRecordRespVo> findAdvancesStatusRecordPage(Long advancesId, Integer pageIndex, Integer pageSize);
}

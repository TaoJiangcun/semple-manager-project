package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.OceanAdvertiserInfo;
import com.semple.manager.base.vo.resp.QueryOceanAdvertiserInfoRespVo;

import java.util.List;

public interface OceanAdvertiserInfoService extends IService<OceanAdvertiserInfo> {
     /**
       * @author feilong
       * @date 2025/6/4 10:59
       * @description 同步钱包下全部账户信息
       */
    Boolean syncOceanAdvertiserInfo(Long corporateId);

    void syncTask();

    Page<QueryOceanAdvertiserInfoRespVo> findById(Long corporateId,Long walletId, Integer pageIndex, Integer pageSize);
    Page<QueryOceanAdvertiserInfoRespVo> findPage(Long corporateId, Long walletId, List<Long> walletIds, Integer pageIndex, Integer pageSize);
}

package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.WalletTransRecordDetail;
import com.semple.manager.base.mapper.ocean.WalletTransRecordDetailMapper;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.service.ocean.WalletTransRecordDetailService;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 14:28
 * @description
 */
@Service
public class WalletTransRecordDetailServiceImpl extends ServiceImpl<WalletTransRecordDetailMapper, WalletTransRecordDetail> implements WalletTransRecordDetailService {
    @Autowired
    private WalletTransRecordDetailMapper walletTransRecordDetailMapper;

    @Autowired
    private AgentInfoService agentInfoService;

    @Override
    public List<WalletTransRecordDetailRespVo> findList(String tranId) {
        return walletTransRecordDetailMapper.findList(tranId);
    }

    @Override
    public Page<WalletTransRecordDetailRespVo> findPage(WalletTransRecordExportReqVo reqVo) {
        List<Long> agentIds = agentInfoService.queryAgentIdByCorporateIdAndPlatform(reqVo.getCorporateId(), null);
        reqVo.setAgentIds(agentIds);
        return walletTransRecordDetailMapper.findPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
    }
}

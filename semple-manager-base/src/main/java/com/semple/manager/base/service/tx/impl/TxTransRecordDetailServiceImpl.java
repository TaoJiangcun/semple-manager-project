package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.tx.TxTransRecordDetail;
import com.semple.manager.base.mapper.tx.TxTransRecordDetailMapper;
import com.semple.manager.base.service.tx.TxTransRecordDetailService;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 腾讯转账交易明细记录
 */
@Service
@Slf4j
public class TxTransRecordDetailServiceImpl extends ServiceImpl<TxTransRecordDetailMapper, TxTransRecordDetail> implements TxTransRecordDetailService {

    @Override
    public void batchInser(List<AddTransRecordDetailReqVo> list) {
        List<TxTransRecordDetail> detailList = new ArrayList<>();
        for (AddTransRecordDetailReqVo reqVo : list) {
            TxTransRecordDetail transRecordDetail = new TxTransRecordDetail();
            BeanUtils.copyProperties(reqVo, transRecordDetail);
            detailList.add(transRecordDetail);
        }
        baseMapper.batchInsert(detailList);
    }

    @Override
    public Page<QueryTransDetailRespVo> queryList(QueryTransDetailReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getAdvAcct())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getAdvAcct().trim());
            if (matcher.matches()) {
                reqVo.setAdvertiserId(Long.parseLong(reqVo.getAdvAcct()));
            } else {
                reqVo.setAdvertiserName(reqVo.getAdvAcct());
            }
        }
        if (!CollectionUtils.isEmpty(reqVo.getTranTime())) {
            if (reqVo.getTranTime().size() == 1) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
            } else if (reqVo.getTranTime().size() == 2) {
                reqVo.setTranStartTime(reqVo.getTranTime().get(0));
                reqVo.setTranEndTime(reqVo.getTranTime().get(1));
            }
        }
        Page<QueryTransDetailReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return baseMapper.queryList(page, reqVo);
    }

    @Override
    public Page<QueryTransDetailRespVo> queryPage(SupplementPageReqVo reqVo) {
        return baseMapper.queryPage(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
    }

    @Override
    public List<GetTransRecordRebateRespVo> getRebate(String id) {
        return baseMapper.getRebateInfo(id);
    }
}

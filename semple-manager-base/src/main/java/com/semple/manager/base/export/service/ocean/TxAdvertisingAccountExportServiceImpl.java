package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxAdvertiserAcctInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxAdvertiserAcctInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.tx.QueryTxAdvAcctReqVo;
import com.semple.manager.base.vo.resp.QueryTxAdvAcctRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feillong
 * @date 2025/1/1 17:01
 * @description: 广告账户导出实现类
 */
@Service
public class TxAdvertisingAccountExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TxAdvertiserAcctInfoService txAdvertiserAcctInfoService;


    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryTxAdvAcctReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryTxAdvAcctReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTxAdvAcctRespVo> page = txAdvertiserAcctInfoService.findPage(param.getCorporateId(), param.getCustId(), param.getAdvertiserName(), param.getPageIndex(), param.getPageSize());
        List<ExportTxAdvertiserAcctInfoVo> exportTxAdvertiserAcctInfoVos = BeanUtil.copyToList(page.getRecords(), ExportTxAdvertiserAcctInfoVo.class);
        exportTxAdvertiserAcctInfoVos.forEach(x -> x.setCreateTimeStr(DateUtils.dateTimeToStr(x.getCreateTime(), DateUtils.DATETIME_SHORT_FORMAT)));

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportTxAdvertiserAcctInfoVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

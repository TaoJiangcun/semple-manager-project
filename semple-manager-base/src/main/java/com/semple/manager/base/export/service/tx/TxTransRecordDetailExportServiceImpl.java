package com.semple.manager.base.export.service.tx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTxTransDetailVo;
import com.semple.manager.base.bean.vo.ExportXhsTransDetailVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.tx.TxTransRecordDetailService;
import com.semple.manager.base.service.xhs.XhsTransRecordDetailService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/8/12 15:21
 * @description: 腾讯交易记录详情导出
 */

@Service
public class TxTransRecordDetailExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TxTransRecordDetailService txTransRecordDetailService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        SupplementPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), SupplementPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransDetailRespVo> page = txTransRecordDetailService.queryPage(param);
        List<ExportTxTransDetailVo> exportXhsTransDetailVos = BeanUtil.copyToList(page.getRecords(), ExportTxTransDetailVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportXhsTransDetailVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.TransRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.QueryTransRecordRespVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/6 15:40
 * @description: 交易记录导出实现类
 */
@Service
public class TransRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private TransRecordService transRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryTransRecordListReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryTransRecordListReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryTransRecordRespVo> page = transRecordService.queryList(param);

        List<ExportTransRecordVo> transRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportTransRecordVo.class);
        transRecordVoList.forEach(x -> x.setTranStatusStr(TransferStatusEnum.getByStatus(x.getTranStatus()).getMsg()));

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(transRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

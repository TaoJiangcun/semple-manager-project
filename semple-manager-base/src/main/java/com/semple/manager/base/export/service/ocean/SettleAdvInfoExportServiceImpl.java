package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportSettleAdvInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.SettleAdvInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.resp.SettleAdvInfoRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class SettleAdvInfoExportServiceImpl extends AbstractExtendStrategy {


    @Autowired
    private SettleAdvInfoService settleAdvInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        log.info("运营结算 账户导出参数 reqVO:{}", JsonUtils.toJson(reqVO));
        String param = reqVO.getJsonParam();
        List<SettleAdvInfoRespVo> list = settleAdvInfoService.queryList(param);
        List<ExportSettleAdvInfoRecordVo> exportList = BeanUtil.copyToList(list, ExportSettleAdvInfoRecordVo.class);
        Page<T> pageVO = new Page<>(1, 5000, list.size());
        pageVO.setPages(1);
        pageVO.setRecords(exportList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

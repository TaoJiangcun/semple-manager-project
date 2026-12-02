package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAdvertiserAcctInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AdvertiserAcctInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryAdvAcctReqVo;
import com.semple.manager.base.vo.resp.QueryAdvAcctRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/1/1 17:01
 * @description: 广告账户导出实现类
 */
@Service
public class AdvertisingAccountExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private AdvertiserAcctInfoService advertiseAcctInfoService;


    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryAdvAcctReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryAdvAcctReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryAdvAcctRespVo> page = advertiseAcctInfoService.queryList(param);

        List<ExportAdvertiserAcctInfoVo> advertiserAcctInfoVoList = BeanUtil.copyToList(page.getRecords(), ExportAdvertiserAcctInfoVo.class);
        advertiserAcctInfoVoList.forEach(x -> x.setAcctStatusStr(x.getAcctStatus() == 1 ? "启用" : "禁用"));

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(advertiserAcctInfoVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

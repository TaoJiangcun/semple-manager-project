package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAccountPenaltyRecordVo;
import com.semple.manager.base.enums.*;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AccountPenaltyService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryAccountPenaltyReqVo;
import com.semple.manager.base.vo.resp.QueryAccountPenaltyRespVo;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年08月04日 18:04
 * @description
 */
@Slf4j
@Service
public class AccountPenaltyExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private AccountPenaltyService accountPenaltyService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryAccountPenaltyReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryAccountPenaltyReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryAccountPenaltyRespVo> page = accountPenaltyService.findPage(param.getCorporateId(), param.getApprovalStatus(), param.getCustId(), param.getAdvertiserName(),null, param.getPageIndex(), param.getPageSize());
        List<ExportAccountPenaltyRecordVo> exportAccountPenaltyRecordVos = BeanUtil.copyToList(page.getRecords(), ExportAccountPenaltyRecordVo.class);
        exportAccountPenaltyRecordVos.forEach(x -> {
            x.setApprovalStatusStr(ApprovalStatusLocalEnum.getByCode(x.getApprovalStatus()).getValue());
            x.setCreateTimeStr(DateUtil.format(x.getCreateTime(), DateUtils.DATETIME_SHORT_FORMAT));
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportAccountPenaltyRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

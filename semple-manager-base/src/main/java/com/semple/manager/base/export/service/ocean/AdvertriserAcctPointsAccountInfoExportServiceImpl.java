package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportPointsAccountInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AccountViolationDetailsService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryPointsAccountInfoReqVo;
import com.semple.manager.base.vo.resp.PointsAccountInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年06月20日 10:31
 * @description
 */
@Service
public class AdvertriserAcctPointsAccountInfoExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private AccountViolationDetailsService accountViolationDetailsService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryPointsAccountInfoReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryPointsAccountInfoReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<PointsAccountInfo> page = accountViolationDetailsService.queryPointsAccountInfo(param);
        List<ExportPointsAccountInfoRecordVo> advancesApprovalRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportPointsAccountInfoRecordVo.class);
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(advancesApprovalRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

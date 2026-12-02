package com.semple.manager.base.export.service.ocean;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAdvSubjectConsumeVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AdvSubjectConsumeService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryAdvSubjectConsumeReqVo;
import com.semple.manager.base.vo.resp.AdvSujectConsumeRespVo;
import com.semple.manager.base.vo.resp.CustInfoRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdvSubjectConsumeExportServiceImpl extends AbstractExtendStrategy {



    @Autowired
    private AdvSubjectConsumeService advSubjectConsumeService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryAdvSubjectConsumeReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryAdvSubjectConsumeReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<AdvSujectConsumeRespVo> page = advSubjectConsumeService.queryList(param);
        List<ExportAdvSubjectConsumeVo> exportAdvSubjectConsumeVoList = page.getRecords().stream().map(item -> {
                ExportAdvSubjectConsumeVo exportAdvSubjectConsumeVo = new ExportAdvSubjectConsumeVo();
                exportAdvSubjectConsumeVo.setCompanyName(item.getCompanyName());
                if (!CollectionUtils.isEmpty(item.getCustList())) {
                    String custName = "";
                    for (CustInfoRespVo cust : item.getCustList()) {
                        custName = custName.concat(cust.getCustName().concat("/").concat(cust.getResponsName()).concat(","));
                    }
                    custName = custName.substring(0, custName.length() - 1);
                    exportAdvSubjectConsumeVo.setCustName(custName);
                }
                exportAdvSubjectConsumeVo.setTotalCost(item.getTotalCost());
                exportAdvSubjectConsumeVo.setAssconciaNum(item.getAssconciaNum());
                exportAdvSubjectConsumeVo.setCumulativePayAmount(item.getCumulativePayAmount());
                exportAdvSubjectConsumeVo.setCumulativeRefundAmount(item.getCumulativeRefundAmount());
                exportAdvSubjectConsumeVo.setActualPayAmount(item.getActualPayAmount());
                exportAdvSubjectConsumeVo.setPayRate(item.getPayRate());
                exportAdvSubjectConsumeVo.setInvoicedAmount(item.getInvoicedAmount());
                exportAdvSubjectConsumeVo.setToBeInvoicedAmount(item.getToBeInvoicedAmount());
                return exportAdvSubjectConsumeVo;
            }).collect(Collectors.toList());
        log.info("主体消耗列表：{}", JsonUtils.toJson(exportAdvSubjectConsumeVoList));
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(exportAdvSubjectConsumeVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

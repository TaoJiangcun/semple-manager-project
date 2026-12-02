package com.semple.manager.base.export.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportContractApprovalRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.QueryContractApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryContractApprovalRespVo;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ContractApprovalExportServiceImpl extends AbstractExtendStrategy {



    @Autowired
    private ContractApprovalMapper contractApprovalMapper;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryContractApprovalReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryContractApprovalReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryContractApprovalRespVo> listRespVoPage = contractApprovalMapper.findPage(new Page<>(reqVO.getPageIndex(), reqVO.getPageSize()),1,param.getCorporateId(),null,param.getApprovalStatusCode(), null, param.getPlatformName(),param.getCustId(),param.getCompanyPrincipa(),param.getCustPrincipal(),param.getApplicantId());
        List<ExportContractApprovalRecordVo> exportContractApprovalRecordVos = BeanUtil.copyToList(listRespVoPage.getRecords(), ExportContractApprovalRecordVo.class);
        exportContractApprovalRecordVos.forEach(x -> {
            x.setStartTimeStr(DateUtil.format(x.getStartTime(), DateUtils.DATETIME_SHORT_FORMAT));
            x.setEndTimeStr(DateUtil.format(x.getEndTime(), DateUtils.DATETIME_SHORT_FORMAT));
            if (StringUtils.hasLength(x.getOriginalFiles())){
                JSONArray jsonArray = new JSONArray(x.getOriginalFiles());
                x.setOriginalFiles(jsonArray.join(",").replaceAll("\"", ""));
            }
            if (StringUtils.hasLength(x.getUpdatedFiles())){
                JSONArray jsonArray = new JSONArray(x.getUpdatedFiles());
                x.setUpdatedFiles(jsonArray.join(",").replaceAll("\"", ""));
            }
        });
        Page<T> pageVO = buildPageVO(listRespVoPage);
        pageVO.setRecords(exportContractApprovalRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

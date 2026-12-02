package com.semple.manager.base.export.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportContractApprovalRecordVo;
import com.semple.manager.base.bean.vo.ExportContractAssociationApprovalRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.service.ContractAssociationApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryContractAssociationApprovalReqVo;
import com.semple.manager.base.vo.req.xhs.QueryContractApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryContractApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryContractAssociationApprovalRespVo;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ContractAssociationApprovalExportServiceImpl extends AbstractExtendStrategy {



    @Autowired
    private ContractAssociationApprovalService contractAssociationApprovalService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryContractAssociationApprovalReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryContractAssociationApprovalReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryContractAssociationApprovalRespVo> listRespVoPage = contractAssociationApprovalService.findPage(param);
        List<ExportContractAssociationApprovalRecordVo> exportContractApprovalRecordVos = BeanUtil.copyToList(listRespVoPage.getRecords(), ExportContractAssociationApprovalRecordVo.class);
        exportContractApprovalRecordVos.forEach(x -> {
            x.setCreateTimeStr(DateUtil.format(x.getCreateTime(), DateUtils.DATETIME_SHORT_FORMAT));
            if (StringUtils.hasLength(x.getArchivedFiles())){
                x.setArchivedFiles(x.getArchivedFiles().replaceAll("\"", ""));
            }
            if (StringUtils.hasLength(x.getRelatedScreenshot())){
                x.setRelatedScreenshot(x.getRelatedScreenshot().replaceAll("\"", ""));
            }
        });
        Page<T> pageVO = buildPageVO(listRespVoPage);
        pageVO.setRecords(exportContractApprovalRecordVos.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

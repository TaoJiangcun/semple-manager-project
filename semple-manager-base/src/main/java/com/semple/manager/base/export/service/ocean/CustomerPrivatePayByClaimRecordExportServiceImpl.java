package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportPrivatePayByClaimRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerPrivatePayRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustPrivPayRecordReqVo;
import com.semple.manager.base.vo.resp.QueryCustPriPayRecordRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/3/31 11:48
 * @description: 认领打款-对私导出
 */
@Service
public class CustomerPrivatePayByClaimRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerPrivatePayRecordService customerPrivatePayRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryCustPrivPayRecordReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryCustPrivPayRecordReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustPriPayRecordRespVo> page = customerPrivatePayRecordService.queryList(param);

        List<ExportPrivatePayByClaimRecordVo> privatePayByClaimRecordVoList = page.getRecords().stream().map(x -> {
            ExportPrivatePayByClaimRecordVo recordVo = BeanUtil.copyProperties(x, ExportPrivatePayByClaimRecordVo.class);
            recordVo.setResponsName(x.getResponsName().concat("/").concat(x.getResponsDept()));
            recordVo.setPayAmountStr(x.getPayAmount().toPlainString());
            recordVo.setExtraAmountStr(x.getExtraAmount() != null ? x.getExtraAmount().toPlainString() : null);
            recordVo.setApprovalStatusStr(x.getApprovalStatus() == 1 ? "待审核" : x.getApprovalStatus() == 2 ? "已审核" : "已驳回");
            return recordVo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(privatePayByClaimRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportPrivatePayRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerPrivatePayRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustPrivPayRecordReqVo;
import com.semple.manager.base.vo.resp.CustPriPayRecordPageRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/3/31 15:20
 * @description: 对私打款
 */
@Service
public class CustomerPrivatePayRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerPrivatePayRecordService customerPrivatePayRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryCustPrivPayRecordReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryCustPrivPayRecordReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<CustPriPayRecordPageRespVo> page = customerPrivatePayRecordService.pageList(param);

        List<ExportPrivatePayRecordVo> privatePayRecordVoList = page.getRecords().stream().map(x -> {
            ExportPrivatePayRecordVo recordVo = BeanUtil.copyProperties(x, ExportPrivatePayRecordVo.class);
            recordVo.setReceivedTimeStr(DateUtil.format(x.getReceivedTime(), DateUtils.DATETIME_FORMAT));
            recordVo.setPayAmountStr(x.getPayAmount().toPlainString());
            recordVo.setClaimTimeStr(DateUtil.format(x.getClaimTime(), DateUtils.DATETIME_SHORT_FORMAT));
            recordVo.setApprovalStatusStr(ObjectUtil.equal(x.getApprovalStatus(), 1) ? "待审核" : "已审核");
            return recordVo;
        }).collect(Collectors.toList());

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(privatePayRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

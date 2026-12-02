package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.CustPayRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerPayRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryClaimListReqVo;
import com.semple.manager.base.vo.req.QueryCustPayRecordListReqVo;
import com.semple.manager.base.vo.resp.ExportClaimListRespVo;
import com.semple.manager.base.vo.resp.QueryClaimListRespVo;
import com.semple.manager.base.vo.resp.QueryCustPayRecordListRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2026年02月02日 14:20
 * @description
 */
@Service
public class CustomerPayClaimRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerPayRecordService customerPayRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryClaimListReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryClaimListReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryClaimListRespVo> page = customerPayRecordService.queryClaimList(param);

        List<ExportClaimListRespVo> custPayRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportClaimListRespVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(custPayRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

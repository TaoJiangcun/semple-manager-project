package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.CustPayRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerPayRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustPayRecordListReqVo;
import com.semple.manager.base.vo.resp.QueryCustPayRecordListRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/6 18:16
 * @description: 对公打款导出实现类
 */
@Service
public class CustomerPayRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerPayRecordService customerPayRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryCustPayRecordListReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryCustPayRecordListReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustPayRecordListRespVo> page = customerPayRecordService.queryByPage(param);

        List<CustPayRecordVo> custPayRecordVoList = BeanUtil.copyToList(page.getRecords(), CustPayRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(custPayRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

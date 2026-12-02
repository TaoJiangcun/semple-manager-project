package com.semple.manager.base.export.service.ocean;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportCustomerInfoVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustomerInfoPageReqVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/7 10:36
 * @description: 客户列表导出实现类
 */
@Service
public class CustomerInfoExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerInfoService customerInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryCustomerInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryCustomerInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<ExportCustomerInfoVo> page = customerInfoService.findExportPage(param);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(page.getRecords().stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

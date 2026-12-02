package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportAfterPointApplicationVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.AfterPointApplicationService;
import com.semple.manager.base.vo.req.AfterPointApplicationPageReqVo;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.resp.AfterPointApplicationRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/8/5 18:09
 * @description:
 */
@Service
public class AfterPointApplicationExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private AfterPointApplicationService afterPointApplicationService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {

        AfterPointApplicationPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), AfterPointApplicationPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<AfterPointApplicationRespVo> page = afterPointApplicationService.pageList(param);

        List<ExportAfterPointApplicationVo> list = BeanUtil.copyToList(page.getRecords(), ExportAfterPointApplicationVo.class);
        list.forEach(x->{
            x.setTotalConsumeStr(x.getTotalConsume().toPlainString());
            x.setAfterPolicyStr(x.getAfterPolicy().toPlainString());
            x.setAfterAmountStr(x.getAfterAmount().toPlainString());
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(list.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }

}

package com.semple.manager.base.export.service.xhs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportXhsAdvertiserAcctInfoRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.xhs.XhsAdvertiserAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsAdvertiserAcctInfoRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/4/22 16:31
 * @description: 导出小红书广告账户
 */
@Service
public class XhsAdvertiserAcctInfoRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private XhsAdvertiserAcctInfoService xhsAdvertiserAcctInfoService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        XhsAdvertiserAcctInfoPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), XhsAdvertiserAcctInfoPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryXhsAdvertiserAcctInfoRespVo> page = xhsAdvertiserAcctInfoService.findPage(param);

        List<ExportXhsAdvertiserAcctInfoRecordVo> xhsAdvertiserAcctInfoRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportXhsAdvertiserAcctInfoRecordVo.class);
        xhsAdvertiserAcctInfoRecordVoList.forEach(x -> {
            x.setResponsInfo(x.getResponsName() + "/" + x.getResponsDept());
            x.setOpenTimeStr(DateUtil.format(x.getOpenTime(), DateUtils.DATETIME_FORMAT));
            x.setCreatedTimeStr(DateUtil.format(x.getCreatedTime(), DateUtils.DATETIME_FORMAT));
            x.setPublicPolicyStr(x.getPublicPolicy() != null ? x.getPublicPolicy().toPlainString() : null);
            x.setPublicAfterStr(x.getPublicAfter() != null ? x.getPublicAfter().toPlainString() : null);
            x.setPrivatePolicyStr(x.getPrivatePolicy() != null ? x.getPrivatePolicy().toPlainString() : null);
            x.setPrivateAfterStr(x.getPrivateAfter() != null ? x.getPrivateAfter().toPlainString() : null);
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(xhsAdvertiserAcctInfoRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}

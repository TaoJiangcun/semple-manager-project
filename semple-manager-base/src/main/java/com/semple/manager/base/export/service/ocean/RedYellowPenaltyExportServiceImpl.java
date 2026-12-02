package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportRedYellowPenaltyRecordVo;
import com.semple.manager.base.enums.ApprovalStatusLocalEnum;
import com.semple.manager.base.enums.RedYellowCardTypeEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.RedYellowPenaltyService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.resp.QueryRedYellowPenaltyRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 红黄牌扣罚异步导出服务，复用列表筛选条件及当前调用方的数据权限。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Service
public class RedYellowPenaltyExportServiceImpl extends AbstractExtendStrategy {

    /**
     * 红黄牌扣罚查询服务。
     */
    @Autowired
    private RedYellowPenaltyService redYellowPenaltyService;

    /**
     * 分页读取导出数据并将状态、牌类型及时间转换为展示文本。
     *
     * @param <T>   导出框架要求的行类型，实际承载红黄牌扣罚导出行
     * @param reqVO 当前导出页码、每页数量及序列化筛选条件
     * @return 当前页的红黄牌扣罚导出行及分页统计
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryRedYellowPenaltyReqVo query = JSONUtil.toBean(reqVO.getJsonParam(), QueryRedYellowPenaltyReqVo.class);
        query.setPageIndex(reqVO.getPageIndex());
        query.setPageSize(reqVO.getPageSize());
        Page<QueryRedYellowPenaltyRespVo> page = redYellowPenaltyService.findPage(query.getCorporateId(), query);
        List<ExportRedYellowPenaltyRecordVo> rows = page.getRecords().stream().map(this::toExportRow).toList();
        Page<T> result = buildPageVO(page);
        // EasyPOI 会移除已写入的行，导出框架需要可变列表。
        result.setRecords(rows.stream().map(row -> (T) row).collect(Collectors.toCollection(ArrayList::new)));
        return result;
    }

    /**
     * 将查询结果转换为导出行，保留长整型 ID 的完整文本。
     *
     * @param source 红黄牌扣罚查询结果
     * @return 含中文状态、牌类型和格式化时间的导出行
     */
    private ExportRedYellowPenaltyRecordVo toExportRow(QueryRedYellowPenaltyRespVo source) {
        ExportRedYellowPenaltyRecordVo row = new ExportRedYellowPenaltyRecordVo();
        ApprovalStatusLocalEnum status = ApprovalStatusLocalEnum.getByCode(source.getApprovalStatus());
        RedYellowCardTypeEnum cardType = RedYellowCardTypeEnum.getByCode(source.getCardType());
        row.setApprovalStatusStr(status != null ? status.getValue() : "");
        row.setCustName(source.getCustName());
        row.setAdvertiserId(source.getAdvertiserId() != null ? source.getAdvertiserId().toString() : "");
        row.setAdvertiserName(source.getAdvertiserName());
        row.setCardTypeStr(cardType != null ? cardType.getValue() : "");
        row.setPenaltyAmount(source.getPenaltyAmount());
        row.setCustomerReserveAcctName(source.getCustomerReserveAcctName());
        row.setAccountPenaltyId(source.getAccountPenaltyId() != null ? source.getAccountPenaltyId().toString() : "");
        row.setRemark(source.getRemark());
        row.setCreateName(source.getCreateName());
        row.setCreateTimeStr(source.getCreateTime() != null ? DateUtil.format(source.getCreateTime(), DateUtils.DATETIME_SHORT_FORMAT) : "");
        return row;
    }
}

package com.semple.manager.base.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportRedYellowPenaltyRecordVo;
import com.semple.manager.base.controller.ocean.RedYellowPenaltyController;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.RedYellowPenaltyExportServiceImpl;
import com.semple.manager.base.service.ocean.RedYellowPenaltyService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.resp.ExportRespVO;
import com.semple.manager.base.vo.resp.QueryRedYellowPenaltyRespVo;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 红黄牌扣罚导出的筛选条件、工作簿内容及请求企业边界测试。
 *
 * @author  huyao
 * @date    2026/10/27
 */
class RedYellowPenaltyExportTest {

    private final RedYellowPenaltyService records = mock(RedYellowPenaltyService.class);
    private final RedYellowPenaltyExportServiceImpl exporter = new RedYellowPenaltyExportServiceImpl();
    private final RedYellowPenaltyController controller = new RedYellowPenaltyController();

    /**
     * 装配真实导出转换器及无需数据库的分页数据。
     */
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(exporter, "redYellowPenaltyService", records);
        ReflectionTestUtils.setField(controller, "redYellowPenaltyService", records);
        QueryRedYellowPenaltyRespVo record = new QueryRedYellowPenaltyRespVo();
        record.setApprovalStatus(3);
        record.setCardType(3);
        record.setCustName("测试客户");
        record.setAdvertiserId(9007199254740993L);
        record.setAdvertiserName("测试账户");
        record.setAccountPenaltyId(9007199254740995L);
        record.setPenaltyAmount(new BigDecimal("12.34"));
        record.setCustomerReserveAcctName("对公备款");
        record.setCreateName("申请人");
        record.setCreateTime(new Date(0));
        Page<QueryRedYellowPenaltyRespVo> page = new Page<>(2, 5000, 1);
        page.setRecords(List.of(record));
        when(records.findPage(anyLong(), any())).thenReturn(page);
    }

    /**
     * 导出保留列表筛选条件，由框架控制分页，并输出中文状态及完整 ID 文本。
     */
    @Test
    void exportKeepsFiltersAndFullLengthIds() {
        QueryRedYellowPenaltyReqVo query = query();
        Page<ExportRedYellowPenaltyRecordVo> result = exporter.getExportData(new ExportReqVO(2, 5000, JSONUtil.toJsonStr(query)));
        ArgumentCaptor<QueryRedYellowPenaltyReqVo> filters = ArgumentCaptor.forClass(QueryRedYellowPenaltyReqVo.class);
        verify(records).findPage(eq(1L), filters.capture());
        assertEquals("customer", filters.getValue().getCustId());
        assertEquals("账户关键字", filters.getValue().getAdvertiserName());
        assertEquals(1, filters.getValue().getApprovalStatus());
        assertEquals(3, filters.getValue().getCardType());
        assertEquals(99L, filters.getValue().getAccountPenaltyId());
        assertEquals(2, filters.getValue().getPageIndex());
        assertEquals(5000, filters.getValue().getPageSize());
        ExportRedYellowPenaltyRecordVo row = result.getRecords().getFirst();
        assertEquals("已同意", row.getApprovalStatusStr());
        assertEquals("0.75张黄牌", row.getCardTypeStr());
        assertEquals("9007199254740993", row.getAdvertiserId());
        assertEquals("9007199254740995", row.getAccountPenaltyId());
        assertEquals(new BigDecimal("12.34"), row.getPenaltyAmount());
    }

    /**
     * 通过真实导出框架生成工作簿，验证表头顺序和 ID 单元格类型。
     *
     * @throws Exception 工作簿关闭失败时抛出
     */
    @Test
    void workbookHasRequiredColumnsAndTextIds() throws Exception {
        ExportRespVO result = exporter.startExport(query(), ExportTypeEnum.RED_YELLOW_PENALTY_LIST, ExportRedYellowPenaltyRecordVo.class);
        try (Workbook workbook = result.getWorkbook()) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = null;
            for (Row row : sheet) {
                if (row.getCell(0) != null && "审批状态".equals(row.getCell(0).toString())) {
                    header = row;
                    break;
                }
            }
            assertNotNull(header);
            String[] titles = {"审批状态", "所属客户", "账户ID", "账户名称", "红黄牌类型", "扣罚金额", "资金账户", "关联记录ID", "备注", "添加人", "添加时间"};
            assertEquals(titles.length, header.getLastCellNum());
            for (int index = 0; index < titles.length; index++) {
                assertEquals(titles[index], header.getCell(index).getStringCellValue());
            }
            Row data = sheet.getRow(header.getRowNum() + 1);
            assertEquals(CellType.STRING, data.getCell(2).getCellType());
            assertEquals("9007199254740993", data.getCell(2).getStringCellValue());
            assertEquals("9007199254740995", data.getCell(7).getStringCellValue());
            assertEquals(1L, result.getTotal());
        }
    }

    /**
     * 导出请求体中的企业值不能覆盖请求头的企业边界。
     */
    @Test
    void exportUsesCorporateHeader() {
        RedYellowPenaltyExportServiceImpl task = mock(RedYellowPenaltyExportServiceImpl.class);
        ReflectionTestUtils.setField(controller, "redYellowPenaltyExportService", task);
        QueryRedYellowPenaltyReqVo query = query();
        query.setCorporateId(999L);
        controller.exportRedYellowPenaltyRecord(1L, "user", query);
        verify(task).executeExport(argThat(value -> ((QueryRedYellowPenaltyReqVo) value).getCorporateId().equals(1L)),
                eq(ExportTypeEnum.RED_YELLOW_PENALTY_LIST), eq("user"), eq(ExportRedYellowPenaltyRecordVo.class), eq(ExportSourceTypeEnum.OCEAN));
    }

    /**
     * 列表请求同样使用请求头企业值，并保留筛选条件。
     */
    @Test
    void listUsesCorporateHeader() {
        QueryRedYellowPenaltyReqVo query = query();
        query.setCorporateId(999L);
        controller.findPage(1L, query);
        verify(records).findPage(eq(1L), argThat(value -> value.getCorporateId().equals(1L) && "customer".equals(value.getCustId())));
    }

    /**
     * 创建包含全部业务筛选条件的查询对象。
     *
     * @return 红黄牌扣罚查询条件
     */
    private QueryRedYellowPenaltyReqVo query() {
        QueryRedYellowPenaltyReqVo query = new QueryRedYellowPenaltyReqVo();
        query.setCorporateId(1L);
        query.setCustId("customer");
        query.setAdvertiserName("账户关键字");
        query.setAccountPenaltyId(99L);
        query.setApprovalStatus(1);
        query.setCardType(3);
        return query;
    }
}

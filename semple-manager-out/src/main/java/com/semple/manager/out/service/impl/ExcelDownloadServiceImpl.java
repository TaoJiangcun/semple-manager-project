package com.semple.manager.out.service.impl;

import com.semple.manager.common.service.ExcelDownloadService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: ExcelDownloadServiceImpl
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/10 14:47
 * @Version: 1.0
 */
@Service
public class ExcelDownloadServiceImpl implements ExcelDownloadService {


    public ResponseEntity<byte[]> downloadExcel(List<Map<String, Object>> list) {
        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();
        // 创建表单
        Sheet sheet = workbook.createSheet("Sheet1");
        // 创建表头
        Row headerRow = sheet.createRow(0);

        int j = 0;
        int k = 0;

        boolean customer_name = true;
        boolean advertiser_id = true;
        // 添加一些数据
        for (int i = 0; i < list.size(); i++) {
            j = 0;
            k = 0;
            Map<String, Object> map = list.get(i);
            Row dataRow = sheet.createRow(i + 1);
            dataRow.createCell(0).setCellValue(i + 1);
            if (null != map.get("customer_name")) {
                dataRow.createCell(j + k + 1).setCellValue(map.get("customer_name").toString());
            } else {
                j--;
                customer_name = false;
            }
            if (null != map.get("advertiser_id")) {
                dataRow.createCell(j + k + 2).setCellValue(map.get("advertiser_id").toString());
            } else {
                k--;
                advertiser_id = false;
            }
            if (null != map.get("stat_cost")) {
                dataRow.createCell(j + k + 3).setCellValue(map.get("stat_cost").toString());
            }
            if (null != map.get("stat_cost_percentage")) {
                dataRow.createCell(j + k + 4).setCellValue(map.get("stat_cost_percentage").toString());
            }
            if (null != map.get("show_cnt")) {
                dataRow.createCell(j + k + 5).setCellValue(map.get("show_cnt").toString());
            }
            if (null != map.get("show_cnt_percentage")) {
                dataRow.createCell(j + k + 6).setCellValue(map.get("show_cnt_percentage").toString());
            }
            if (null != map.get("cpm_platform")) {
                dataRow.createCell(j + k + 7).setCellValue(map.get("cpm_platform").toString());
            }
            if (null != map.get("cpm_platform_percentage")) {
                dataRow.createCell(j + k + 8).setCellValue(map.get("cpm_platform_percentage").toString());
            }
            if (null != map.get("click_cnt")) {
                dataRow.createCell(j + k + 9).setCellValue(map.get("click_cnt").toString());
            }
            if (null != map.get("click_cnt_percentage")) {
                dataRow.createCell(j + k + 10).setCellValue(map.get("click_cnt_percentage").toString());
            }
            if (null != map.get("ctr")) {
                dataRow.createCell(j + k + 11).setCellValue(map.get("ctr").toString());
            }
            if (null != map.get("ctr_percentage")) {
                dataRow.createCell(j + k + 12).setCellValue(map.get("ctr_percentage").toString());
            }
            if (null != map.get("cpc_platform")) {
                dataRow.createCell(j + k + 13).setCellValue(map.get("cpc_platform").toString());
            }
            if (null != map.get("cpc_platform_percentage")) {
                dataRow.createCell(j + k + 14).setCellValue(map.get("cpc_platform_percentage").toString());
            }
            if (null != map.get("convert_cnt")) {
                dataRow.createCell(j + k + 15).setCellValue(map.get("convert_cnt").toString());
            }
            if (null != map.get("convert_cnt_percentage")) {
                dataRow.createCell(j + k + 16).setCellValue(map.get("convert_cnt_percentage").toString());
            }
            if (null != map.get("conversion_cost")) {
                dataRow.createCell(j + k + 17).setCellValue(map.get("conversion_cost").toString());
            }
            if (null != map.get("conversion_cost_percentage")) {
                dataRow.createCell(j + k + 18).setCellValue(map.get("conversion_cost_percentage").toString());
            }
            if (null != map.get("conversion_rate")) {
                dataRow.createCell(j + k + 19).setCellValue(map.get("conversion_rate").toString());
            }
            if (null != map.get("conversion_rate_percentage")) {
                dataRow.createCell(j + k + 20).setCellValue(map.get("conversion_rate_percentage").toString());
            }
            if (null != map.get("deep_convert_cnt")) {
                dataRow.createCell(j + k + 21).setCellValue(map.get("deep_convert_cnt").toString());
            }
            if (null != map.get("deep_convert_cnt_percentage")) {
                dataRow.createCell(j + k + 22).setCellValue(map.get("deep_convert_cnt_percentage").toString());
            }
            if (null != map.get("deep_convert_cost")) {
                dataRow.createCell(j + k + 23).setCellValue(map.get("deep_convert_cost").toString());
            }
            if (null != map.get("deep_convert_cost_percentage")) {
                dataRow.createCell(j + k + 24).setCellValue(map.get("deep_convert_cost_percentage").toString());
            }
            if (null != map.get("deep_convert_rate")) {
                dataRow.createCell(j + k + 25).setCellValue(map.get("deep_convert_rate").toString());
            }
            if (null != map.get("deep_convert_rate_percentage")) {
                dataRow.createCell(j + k + 26).setCellValue(map.get("deep_convert_rate_percentage").toString());
            }
        }


        headerRow.createCell(0).setCellValue("序号");
        if(customer_name) {
            headerRow.createCell(1).setCellValue("公司名称");
        }
        if(advertiser_id) {
            headerRow.createCell(j + k + 2).setCellValue("账户ID");
        }
        headerRow.createCell(j + k + 3).setCellValue("消耗");
        headerRow.createCell(j + k + 4).setCellValue("消耗百分比");
        headerRow.createCell(j + k + 5).setCellValue("展示次数");
        headerRow.createCell(j + k + 6).setCellValue("展示次数百分比");
        headerRow.createCell(j + k + 7).setCellValue("平均千次展现费用");
        headerRow.createCell(j + k + 8).setCellValue("平均千次展现费用百分比");
        headerRow.createCell(j + k + 9).setCellValue("点击次数");
        headerRow.createCell(j + k + 10).setCellValue("点击次数百分比");
        headerRow.createCell(j + k + 11).setCellValue("点击率");
        headerRow.createCell(j + k + 12).setCellValue("点击率百分比");
        headerRow.createCell(j + k + 13).setCellValue("平均点击单价");
        headerRow.createCell(j + k + 14).setCellValue("平均点击单价百分比");
        headerRow.createCell(j + k + 15).setCellValue("转化数");
        headerRow.createCell(j + k + 16).setCellValue("转化数百分比");
        headerRow.createCell(j + k + 17).setCellValue("平均转化成本");
        headerRow.createCell(j + k + 18).setCellValue("平均转化成本百分比");
        headerRow.createCell(j + k + 19).setCellValue("转化率");
        headerRow.createCell(j + k + 20).setCellValue("转化率百分比");
        headerRow.createCell(j + k + 21).setCellValue("深度转化数");
        headerRow.createCell(j + k + 22).setCellValue("深度转化数百分比");
        headerRow.createCell(j + k + 23).setCellValue("深度转化成本");
        headerRow.createCell(j + k + 24).setCellValue("深度转化成本百分比");
        headerRow.createCell(j + k + 25).setCellValue("深度转化率");
        headerRow.createCell(j + k + 26).setCellValue("深度转化率百分比");

            // 写入到字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                workbook.write(baos);
                byte[] excelBytes = baos.toByteArray();
                baos.close();

                // 关闭工作簿资源
                workbook.close();

                //文件名
                LocalDateTime now = LocalDateTime.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                String currentTime = now.format(formatter);

                String fileName = "data_"+currentTime;
                // 设置HTTP响应头
                HttpHeaders headers = new HttpHeaders();
                headers.add("Content-Disposition", "attachment; filename="+fileName+".xlsx");
                headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
                headers.add("Pragma", "no-cache");
                headers.add("Expires", "0");

                return ResponseEntity.ok()
                        .headers(headers)
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(excelBytes);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

    }
}

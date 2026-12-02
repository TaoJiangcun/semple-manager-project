/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.report.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 小红书报表-单spu单客户表实体类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Data
@TableName("xhs_report_import_spu_cust")
public class XhsReportImportSpuCust {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 日期 (yyyy-MM-dd)
     */
    @ExcelColumn(value = 0,  title = "日期")
    private String dateStr;

    /**
     * 客户主体名称
     */
    @ExcelColumn(value = 1,  title = "客户主体名称")
    private String custSubjectName;

    /**
     * 客户主体ID
     */
    @ExcelColumn(value = 2,  title = "客户主体ID")
    private String custSubjectId;

    /**
     * spu ID
     */
    @ExcelColumn(value = 3,  title = "spuID")
    private String spuId;

    /**
     * spu称
     */
    @ExcelColumn(value = 4,  title = "spu称")
    private String spuName;

    /**
     * 专业号一级行业
     */
    @ExcelColumn(value = 5,  title = "专业号一级行业")
    private String primaryIndustry;

    /**
     * 专业号二级行业
     */
    @ExcelColumn(value = 6,  title = "专业号二级行业")
    private String secondIndustry;

    /**
     * SPU广告流水
     */
    @ExcelColumn(value = 7,  title = "SPU广告流水")
    private BigDecimal spuAdRevenue;


    /**
     * 公司ID
     */
    private Long corporateId;
}

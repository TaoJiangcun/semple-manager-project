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
package com.semple.manager.report.bean.vo;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

/**
 * 小红书报表-单spu单客户表实体类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Data
public class ImportSpuCustVo {


    /**
     * 日期 (yyyy-MM-dd)
     */
    @Alias("日期")
    private String dateStr;

    /**
     * 客户主体名称
     */
    @Alias("客户主体名称")
    private String custSubjectName;

    /**
     * 客户主体ID
     */
    @Alias("客户主体ID")
    private String custSubjectId;

    /**
     * spu名称
     */
    @Alias("SPU名称")
    private String spuName;

    /**
     * spu ID
     */
    @Alias("SPU_ID")
    private String spuId;

    /**
     * 专业号一级行业
     */
    @Alias("专业号一级行业")
    private String primaryIndustry;

    /**
     * 专业号二级行业
     */
    @Alias("专业号二级行业")
    private String secondIndustry;

    /**
     * SPU广告流水
     */
    @Alias("SPU广告流水")
    private String spuAdRevenue;
}

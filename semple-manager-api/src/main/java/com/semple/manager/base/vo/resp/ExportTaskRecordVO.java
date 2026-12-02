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
package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.Date;

/**
 * 导出任务记录视图实体类
 *
 * @author zengzhewen
 * @since 2024-12-31
 */
@Data
public class ExportTaskRecordVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 导出类型
     */
    @JsonIgnore
    private Integer exportType;
    /**
     * 导出描述
     */
    private String exportDescription;
    /**
     * 导出文件地址
     */
    private String fileUrl;
    /**
     * 导出文件名称
     */
    private String fileName;
    /**
     * 导出状态（1：导出中 2：导出成功 3：导出失败）
     */
    private String exportStatusStr;

    /**
     * 导出状态
     */
    @JsonIgnore
    private Integer exportStatus;
    /**
     * 耗时
     */
    private String timeConsum;
    /**
     * 导出记录数
     */
    private Integer total;

    /**
     * 导出时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 创建人
     */
    @JsonIgnore
    private String createBy;

    /**
     * 创建人
     */
    private String createName;

    private Integer sourceType;

}

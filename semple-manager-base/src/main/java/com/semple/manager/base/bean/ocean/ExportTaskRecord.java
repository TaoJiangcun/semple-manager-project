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
package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTaskStatusEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 导出任务记录实体类
 * @author zengzhewen
 * @since 2024-12-31
 */
@Data
@TableName("export_task_record")
public class ExportTaskRecord extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 导出类型 {@link ExportTypeEnum}
     */
    private Integer exportType;
    /**
     * 导出文件地址
     */
    private String fileUrl;
    /**
     * 导出状态 {@link ExportTaskStatusEnum}
     */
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
     * 来源类型 {@link ExportSourceTypeEnum#getType()}
     */
    private Integer sourceType;
}

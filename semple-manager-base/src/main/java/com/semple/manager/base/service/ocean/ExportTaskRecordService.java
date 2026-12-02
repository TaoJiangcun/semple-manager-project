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
package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.ExportTaskRecord;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.vo.resp.ExportTaskRecordVO;

/**
 * 导出任务记录 服务类
 *
 * @author zengzhewen
 * @since 2024-12-31
 */
public interface ExportTaskRecordService extends IService<ExportTaskRecord> {

    /**
     * 分页
     * @param pageIndex
     * @param pageSize
     * @param sourceType 来源类型 {@link ExportSourceTypeEnum#getType()}
     * @return
     */
    Page<ExportTaskRecordVO> findPage(Integer pageIndex, Integer pageSize, String corporateId, Integer sourceType);

}

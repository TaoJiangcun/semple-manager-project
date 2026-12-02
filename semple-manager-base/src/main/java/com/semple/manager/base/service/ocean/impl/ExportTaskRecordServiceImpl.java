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
package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.ExportTaskRecord;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTaskStatusEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.mapper.ocean.ExportTaskRecordMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.ExportTaskRecordService;
import com.semple.manager.base.vo.resp.ExportTaskRecordVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 导出任务记录 服务实现类
 *
 * @author zengzhewen
 * @since 2024-12-31
 */
@Service
public class ExportTaskRecordServiceImpl extends ServiceImpl<ExportTaskRecordMapper, ExportTaskRecord> implements ExportTaskRecordService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public Page<ExportTaskRecordVO> findPage(Integer pageIndex, Integer pageSize, String corporateId, Integer sourceType) {
        Page<ExportTaskRecordVO> pageVO = new Page<>(pageIndex, pageSize);

        Page<ExportTaskRecord> exportTaskRecordPage = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, sourceType);
        if (CollectionUtil.isEmpty(exportTaskRecordPage.getRecords())) {
            return pageVO;
        }
        pageVO.setRecords(BeanUtil.copyToList(exportTaskRecordPage.getRecords(), ExportTaskRecordVO.class));
        pageVO.setTotal(exportTaskRecordPage.getTotal());

        List<String> userIds = pageVO.getRecords().stream().map(ExportTaskRecordVO::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userNameMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        pageVO.getRecords().forEach(x -> {
            if (StringUtils.isNotBlank(x.getFileUrl())) {
                x.setFileName(x.getFileUrl().substring(x.getFileUrl().lastIndexOf('/') + 1));
            }
            x.setExportStatusStr(ExportTaskStatusEnum.getByStatus(x.getExportStatus()).getMsg());
            x.setExportDescription(ExportTypeEnum.getByType(x.getExportType()) != null ? ExportTypeEnum.getByType(x.getExportType()).getMsg() + "_" + ExportSourceTypeEnum.getByType(x.getSourceType()).getMsg() : null);
            x.setCreateName(userNameMap.get(x.getCreateBy()));
            x.setFileUrl(null);
        });

        return pageVO;
    }


}

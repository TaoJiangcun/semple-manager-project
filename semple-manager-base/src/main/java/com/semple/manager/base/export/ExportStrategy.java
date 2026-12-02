package com.semple.manager.base.export;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.ExportReqVO;

/**
 * @author zengzhewen
 * @date 2025/1/1 15:12
 * @description: 策略类
 */
public interface ExportStrategy {

    /**
     * 获取导出数据列表
     * @param reqVO 分页入参
     * @return
     */
    <T> Page<T> getExportData(ExportReqVO reqVO);
}

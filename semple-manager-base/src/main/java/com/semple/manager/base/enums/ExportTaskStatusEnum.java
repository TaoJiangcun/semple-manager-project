package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2024/12/31 17:27
 * @description: 导出状态
 */
@Getter
@AllArgsConstructor
public enum ExportTaskStatusEnum {
    EXPORTING_IN_PROGRESS(1, "导出中"),
    EXPORTING_SUCCESS(2, "导出成功"),
    EXPORTING_FAIL(3, "导出失败");

    private final Integer status;
    private final String msg;

    public static ExportTaskStatusEnum getByStatus(Integer status) {
        for (ExportTaskStatusEnum value : ExportTaskStatusEnum.values()) {
            if (ObjectUtil.equal(value.status, status)) {
                return value;
            }
        }
        return null;
    }
}

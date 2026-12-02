package com.semple.manager.constants;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2026/4/30 15:12
 * @description: 公共敞亮
 */
public class CommonConstants {

    /**
     * 返点类型
     */
    public static final Map<Long, String> REBATE_TYPE_MAP = new HashMap<Long, String>() {{
        put(1L, "返点-现金点");
        put(2L, "返点-货点");
        put(3L, "服务费-总金额");
        put(4L, "服务费-充值金额");
    }};
}

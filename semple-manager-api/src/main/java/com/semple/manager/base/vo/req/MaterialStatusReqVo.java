package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author feilong
 * @date 2025年06月17日 16:06
 * @description
 */
@Data
public class MaterialStatusReqVo {
    Long advertiserId;
    Long promotionId;
    Long materialId;
}

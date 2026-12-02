package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.vo.resp.QueryRebateTypeRespVo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateTypeService
 * @date 2024/8/16
 * @description 返点类型
 */
public interface RebateTypeService extends IService<RebateType> {

    /***
     * @author feilong
     * @description //获取返点类型列表
     * @date  2024/8/16 上午11:41
     * @param rebateTypeName 返点类型名称
     * @param id  记录id
     * @return * @return {@link List<QueryRebateTypeRespVo> }
     **/
    List<QueryRebateTypeRespVo> findAll(String rebateTypeName,Long id);
}

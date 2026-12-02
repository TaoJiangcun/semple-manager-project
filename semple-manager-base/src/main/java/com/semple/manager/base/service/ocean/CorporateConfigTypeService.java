package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CorporateConfigType;
import com.semple.manager.base.vo.resp.CorporateConfigTypeRespVo;
import com.semple.manager.utils.util.Result;

import java.util.List;

public interface CorporateConfigTypeService extends IService<CorporateConfigType> {
    /**
     * @author feilong
     * @description 新增公司配置类型
     * @date  2024/6/27 下午2:11
     * @param corporateConfigType
     * @return * @return {@link Result< String> }
     **/
    Result<CorporateConfigTypeRespVo> insertCorporateConfigType(CorporateConfigType corporateConfigType);

    /**
     * @author feilong
     * @description 删除公司配置类型
     * @date  2024/6/27 下午2:12
     * @param id  记录id
     * @return * @return {@link Result< String> }
     **/
    Result<String> deleteCorporateConfigType(Long id);

    /***
     * @author feilong
     * @description 更新公司配置名称
     * @date  2024/6/27 下午2:13
     * @param id  记录id
     * @param corporateConfigType 更新的对象
     * @return * @return {@link Result< String> }
     **/
    Result<String> updateCorporateConfigType(Long id, CorporateConfigType corporateConfigType);

    /***
     * @author feilong
     * @description 分页获取公司配置类型
     * @date  2024/6/27 下午2:15
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result< List< CorporateConfigType>> }
     **/
    Result<List<CorporateConfigTypeRespVo>> selectCorporateConfigTypeList(Integer pageIndex, Integer pageSize);
}

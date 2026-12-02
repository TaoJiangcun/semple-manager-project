package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.Corporate;
import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.utils.util.Result;

import java.util.List;

public interface CorporateService extends IService<Corporate> {

    /**
     * @Author feilong
     * @Description 添加公司
     * @Date  2024/6/27 上午11:57
     * @Param * @param corporate
     * @return * @return {@link Result< Corporate> }
     **/
    boolean addOrUpdate(Corporate corporate);

    /**
     * @Author feilong
     * @Description 根据主键id删除
     * @Date  2024/6/27 上午11:57
     * @Param * @param id
     * @return * @return {@link Result< String> }
     **/
    Result<String> deleteByPrimaryKey(Long id);

    /**
     * @Author feilong
     * @Description 根据主键跟新公司信息
     * @Date  2024/6/27 上午11:58
     * @param id
     * @param record
     * @return * @return {@link Result< String> }
     **/
    Result<String> updateByPrimaryKeySelective(Long id, Corporate record);

    /**
     * @Author feilong
     * @Description 分页获取全部数据
     * @Date  2024/6/27 上午11:58
     * @param pageIndex  分页数据0开始
     * @param pageSize   分页大小
     * @return * @return {@link List< Corporate> }
     **/
    Page<CorporateRespVo> selectAll(Integer pageIndex, Integer pageSize);

    List<CorporateRespVo> findList();

    CorporateRespVo findOne(Long corporateId);

}

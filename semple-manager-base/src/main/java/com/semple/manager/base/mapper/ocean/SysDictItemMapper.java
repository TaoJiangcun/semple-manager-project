package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.vo.req.SysDictItemListReqVo;
import com.semple.manager.base.vo.resp.SysDictItemRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SysDictItemMapper
 * @Description 系统字典数据表Mapper
 * @Author aofaming
 * @Date 2024/7/2 18:08
 * @Version 1.0
 */
@Repository
public interface SysDictItemMapper extends BaseMapper<SysDictItem> {


    /**
     * 查询字典数据表
     *
     * @param SysDictItem 请求参数
     * @return SysDictItem
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    List<SysDictItemRespVo> querySysDictItem(SysDictItem SysDictItem);

    /**
     * 查询字典数据表列表
     *
     * @param SysDictItem 请求参数
     * @return List<SysDictItem>
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    Page<SysDictItemRespVo> querySysDictItemList(Page<SysDictItemListReqVo> page,@Param("sysDictItem") SysDictItem sysDictItem);

    /**
     * 添加字典数据表
     *
     * @param SysDictItem 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    int saveSysDictItem(SysDictItem SysDictItem);

    /**
     * 删除字典数据表
     *
     * @param ids 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    int deleteSysDictItem(List<Integer> ids);

    /**
     * 更新字典数据表
     *
     * @param SysDictItem 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    int updateSysDictItem(SysDictItem SysDictItem);
}

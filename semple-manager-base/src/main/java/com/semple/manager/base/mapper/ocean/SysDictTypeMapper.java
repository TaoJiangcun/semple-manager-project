package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.SysDictType;
import com.semple.manager.base.vo.req.SysDictTypeListReqVo;
import com.semple.manager.base.vo.resp.SysDictTypeRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SysDictTypeMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/2 18:09
 * @Version 1.0
 */
@Repository
public interface SysDictTypeMapper extends BaseMapper<SysDictType> {

    /**
     * 查询字典类型表
     *
     * @param SysDictType 请求参数
     * @return SysDictType
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    SysDictTypeRespVo querySysDictType(SysDictType SysDictType);

    /**
     * 查询字典类型表列表
     *
     * @param SysDictType 请求参数
     * @return List<SysDictType>
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    Page<SysDictTypeRespVo> querySysDictTypeList(Page<SysDictTypeListReqVo> page,@Param("sysDictType") SysDictType sysDictType);

    /**
     * 添加字典类型表
     *
     * @param SysDictType 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    int saveSysDictType(SysDictType SysDictType);

    /**
     * 删除字典类型表
     *
     * @param ids 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    int deleteSysDictType(List<Integer> ids);

    /**
     * 更新字典类型表
     *
     * @param SysDictType 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    int updateSysDictType(SysDictType SysDictType);
}

package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.SysDictType;
import com.semple.manager.base.mapper.ocean.SysDictTypeMapper;
import com.semple.manager.base.service.ocean.SysDictTypeService;
import com.semple.manager.base.vo.req.SysDictTypeAddReqVo;
import com.semple.manager.base.vo.req.SysDictTypeListReqVo;
import com.semple.manager.base.vo.req.SysDictTypeReqVo;
import com.semple.manager.base.vo.req.SysDictTypeUpdateReqVo;
import com.semple.manager.base.vo.resp.SysDictTypeRespVo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 描述：字典类型表
 * 作者：aofaming
 * 日期：2024/07/02 17:07:14
 */
@Slf4j
@Service
public class SysDictTypeServiceImpl extends ServiceImpl<SysDictTypeMapper,SysDictType> implements SysDictTypeService {

    @Autowired
    private SysDictTypeMapper sysDictTypeMapper;

    /**
     * 查询字典类型表
     *
     * @param sysDictType 请求参数
     * @return SysDictTypeResp
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    @Override
    public SysDictTypeRespVo querySysDictType(SysDictTypeReqVo reqVo) {
        SysDictType sysDictType = new SysDictType();
        BeanUtils.copyProperties(reqVo, sysDictType);
        return sysDictTypeMapper.querySysDictType(sysDictType);
    }

    /**
     * 查询字典类型表列表
     *
     * @param sysDictType 请求参数
     * @return SysDictTypeResp
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    @Override
    public Page<SysDictTypeRespVo> querySysDictTypeList(SysDictTypeListReqVo reqVo) {
        Page<SysDictTypeListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        SysDictType sysDictType = new SysDictType();
        sysDictType.setDictTypeCode(reqVo.getDictTypeCode());
        sysDictType.setDictTypeName(reqVo.getDictTypeName());
        return sysDictTypeMapper.querySysDictTypeList(page, sysDictType);

    }

    /**
     * 添加字典类型表
     *
     * @param addReq 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    @Override
    public int saveSysDictType(SysDictTypeAddReqVo addReq) {
        SysDictType dictType = new SysDictType();
        dictType.setDictTypeCode(addReq.getDictTypeCode());
        dictType.setDictTypeName(addReq.getDictTypeName());
		SysDictTypeRespVo sysDictTypeRespVo = sysDictTypeMapper.querySysDictType(dictType);
        if (sysDictTypeRespVo != null) {
            log.error("字典类型:{}已存在", addReq);
        }
        BeanUtils.copyProperties(addReq, dictType);
        return sysDictTypeMapper.saveSysDictType(dictType);
    }

    /**
     * 删除字典类型表
     *
     * @param ids 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    @Override
    public int deleteSysDictType(String ids) {
        return sysDictTypeMapper.deleteSysDictType(Arrays.stream(ids.split(",")).map(Integer::parseInt).collect(Collectors.toList()));
    }

    /**
     * 更新字典类型表
     *
     * @param updateReq 请求参数
     * @return int
     * @author aofaming
     * @date: 2024/07/02 17:07:14
     */
    @Override
    public int updateSysDictType(SysDictTypeUpdateReqVo updateReq) {
        SysDictType dictType = new SysDictType();
        dictType.setDictTypeId(updateReq.getDictTypeId());
		SysDictTypeRespVo sysDictTypeRespVo = sysDictTypeMapper.querySysDictType(dictType);
        if (sysDictTypeRespVo == null) {
            log.error("字典类型:{}不存在", updateReq);
        }
        BeanUtils.copyProperties(updateReq, dictType);
        return sysDictTypeMapper.updateSysDictType(dictType);
    }

}
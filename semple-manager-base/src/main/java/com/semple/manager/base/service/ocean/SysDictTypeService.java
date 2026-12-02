package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.SysDictTypeAddReqVo;
import com.semple.manager.base.vo.req.SysDictTypeListReqVo;
import com.semple.manager.base.vo.req.SysDictTypeReqVo;
import com.semple.manager.base.vo.req.SysDictTypeUpdateReqVo;
import com.semple.manager.base.vo.resp.SysDictTypeRespVo;

/**
 * @ClassName SysDictTypeService
 * @Description 字典类型表
 * @Author aofaming
 * @Date 2024/5/11 15:30
 * @Version 1.0
 */
public interface SysDictTypeService {

	/**
	 * 查询字典类型表
	 *
	 * @param sysDictType 请求参数
	 * @return SysDictTypeResp
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	SysDictTypeRespVo querySysDictType(SysDictTypeReqVo sysDictType);

	/**
	 * 查询字典类型表列表
	 *
	 * @param sysDictType 请求参数
	 * @return ResultPage<SysDictTypeResp>
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	Page<SysDictTypeRespVo> querySysDictTypeList(SysDictTypeListReqVo sysDictType);

	/**
	 * 添加字典类型表
	 *
	 * @param sysDictType 请求参数
	 * @return int
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	int saveSysDictType(SysDictTypeAddReqVo sysDictType);

	/**
	 * 删除字典类型表
	 *
	 * @param ids 请求参数
	 * @return int
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	int deleteSysDictType(String ids);

	/**
	 * 更新字典类型表
	 *
	 * @param sysDictType 请求参数
	 * @return int
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	int updateSysDictType(SysDictTypeUpdateReqVo sysDictType);

}
package com.semple.manager.base.service.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.vo.req.SysDictItemAddReqVo;
import com.semple.manager.base.vo.req.SysDictItemListReqVo;
import com.semple.manager.base.vo.req.SysDictItemReqVo;
import com.semple.manager.base.vo.req.SysDictItemUpdateReqVo;
import com.semple.manager.base.vo.resp.SysDictItemRespVo;

import java.util.List;

/**
 * 描述：字典数据表
 * 作者：刘飞华
 * 日期：2023/03/28 17:07:14
 */
public interface SysDictItemService extends IService<SysDictItem> {

	/**
	 * 查询字典数据表
	 *
	 * @param sysDictItem 请求参数
	 * @return SysDictItemResp
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	List<SysDictItemRespVo> querySysDictItem(SysDictItemReqVo sysDictItem);

	/**
	 * 查询字典数据表列表
	 *
	 * @param sysDictItem 请求参数
	 * @return ResultPage<SysDictItemResp>
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	Page<SysDictItemRespVo> querySysDictItemList(SysDictItemListReqVo sysDictItem);

	/**
	 * 添加字典数据表
	 *
	 * @param sysDictItem 请求参数
	 * @return int
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	int saveSysDictItem(SysDictItemAddReqVo sysDictItem);

	/**
	 * 删除字典数据表
	 *
	 * @param ids 请求参数
	 * @return int
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	int deleteSysDictItem(String ids);

	/**
	 * 更新字典数据表
	 *
	 * @param sysDictItem 请求参数
	 * @return int
	 * @author 刘飞华
	 * @date: 2023/03/28 17:07:14
	 */
	int updateSysDictItem(SysDictItemUpdateReqVo sysDictItem);

}
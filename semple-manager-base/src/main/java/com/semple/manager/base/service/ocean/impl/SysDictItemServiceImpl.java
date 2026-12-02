package com.semple.manager.base.service.ocean.impl;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.mapper.ocean.SysDictItemMapper;
import com.semple.manager.base.service.ocean.SysDictItemService;
import com.semple.manager.base.vo.req.SysDictItemAddReqVo;
import com.semple.manager.base.vo.req.SysDictItemListReqVo;
import com.semple.manager.base.vo.req.SysDictItemReqVo;
import com.semple.manager.base.vo.req.SysDictItemUpdateReqVo;
import com.semple.manager.base.vo.resp.SysDictItemRespVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 描述：字典数据表
 * 作者：aofaming
 * 日期：2024/07/02 17:07:14
 */
@Slf4j
@Service
public class SysDictItemServiceImpl extends ServiceImpl<SysDictItemMapper, SysDictItem> implements SysDictItemService {

	@Autowired
	private SysDictItemMapper sysDictItemMapper;

	/**
	 * 查询字典数据表
	 *
	 * @param sysDictItem 请求参数
	 * @return SysDictItemResp
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@Override
	public List<SysDictItemRespVo> querySysDictItem(SysDictItemReqVo reqVo) {
		SysDictItem sysDictItem = new SysDictItem();
		BeanUtils.copyProperties(reqVo,sysDictItem);
		return sysDictItemMapper.querySysDictItem(sysDictItem);
	}

	/**
	 * 查询字典数据表列表
	 *
	 * @param sysDictItem 请求参数
	 * @return SysDictItemResp
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@Override
	public Page<SysDictItemRespVo> querySysDictItemList(SysDictItemListReqVo reqVo) {
		Page<SysDictItemListReqVo> page = new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
		SysDictItem sysDictItem = new SysDictItem();
		sysDictItem.setDictTypeCode(reqVo.getDictTypeCode());
		sysDictItem.setDictItemName(reqVo.getDictItemName());
		return sysDictItemMapper.querySysDictItemList(page,sysDictItem);

	}

	/**
	 * 添加字典数据表
	 *
	 * @param addReq 请求参数
	 * @return int
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@Override
	public int saveSysDictItem(SysDictItemAddReqVo addReq) {
		SysDictItem sysDictItem = new SysDictItem();
		BeanUtils.copyProperties(addReq,sysDictItem);
		return sysDictItemMapper.saveSysDictItem(sysDictItem);
	}

	/**
	 * 删除字典数据表
	 *
	 * @param ids 请求参数
	 * @return int
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@Override
	public int deleteSysDictItem(String ids) {
		return sysDictItemMapper.deleteSysDictItem(Arrays.stream(ids.split(",")).map(Integer::parseInt).collect(Collectors.toList()));
	}

	/**
	 * 更新字典数据表
	 *
	 * @param updateReq 请求参数
	 * @return int
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@Override
	public int updateSysDictItem(SysDictItemUpdateReqVo updateReq) {
		SysDictItem dictItem = new SysDictItem();
		dictItem.setDictTypeCode(updateReq.getDictTypeCode());
		BeanUtils.copyProperties(updateReq,dictItem);
		return sysDictItemMapper.updateSysDictItem(dictItem);
	}

}
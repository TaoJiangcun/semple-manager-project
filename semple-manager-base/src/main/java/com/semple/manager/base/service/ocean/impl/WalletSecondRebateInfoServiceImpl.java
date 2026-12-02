/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.WalletSecondAcctTypeRelation;
import com.semple.manager.base.bean.ocean.WalletSecondRebateInfo;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.WalletSecondAcctTypeRelationMapper;
import com.semple.manager.base.mapper.ocean.WalletSecondRebateInfoMapper;
import com.semple.manager.base.service.ocean.WalletSecondRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.ocean.WalletRebateInfoPageReqVo;
import com.semple.manager.base.vo.req.ocean.WalletUpdateRebateReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 巨量二代钱包返点信息表 服务实现类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Service
@RequiredArgsConstructor
public class WalletSecondRebateInfoServiceImpl extends ServiceImpl<WalletSecondRebateInfoMapper, WalletSecondRebateInfo> implements WalletSecondRebateInfoService {

    private final WalletSecondAcctTypeRelationMapper walletSecondAcctTypeRelationMapper;

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        WalletSecondRebateInfo walletSecondRebateInfo = this.getById(id);
        if (walletSecondRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }

        // 修改当前生效的返点为失效
        LambdaUpdateWrapper<WalletSecondRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        walletRebateInfoLambdaUpdateWrapper.eq(WalletSecondRebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.IN_EFFECTIVE.getCode())
                .eq(WalletSecondRebateInfo::getWalletId, walletSecondRebateInfo.getWalletId())
                .set(WalletSecondRebateInfo::getEffectiveStatusCode, EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
        this.update(null, walletRebateInfoLambdaUpdateWrapper);

        //编辑返点为生效中
        walletSecondRebateInfo.setEffectiveTime(new Date());
        walletSecondRebateInfo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
        return this.updateById(walletSecondRebateInfo);
    }



    @Override
    public Page<TxWalletRebateInfoRespVo> findPage(WalletRebateInfoPageReqVo param) {
        Page<TxWalletRebateInfoRespVo> page = baseMapper.findPage(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        fillInfo(page.getRecords());
        return page;
    }


    @Override
    public WalletSecondRebateInfo insert(AddWalletRebateInfoReqVo addWalletRebateInfoReqVo) {
        WalletSecondRebateInfo walletRebateInfo = new WalletSecondRebateInfo();
        BeanUtils.copyProperties(addWalletRebateInfoReqVo, walletRebateInfo);
        walletRebateInfo.setCreateBy(addWalletRebateInfoReqVo.getCreatedBy());
        walletRebateInfo.setUpdateBy(addWalletRebateInfoReqVo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<WalletSecondRebateInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(WalletSecondRebateInfo::getWalletId, addWalletRebateInfoReqVo.getWalletId())
                .in(WalletSecondRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前钱包已存在返点信息，请更新！");
        }
        walletRebateInfo.setEffectiveStatusCode(addWalletRebateInfoReqVo.getEffectiveStatusCode());
        if (!this.save(walletRebateInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return this.getById(walletRebateInfo.getId());
    }


    @Override
    public Long update(UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo) {
        if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            LambdaUpdateWrapper<WalletSecondRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            walletRebateInfoLambdaUpdateWrapper.eq(WalletSecondRebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(WalletSecondRebateInfo::getWalletId, updateWalletRebateInfoReqVo.getWalletId())
                    .set(WalletSecondRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(WalletSecondRebateInfo::getUpdateBy, updateWalletRebateInfoReqVo.getUpdateBy())
                    .set(WalletSecondRebateInfo::getEndTime, new Date());
            this.update(walletRebateInfoLambdaUpdateWrapper);
        } else if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<WalletSecondRebateInfo> walletRebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            walletRebateInfoLambdaUpdateWrapper.eq(WalletSecondRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(WalletSecondRebateInfo::getWalletId, updateWalletRebateInfoReqVo.getWalletId())
                    .set(WalletSecondRebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(WalletSecondRebateInfo::getUpdateBy, updateWalletRebateInfoReqVo.getUpdateBy())
                    .set(WalletSecondRebateInfo::getEndTime, new Date());
            this.update(null, walletRebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        WalletSecondRebateInfo walletSecondRebateInfo = new WalletSecondRebateInfo();
        walletSecondRebateInfo.setAgentId(updateWalletRebateInfoReqVo.getAgentId());
        walletSecondRebateInfo.setCustId(updateWalletRebateInfoReqVo.getCustId());
        walletSecondRebateInfo.setWalletId(updateWalletRebateInfoReqVo.getWalletId());
        walletSecondRebateInfo.setRebateTypeId(updateWalletRebateInfoReqVo.getRebateTypeId());
        walletSecondRebateInfo.setPrivatePolicy(updateWalletRebateInfoReqVo.getPrivatePolicy());
        walletSecondRebateInfo.setPublicPolicy(updateWalletRebateInfoReqVo.getPublicPolicy());
        walletSecondRebateInfo.setPrivateAfter(updateWalletRebateInfoReqVo.getPrivateAfter());
        walletSecondRebateInfo.setPublicAfter(updateWalletRebateInfoReqVo.getPublicAfter());
        walletSecondRebateInfo.setEffectiveTime(updateWalletRebateInfoReqVo.getEffectiveTime());
        walletSecondRebateInfo.setEffectiveStatusCode(updateWalletRebateInfoReqVo.getEffectiveStatusCode());
        walletSecondRebateInfo.setCreateBy(updateWalletRebateInfoReqVo.getUpdateBy());
        walletSecondRebateInfo.setUpdateBy(updateWalletRebateInfoReqVo.getUpdateBy());
        this.save(walletSecondRebateInfo);
        return walletSecondRebateInfo.getId();
    }


    @Override
    public Boolean delete(Long id, String userId) {
        WalletSecondRebateInfo walletSecondRebateInfo = this.getById(id);
        if (walletSecondRebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到钱包返点信息");
        }
        // 已失效的返点不可删除
        if (walletSecondRebateInfo.getEffectiveStatusCode().equals(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode())) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }

        return this.removeById(id);
    }


    @Override
    public List<TxWalletRebateInfoRespVo> findUpdateRebate(WalletUpdateRebateReqVo param) {
        List<TxWalletRebateInfoRespVo> list = baseMapper.findUpdateRebate(param);
        fillInfo(list);
        return list;
    }

    /**
     * 填充信息
     * @param list
     */
    private void fillInfo(List<TxWalletRebateInfoRespVo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }

        List<Long> walletIdList = list.stream().map(TxWalletRebateInfoRespVo::getWalletId).distinct().collect(Collectors.toList());
        Map<Long, List<Integer>> walletAcctMap = walletSecondAcctTypeRelationMapper.selectList(new LambdaQueryWrapper<WalletSecondAcctTypeRelation>().in(WalletSecondAcctTypeRelation::getWalletId, walletIdList)).stream().collect(Collectors.groupingBy(WalletSecondAcctTypeRelation::getWalletId, Collectors.mapping(WalletSecondAcctTypeRelation::getAcctTypeId, Collectors.toList())));

        list.forEach(x -> {
            x.setTag(WalletSecondAcctInfoServiceImpl.TAG_MAP.get(Integer.valueOf(x.getTag())));
            x.setAcctTypeName(walletAcctMap.get(x.getWalletId()).stream().map(w -> WalletSecondAcctInfoServiceImpl.ACCT_TYPE_MAP.get(w)).collect(Collectors.joining(",")));
        });
    }


    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, String custId, Long id) {
        WalletUpdateRebateReqVo param = new WalletUpdateRebateReqVo();
        param.setCorporateId(corporateId);
        param.setId(id);
        param.setCustId(custId);

        return baseMapper.findGroupByEffectiveStatusCount(param);
    }
}

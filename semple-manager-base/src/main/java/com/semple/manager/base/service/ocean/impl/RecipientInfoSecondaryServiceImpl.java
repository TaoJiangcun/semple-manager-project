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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.RecipientInfoSecondary;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.RecipientInfoSecondaryMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.RecipientInfoSecondaryService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.RecipientInfoSecondaryRespVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 二代_收款账户 服务实现类
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@Service
@RequiredArgsConstructor
public class RecipientInfoSecondaryServiceImpl extends ServiceImpl<RecipientInfoSecondaryMapper, RecipientInfoSecondary> implements RecipientInfoSecondaryService {

    private final AgentInfoMapper agentInfoMapper;

    private final SysUserMapper sysUserMapper;

    /**
     * 校验并保存二代收款账户。
     *
     * @param param 收款账户信息
     * @return 是否保存成功
     */
    @Override
    public boolean saveRecipient(RecipientInfoSecondary param) {
        if (StringUtils.isAnyBlank(param.getBusinessType(), param.getReceiptName()) || param.getAgentId() == null ||
                (ObjectUtil.equal(param.getBusinessType(), BaseConstant.BUSINESS_TYPE_BUSINESS) && StringUtils.isBlank(param.getBankNo()))) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "参数存在为空");
        }

        AgentInfo agentInfo = agentInfoMapper.selectById(param.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商不存在");
        }

        if (StringUtils.isNotBlank(param.getBankNo())) {
            Long count = baseMapper.selectCount(new LambdaQueryWrapper<RecipientInfoSecondary>()
                    .eq(RecipientInfoSecondary::getBankNo, param.getBankNo())
                    .eq(RecipientInfoSecondary::getCorporateId, param.getCorporateId())
            );
            if (count > 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "银行卡号已被录入");
            }
        }

        return baseMapper.insert(param) > 0;
    }

    /**
     * 分页查询二代收款账户，并补充代理商和创建人名称。
     *
     * @param pageIndex   页码
     * @param pageSize    每页记录数
     * @param corporateId 企业ID
     * @return 收款账户分页结果
     */
    @Override
    public Page<RecipientInfoSecondaryRespVo> pageList(Integer pageIndex, Integer pageSize, Long corporateId) {
        Page<RecipientInfoSecondaryRespVo> respVoPage = baseMapper.pageList(new Page<>(pageIndex, pageSize), corporateId);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }
        List<Long> agentIds = respVoPage.getRecords().stream().map(RecipientInfoSecondaryRespVo::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, String> agentMap = agentInfoMapper.selectBatchIds(agentIds).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName));

        List<String> userIds = respVoPage.getRecords().stream().map(RecipientInfoSecondaryRespVo::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userMap = CollectionUtil.isNotEmpty(userIds) ? sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName)) : Collections.EMPTY_MAP;

        respVoPage.getRecords().forEach(x -> {
            x.setCreateName(userMap.get(x.getCreateBy()));
            x.setAgentName(agentMap.get(x.getAgentId()));
        });
        return respVoPage;
    }

    /**
     * 查询企业下的二代收款账户选项，并批量补充代理商和创建人名称。
     *
     * @param businessType 账户类型，为空时查询全部类型
     * @param corporateId  企业ID
     * @return 收款账户选项，无匹配账户时返回空列表
     */
    @Override
    public List<RecipientInfoSecondaryRespVo> selectList(String businessType, Long corporateId) {
        List<RecipientInfoSecondary> secondaryList = baseMapper.selectList(new LambdaQueryWrapper<RecipientInfoSecondary>()
                .eq(StringUtils.isNotBlank(businessType), RecipientInfoSecondary::getBusinessType, businessType)
                .eq(RecipientInfoSecondary::getCorporateId, corporateId));
        if (CollectionUtil.isEmpty(secondaryList)) {
            return Collections.EMPTY_LIST;
        }

        List<RecipientInfoSecondaryRespVo> respVoList = BeanUtil.copyToList(secondaryList, RecipientInfoSecondaryRespVo.class);
        List<Long> agentIds = respVoList.stream().map(RecipientInfoSecondaryRespVo::getAgentId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> agentMap = CollectionUtil.isNotEmpty(agentIds)
                ? agentInfoMapper.selectBatchIds(agentIds).stream()
                .filter(x -> x.getAgentName() != null)
                .collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName))
                : Collections.emptyMap();

        List<String> userIds = respVoList.stream().map(RecipientInfoSecondaryRespVo::getCreateBy)
                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, String> userMap = CollectionUtil.isNotEmpty(userIds)
                ? sysUserMapper.selectBatchIds(userIds).stream()
                .filter(x -> x.getUserName() != null)
                .collect(Collectors.toMap(SysUser::getId, SysUser::getUserName))
                : Collections.emptyMap();

        respVoList.forEach(x -> {
            x.setAgentName(agentMap.get(x.getAgentId()));
            x.setCreateName(userMap.get(x.getCreateBy()));
        });
        return respVoList;
    }
}

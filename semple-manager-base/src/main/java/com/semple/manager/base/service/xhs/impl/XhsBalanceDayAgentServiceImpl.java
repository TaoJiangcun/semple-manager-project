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
package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.xhs.XhsAcctTypeInfo;
import com.semple.manager.base.bean.xhs.XhsBalanceDayAgent;
import com.semple.manager.base.mapper.xhs.XhsAcctTypeInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsBalanceDayAgentMapper;
import com.semple.manager.base.service.xhs.XhsBalanceDayAgentService;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAgentReqVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 小红书代理商日结余 服务实现类
 *
 * @author zengzhewen
 * @since 2026-01-04
 */
@Service
@RequiredArgsConstructor
public class XhsBalanceDayAgentServiceImpl extends ServiceImpl<XhsBalanceDayAgentMapper, XhsBalanceDayAgent> implements XhsBalanceDayAgentService {

    private final XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

    @Override
    public Page<XhsBalanceDayAgent> pageList(XhsBalanceDayAgentReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() : null);

        Page<XhsBalanceDayAgent> page = baseMapper.pageList(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        List<Long> agentIds = page.getRecords().stream().map(XhsBalanceDayAgent::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, String> acctIdMap = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>().in(XhsAcctTypeInfo::getAgentId, agentIds)).stream().collect(Collectors.toMap(XhsAcctTypeInfo::getAgentId, XhsAcctTypeInfo::getAcctId));

        page.getRecords().forEach(x -> x.setAcctId(acctIdMap.get(x.getAgentId())));

        return page;
    }
}

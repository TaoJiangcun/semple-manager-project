package com.semple.manager.payrecord.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.payrecord.bean.AgentConfigInfo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface AgentConfigInfoService
 * @date 2024/7/29
 * @description 代理商配置信息service
 */
public interface AgentConfigInfoService extends IService<AgentConfigInfo> {


    List<AgentConfigInfoRespVo> findList(Long agentId, String configTypeCode);
}

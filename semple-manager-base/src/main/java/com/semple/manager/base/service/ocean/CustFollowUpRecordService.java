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
package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustFollowUpRecord;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.enums.CustFollowUpOperationTypeEnum;
import com.semple.manager.base.vo.req.CustFollowUpRecordPageReqVo;
import com.semple.manager.base.vo.req.ocean.CustFollowUpClaimReqVo;
import com.semple.manager.base.vo.resp.CustFollowUpRecordRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpRecordCirculationRespVo;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 客户跟进记录 服务类
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
public interface CustFollowUpRecordService extends IService<CustFollowUpRecord> {

    /**
     * 新增/修改
     * @param param
     * @return
     */
    Boolean submit(CustFollowUpRecord param);

    /**
     * 分页
     * @param param
     * @return
     */
    Page<CustFollowUpRecordRespVo> pageList(CustFollowUpRecordPageReqVo param);

    /**
     * 删除
     * @param id
     * @return
     */
    Boolean remove(Long id);

    /**
     * 详情
     * @param id
     * @return
     */
    CustFollowUpRecordRespVo detail(Long id);

    /**
     * 字典列表
     * @return
     */
    Map<String, List<SysDictItem>> dictList();

    /**
     * 首次开户、充值、消耗后同步商机状态
     * @param custId 客户ID
     * @param operationType 操作类型 {@link CustFollowUpOperationTypeEnum#getType()}
     * @param date 操作时间
     */
    void syncFirstState(String custId, Integer operationType, Date date);

    /**
     * 客户绑定商机后，同步计算商机状态
     * @param custId 客户id
     * @param custId 商机id
     */
    void syncStateByBuildCust(String custId, Long id);

    /**
     * 流转记录
     * @param id
     * @return
     */
    List<CustFollowUpRecordCirculationRespVo> circulationList(Long id);

    /**
     * 刷新时间
     */
    void refreshTime();

    /**
     * 离职后检查状态，加入公海池
     * @return
     */
    void enterPublic();

    /**
     * 公海数据认领
     * @return
     */
    Boolean claimRecord(CustFollowUpClaimReqVo param);

	
}

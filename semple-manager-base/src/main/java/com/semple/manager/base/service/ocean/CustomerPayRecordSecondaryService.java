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
import com.semple.manager.base.bean.ocean.CustomerPayRecordSecondary;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryAmountRespVo;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryReqVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryRespVo;

/**
 * 二代_对公打款记录 服务类
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
public interface CustomerPayRecordSecondaryService extends IService<CustomerPayRecordSecondary> {

    /**
     * 认领打款
     * @param param
     * @return
     */
    Boolean saveRecord(CustomerPayRecordSecondaryReqVo param);

    /**
     * 二代对公打款分页
     * @param param
     * @return
     */
    Page<CustomerPayRecordSecondaryRespVo> pageList(CustomerPayRecordSecondaryPageReqVo param);

    /**
     * 金额统计
     * @param param
     * @return
     */
    CustomerPayRecordSecondaryAmountRespVo statisticalAmount(CustomerPayRecordSecondaryPageReqVo param);

    /**
     * 回调更新审批状态
     * @param approvalCode 审批编码
     * @param approvalStatus 审核状态 {@link ApprovalStatusEnum}
     * @return
     */
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);



}

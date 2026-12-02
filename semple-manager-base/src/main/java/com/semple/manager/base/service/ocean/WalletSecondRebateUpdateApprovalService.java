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
import com.semple.manager.base.bean.ocean.WalletSecondRebateUpdateApproval;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateUpdateApprovalRespVo;

/**
 * 巨量二代钱包返点更新申请 服务类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
public interface WalletSecondRebateUpdateApprovalService extends IService<WalletSecondRebateUpdateApproval> {

    /**
     * 飞书更新审批状态回调接口
     * @param approvalCode
     * @param approvalStatus
     * @return
     */
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

    /**
     * 更新返点审批
     * @param corporateId
     * @param updateWalletRebateApproval
     * @return
     */
    Boolean submit(Long corporateId, UpdateWalletRebateApprovalReqVo updateWalletRebateApproval);

    /**
     * 钱包返点分页查询
     * @param corporateId
     * @param pageIndex
     * @param pageSize
     * @param approvalStatusCode
     * @param applicantId
     * @return
     */
    Page<QueryTxWalletRebateUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId);

	
}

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
import com.semple.manager.base.bean.ocean.WalletSecondRebateInsertApproval;
import com.semple.manager.base.vo.req.tx.AddTxWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateInsertApprovalRespVo;

/**
 * 巨量二代钱包新增返点审批 服务类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
public interface WalletSecondRebateInsertApprovalService extends IService<WalletSecondRebateInsertApproval> {

    /**
     * 新增返点审批
     * @param corporateId
     * @param addTxWalletRebateApproval
     * @return
     */
    Boolean submit(Long corporateId, AddTxWalletRebateApprovalReqVo addTxWalletRebateApproval);

    /**
     * 钱包返点分页查询
     * @param corporateId
     * @param pageIndex
     * @param pageSize
     * @param approvalStatusCode
     * @param custId
     * @return
     */
    Page<QueryTxWalletRebateInsertApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String custId);

    /**
     * 飞书更新审批状态回调接口
     * @param approvalCode
     * @param approvalStatus
     * @return
     */
    Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus);

}

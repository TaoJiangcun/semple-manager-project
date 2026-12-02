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
import com.semple.manager.base.bean.ocean.WalletRebateUpdateApproval;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateWalletRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.ocean.UpdateWalletRebateDetailPageRespVo;

/**
 * 钱包返点更新申请 服务类
 *
 * @author ZZW
 * @since 2025-03-05
 */
public interface WalletRebateUpdateApprovalService extends IService<WalletRebateUpdateApproval> {
    Boolean updateUpdateRebateApproval(String approvalCode, String approvalStatus);

    Boolean updateRebateApproval(Long corporateId, UpdateWalletRebateApprovalReqVo updateWalletRebateApproval);

    Page<QueryUpdateWalletRebateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId);

    Page<UpdateWalletRebateDetailPageRespVo> findDetailPage(Long corporateId, Integer pageIndex, Integer pageSize, Long id);
}

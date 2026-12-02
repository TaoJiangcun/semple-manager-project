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
import com.semple.manager.base.bean.ocean.WalletRebateInsertApproval;
import com.semple.manager.base.vo.req.AddWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddWalletRebateApprovalRespVo;

/**
 * 钱包新增返点审批 服务类
 *
 * @author ZZW
 * @since 2025-03-05
 */
public interface WalletRebateInsertApprovalService extends IService<WalletRebateInsertApproval> {

    /**
     *
     * @param corporateId
     * @param addWalletRebateApproval
     * @return
     * @description 新增返点审批
     */
    Boolean addWalletRebateApproval(Long corporateId, AddWalletRebateApprovalReqVo addWalletRebateApproval);

     /**
       * @author feilong
       * @date 2025/3/5 14:51
      * @param corporateId
      * @param pageIndex
      * @param pageSize
      * @param approvalStatusCode
      * @param custId
      * @return Page<QueryAddWalletRebateApprovalRespVo>
       * @description 钱包返点分页查询
       */
    Page<QueryAddWalletRebateApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long custId);

     /**
       * @author feilong
       * @date 2025/3/5 14:52
      * @param approval_code
      * @param approval_status
      * @return Boolean
       * @description 飞书更新审批状态回调接口
       */
    Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus);
}

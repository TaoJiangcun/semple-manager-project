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
import com.semple.manager.base.bean.ocean.AfterPointApplication;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.vo.req.AfterPointApplicationPageReqVo;
import com.semple.manager.base.vo.req.AfterPointApplicationReqVo;
import com.semple.manager.base.vo.resp.AfterPointApplicationRespVo;
import com.semple.manager.base.vo.resp.AfterPointApplicationTitleSumRespVo;

/**
 * 后返申请 服务类
 *
 * @author zengzhewen
 * @since 2025-08-05
 */
public interface AfterPointApplicationService extends IService<AfterPointApplication> {

    /**
     * 保存数据
     * @param reqVo
     * @return
     */
    Boolean saveRecord(AfterPointApplicationReqVo reqVo);

    /**
     * 分页
     * @param reqVo
     * @return
     */
    Page<AfterPointApplicationRespVo> pageList(AfterPointApplicationPageReqVo reqVo);

     /**
       * @param reqVo
       * @return AfterPointApplicationTitleSumRespVo
       * @author feilong
       * @date 2026-03-26 17:31:15
       * @description 后返申请列表统计
       */
    AfterPointApplicationTitleSumRespVo queryPageTitleSum(AfterPointApplicationPageReqVo reqVo);

    /**
     * 详情
     * @param id
     * @return
     */
    AfterPointApplicationRespVo detail(Long id);

    /**
     * 回调更新审批状态
     * @param approvalCode 审批编码
     * @param approvalStatus 审核状态 {@link ApprovalStatusEnum}
     * @return
     */
    Boolean updateApprovalStatus(String approvalCode, String approvalStatus);

}

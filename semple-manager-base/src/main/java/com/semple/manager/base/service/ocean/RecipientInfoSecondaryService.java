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
import com.semple.manager.base.bean.ocean.RecipientInfoSecondary;
import com.semple.manager.base.vo.resp.RecipientInfoSecondaryRespVo;

import java.util.List;

/**
 * 二代_收款账户 服务类
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
public interface RecipientInfoSecondaryService extends IService<RecipientInfoSecondary> {

    /**
     * 新增二代收款账户
     * @param param
     * @return
     */
    boolean saveRecipient(RecipientInfoSecondary param);

    /**
     * 二代收款账户分页
     * @param pageIndex
     * @param pageSize
     * @param corporateId
     * @return
     */
    Page<RecipientInfoSecondaryRespVo> pageList(Integer pageIndex, Integer pageSize, Long corporateId);

    /**
     * 收款账户下拉列表
     * @param businessType
     * @param corporateId
     * @return
     */
    List<RecipientInfoSecondaryRespVo> selectList(String businessType, Long corporateId);

}

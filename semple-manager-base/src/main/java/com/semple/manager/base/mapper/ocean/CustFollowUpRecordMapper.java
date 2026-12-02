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
package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustFollowUpRecord;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.CustFollowUpRecordPageReqVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 客户跟进记录 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
@Mapper
public interface CustFollowUpRecordMapper extends BaseMapper<CustFollowUpRecord> {

    /**
     * 分页
     * @param page
     * @param param
     * @return
     */
    // 按负责人过滤；本人及下属范围由现有菜单数据权限配置决定。
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_HEAD, filter = "respon_id")
    Page<CustFollowUpRecord> pageList(@Param("page") Page<?> page, @Param("param") CustFollowUpRecordPageReqVo param);

    /**
     * 分页（线索池）
     * @param page
     * @param param
     * @return
     */
    @DataPermission
    Page<CustFollowUpRecord> pageByClaim(@Param("page") Page<?> page, @Param("param") CustFollowUpRecordPageReqVo param);

    /**
     * 离职后检查状态，加入公海池
     * @return
     */
    List<CustFollowUpRecord> enterPublicList();

}

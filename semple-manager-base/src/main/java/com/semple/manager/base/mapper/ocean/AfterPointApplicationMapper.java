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
import com.semple.manager.base.bean.ocean.AfterPointApplication;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.AfterPointApplicationPageReqVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 后返申请 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-08-05
 */
@Mapper
public interface AfterPointApplicationMapper extends BaseMapper<AfterPointApplication> {

    /**
     * 分页
     * @param page
     * @param reqVo
     * @return
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS,filter = "cust_ids")
    Page<AfterPointApplication> pageList(@Param("page") Page<AfterPointApplicationPageReqVo> page, @Param("param") AfterPointApplicationPageReqVo reqVo);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS,filter = "cust_ids")
    BigDecimal sumAmount(@Param("param") AfterPointApplicationPageReqVo reqVo);
	
}

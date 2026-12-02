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
import com.semple.manager.base.bean.ocean.CustomerPayRecordSecondary;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryAmountRespVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 二代_对公打款记录 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@Mapper
public interface CustomerPayRecordSecondaryMapper extends BaseMapper<CustomerPayRecordSecondary> {


    /**
     * 二代对公打款分页
     *
     * @param page  分页参数
     * @param param 查询条件
     * @return 当前权限范围内的打款记录
     */
    @DataPermission(alias = "cprs", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<CustomerPayRecordSecondaryRespVo> pageList(@Param("page") Page<CustomerPayRecordSecondaryPageReqVo> page, @Param("param") CustomerPayRecordSecondaryPageReqVo param);

    /**
     * 金额统计
     *
     * @param param 查询条件
     * @return 当前权限范围内的打款金额合计
     */
    @DataPermission(alias = "cprs", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    CustomerPayRecordSecondaryAmountRespVo statisticalAmount(@Param("param") CustomerPayRecordSecondaryPageReqVo param);

    /**
     * 锁定审批对应的有效记录，串行处理同一审批的回调。
     * 不在查询条件中限制审批状态，等待锁的请求需要读取前一次提交后的状态。
     *
     * @param approvalCode 飞书审批实例编号
     * @return 最新的打款记录，不存在时返回空
     */
    @Select("SELECT * FROM customer_pay_record_secondary WHERE approval_code = #{approvalCode} AND deleted = 1 FOR UPDATE")
    CustomerPayRecordSecondary selectByApprovalCodeForUpdate(@Param("approvalCode") String approvalCode);

}

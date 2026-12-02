package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.ApprovalType;
import com.semple.manager.base.vo.resp.QueryApprovalTypeRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface ApprovalTypeMapper.xml
 * @date 2024/8/5
 * @description 审批类型mapper
 */
public interface ApprovalTypeMapper extends BaseMapper<ApprovalType> {

    List<QueryApprovalTypeRespVo> findList(@Param("approvalTypeName")String approvalTypeName, @Param("platformId")String platformId);
}

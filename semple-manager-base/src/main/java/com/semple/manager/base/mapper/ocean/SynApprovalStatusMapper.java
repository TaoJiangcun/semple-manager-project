package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.vo.QueryPendingApprovalVo;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName FeishuApprovalMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 14:15
 * @Version 1.0
 */
@Repository
public interface SynApprovalStatusMapper extends BaseMapper {



    /***
     * 查询所有待审批的审批单
     * @author aofaming
     * @date 2024/11/29 14:45

       * @return List<QueryPendingApprovalVo>
     */
    List<QueryPendingApprovalVo> queryPendingApproval();
}

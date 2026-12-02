package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.QueryPayRecordApproveListReqVo;
import com.semple.manager.base.vo.resp.QueryApprovalFaillListRespVo;
import com.semple.manager.base.vo.resp.QueryPayRecordApprovalListRespVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * @ClassName PayRecordApproveService
 * @Description 对公打款记录审核
 * @Author aofaming
 * @Date 2024/8/5 14:39
 * @Version 1.0
 */
public interface PayRecordApprovalService {




    /***
     * 查询打款审核列表
     * @author aofaming
     * @date 2024/8/5 15:02
       * @param reqVo 
       * @return Page<QueryPayRecordApproveListRespVo> 
     */
    Page<QueryPayRecordApprovalListRespVo> queryList(QueryPayRecordApproveListReqVo reqVo);





    /***
     * 上传审批文件
     * @author aofaming
     * @date 2024/8/5 17:47
       * @param receivedStartTime 
 * @param receivedEndTime 
 * @param file 
       
     */
    void upload(String receivedStartTime, String receivedEndTime, MultipartFile file);




    /***
     * 查询审批失败记录
     * @author aofaming
     * @date 2024/8/6 14:13
       * @param pageIndex 
 * @param pageSize 
 * @param approveId 
       * @return Page<QueryApproveFaillListRespVo> 
     */
    Page<QueryApprovalFaillListRespVo>   queryFailList(Integer pageIndex, Integer pageSize, Long approveId);
}

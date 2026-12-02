package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerPrivatePayRecord;
import com.semple.manager.base.vo.req.AddCustPrivatePayRecordReqVo;
import com.semple.manager.base.vo.req.BatchApprovePrivatePayRecordReqVo;
import com.semple.manager.base.vo.req.QueryCustPrivPayRecordReqVo;
import com.semple.manager.base.vo.resp.CustPriPayRecordPageRespVo;
import com.semple.manager.base.vo.resp.PrivatePayRecordStatisticsRespVo;
import com.semple.manager.base.vo.resp.QueryCustPriPayRecordRespVo;

/**
 * @ClassName CustomerPrivatePayRecordService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/25 9:33
 * @Version 1.0
 */
public interface CustomerPrivatePayRecordService extends IService<CustomerPrivatePayRecord> {
    
    
    /***
     * 添加对私打款
     * @author aofaming
     * @date 2024/10/25 10:34
       * @param addReqVo 
       * @return int 
     */
    int add(AddCustPrivatePayRecordReqVo addReqVo);



    /***
     * 
     * @author aofaming
     * @date 2024/10/25 16:50
       * @param reqVo 
       * @return Page<QueryCustPriPayRecordRespVo> 
     */
    Page<QueryCustPriPayRecordRespVo> queryList(QueryCustPrivPayRecordReqVo reqVo);


    /**
     * 编辑对私打款
     * @param addReqVo
     * @return
     */
    Boolean updateRecord(AddCustPrivatePayRecordReqVo addReqVo);

    /**
     * 认领打款-对私-金额统计
     * @param reqVo
     * @return
     */
    PrivatePayRecordStatisticsRespVo amountStatistics(QueryCustPrivPayRecordReqVo reqVo);

    /**
     * 导入客户信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    void importExcel(String userId, Long corporateId, String fileUrl);

    /**
     * 对私打款-分页
     * @param reqVo
     * @return
     */
    Page<CustPriPayRecordPageRespVo> pageList(QueryCustPrivPayRecordReqVo reqVo);

    /**
     * 对私打款页面-金额统计
     * @param reqVo
     * @return
     */
    String amountStatisticsTwo(QueryCustPrivPayRecordReqVo reqVo);

    /**
     * 批量审核
     * @param param
     * @return
     */
    boolean batchApprove(BatchApprovePrivatePayRecordReqVo param);

    /**
     * 消息通知配置
     * @param param
     * @return
     */
//    Boolean msgConfig(PrivatePayMsgConfigReqVo param);

    /**
     * 获取对私打款消息配置
     * @return
     */
//    PrivatePayMsgConfigReqVo getMsgConfigInfo();

}

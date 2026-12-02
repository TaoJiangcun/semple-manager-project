package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctUpdateRecord;
import com.semple.manager.base.vo.req.AddCustReservUpdateRecordReqVo;
import com.semple.manager.base.vo.resp.QueryCustReserveUpdateRecordRespVo;

public interface CustomerReserveAcctUpdateRecordService extends IService<CustomerReserveAcctUpdateRecord> {


    /***
     * 增加资金账户更新记录
     * @param reqVo
     * @return
     */
    int add(AddCustReservUpdateRecordReqVo reqVo);




    void submitApproval(String id,Integer approvalStatus, String refuseReason);


    /***
     *
     * 分页查询资金账户更新记录
     * @param pageIndex
     * @param pageSize
     * @param custId
     * @param optType
     * @return
     */
    QueryCustReserveUpdateRecordRespVo queryList(Integer pageIndex, Integer pageSize, String custId, Integer optType,String id, Long corporateId,Integer approvalStatus);
}

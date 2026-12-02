package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxIllegalComplaint;
import com.semple.manager.base.vo.resp.tx.QueryTxIllegalComplaintRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年12月02日 14:01
 * @description
 */
public interface TxIllegalComplaintMapper extends BaseMapper<TxIllegalComplaint> {
    Page<QueryTxIllegalComplaintRespVo> findPage(Page<?> page, @Param("advertiserName") String advertiserName, @Param("illegalOrderId") String illegalOrderId,
                                                 @Param("illegalTime") Date illegalTime, @Param("complaintStatus") String complaintStatus,
                                                 @Param("custId") String custId, @Param("responsId") String responsId);

}

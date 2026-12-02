package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.TransferTransaBean;
import org.springframework.stereotype.Repository;


import java.util.List;

/**
 * @ClassName TransferTransaDao
 * @Description 转账交易明细dao
 * @Author aofaming
 * @Date 2024/5/11 11:50
 * @Version 1.0
 */
@Repository
public interface TransferTransaMapper extends BaseMapper<TransferTransaBean> {



    /***
     *  添加转账交易明细记录
     * @author aofaming
     * @date 2024/5/11 17:32
       * @param bean
       * @return int
     */
    Long  addTransferTransa(TransferTransaBean bean);
    
    
    
    /***
     * 通过转账总表id 更新转账交易明细
     * @author aofaming
     * @date 2024/5/11 18:22
       * @param bean 
       * @return int 
     */
    int updateByTransTotalId(TransferTransaBean bean);




    /***
     * 获取转账交易明细记录
     * @author aofaming
     * @date 2024/5/17 11:33
       * @param transTotalId 
       * @return List<TransferCapitalBean> 
     */
   List<TransferTransaBean> getTransferTransa(Integer transTotalId);

}

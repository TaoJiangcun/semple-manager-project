package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.TransferCapitalBean;
import org.springframework.stereotype.Repository;


import java.util.List;

/**
 * @ClassName TransferCapitalDao
 * @Description 转账资金类型dao
 * @Author aofaming
 * @Date 2024/5/11 11:49
 * @Version 1.0
 */
@Repository
public interface TransferCapitalMapper extends BaseMapper<TransferCapitalBean> {
    
    
    
    /***
     * 添加转账资金类型记录
     * @author aofaming
     * @date 2024/5/11 12:40
       * @param transferCapitalBean 
       * @return int 
     */
    int addTransferCapital(TransferCapitalBean  transferCapitalBean);
    
    
    /***
     * 更新转账资金类型状态
     * @author aofaming
     * @date 2024/5/11 18:34
       * @param bean 
       * @return int 
     */
    int updateTransferCapitalStatus(TransferCapitalBean bean);



    /***
     *  根据转账交易明细id 查询转账资金类型
     * @author aofaming
     * @date 2024/5/17 11:34
       * @param transId 
       * @return List<TransferCapitalBean> 
     */
    List<TransferCapitalBean> getTransferCapital(Integer transId);
}

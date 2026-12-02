package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.TransferTotalBean;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName TransferTotalDao
 * @Description 转账总表dao
 * @Author aofaming
 * @Date 2024/5/11 11:50
 * @Version 1.0
 */
@Repository
public interface TransferTotalMapper extends BaseMapper<TransferTotalBean> {
    
    
    /***
     * 添加转账总表记录信息
     * @author aofaming
     * @date 2024/5/11 17:12
       * @param bean 
       * @return int 
     */
    Long addTransferTotal(TransferTotalBean bean);
    
    
    
    /***
     * 通过交易单号更新交易总表
     * @author aofaming
     * @date 2024/5/11 17:52
       * @param bean 
       * @return int 
     */
    int updateByTransferSerial(TransferTotalBean bean);
    

    /***
     * 查询未转账成功的记录
     * @author aofaming
     * @date 2024/5/15 13:30

     * @return List<TransferTotalBean>
     */
    List<TransferTotalBean> getNoTransferOrTransferIng(Map<String,String> map);
}

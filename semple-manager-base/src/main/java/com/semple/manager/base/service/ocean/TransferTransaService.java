package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.TransferTransaBean;
import com.semple.manager.base.vo.req.UpdateTransferTransaStatusReqVo;

/**
 * @ClassName TransferTransaService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:31
 * @Version 1.0
 */
public interface TransferTransaService extends IService<TransferTransaBean> {






    /***
     * 更新转账交易明细状态状态
     * @author aofaming
     * @date 2024/5/11 18:25
       * @param reqVo 
       * @return int 
     */
    int updateTransferStatus(UpdateTransferTransaStatusReqVo reqVo);



}

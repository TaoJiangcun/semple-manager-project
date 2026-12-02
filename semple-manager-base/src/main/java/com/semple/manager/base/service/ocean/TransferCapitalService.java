package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.TransferCapitalBean;
import com.semple.manager.base.vo.req.UpdateTransferCapitaStatusReqVo;

/**
 * @ClassName TransferCapitalService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 11:56
 * @Version 1.0
 */
public interface TransferCapitalService extends IService<TransferCapitalBean> {



    
    
    
    /***
     * 更新转账资金类型转账状态
     * @author aofaming
     * @date 2024/5/11 18:33
       * @param reqVO 
       * @return int 
     */
    int updateTransferStatus(UpdateTransferCapitaStatusReqVo reqVO);
}

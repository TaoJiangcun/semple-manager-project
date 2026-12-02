package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.TransferTotalBean;
import com.semple.manager.base.vo.req.AddTransferTotalReqVo;
import com.semple.manager.base.vo.req.UpdateTransferTotalStatusReqVo;
import com.semple.manager.base.vo.resp.GetTransferTotalRespVo;

import java.util.List;

/**
 * @ClassName TransferTotalService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:30
 * @Version 1.0
 */
public interface TransferTotalService extends IService<TransferTotalBean> {



    /***
     *
     * @author aofaming
     * @date 2024/5/11 17:12
     * @param reqVo
     * @return int
     */
    int  add(AddTransferTotalReqVo reqVo);




    /***
     * 更新转账总表转账状态
     * @author aofaming
     * @date 2024/5/11 17:52
       
       * @return int 
     */
    int updateTransferStatus(UpdateTransferTotalStatusReqVo reqVo);





    

    /***
     * 查询提交转账或者转账状态为转账中的记录-星裴
     * @author aofaming
     * @date 2024/5/17 11:50
       
       * @return List<GetTransferTotalRespVo> 
     */
    List<GetTransferTotalRespVo> getNoTransferOrTransferIng(String agent,String accountType);
}

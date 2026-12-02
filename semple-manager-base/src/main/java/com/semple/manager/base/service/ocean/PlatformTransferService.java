package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.PlatformTransferBean;
import com.semple.manager.base.vo.req.AddPlatformTransferReqVo;
import com.semple.manager.base.vo.req.PlatformTransferVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QeuryRechargeRecordRespVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName PlatformTransferService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:30
 * @Version 1.0
 */
public interface PlatformTransferService extends IService<PlatformTransferBean> {
    
    
    
    /***
     * 添加平台交易记录
     * @author aofaming
     * @date 2024/5/11 15:53
       * @param reqVo 
       * @return int 
     */
    int add(AddPlatformTransferReqVo reqVo);






    /***
     *  批量添加
     * @author aofaming
     * @date 2024/5/17 9:34
     * @param list

     */
    void batchInsert(List<AddPlatformTransferReqVo> list);



    /****
     * 批量更新
     * @author aofaming
     * @date 2024/5/17 10:51
       * @param list 
       
     */
    void batchUpdate(List<UpdatePlatformTransferReqVo> list);

    /***
     * @description 发送交易记录数据
     * @author qinjing
     * @date 2024/5/24 10:57
     * @param
     * @return
     */
    void platformSendData();




    /***
     * 
     * @author aofaming
     * @date 2024/5/22 12:53
       * @param id 
       * @return QeuryRechargeRecordRespVo 
     */
    QeuryRechargeRecordRespVo queryRecharegeRecord(String id);
    /***
     * @description 接收apass传来的交易记录并入库
     * @author qinjing
     * @date 2024/5/22 16:35
     * @param
     * @return
     */

    void platformReceiveData(List<PlatformTransferVo> platformTransferVos);



    
    /****
     * 查询广告账户充值记录
     * @author aofaming
     * @date 2024/5/22 19:23
       * @param advertiserId 
       * @return List<GetAdvRechargeRespVo> 
     */
    List<GetAdvRechargeRespVo> queryAdvRechagreList(String advertiserId);


    /***
     * @description 交易记录状态变更
     * @author qinjing
     * @date 2024/5/24 11:11
     * @param
     * @return
     */
    void updateState(String id,String reason, String tranStatus);


    /***
     * 查询备款账户充值金额
     * @author aofaming
     * @date 2024/6/6 17:14
     * @param reserveFund
     * @return BigDecimal
     */
    BigDecimal queryRechargeTotalAmount(String reserveFund);
}

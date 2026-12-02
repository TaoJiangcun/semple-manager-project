package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.PlatformTransferDetaillBean;
import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.base.vo.req.PlatformTransferDetaillVo;

import java.util.List;

/**
 * @ClassName PlatformTransferDetailService
 * @Description 平台交易明细service
 * @Author aofaming
 * @Date 2024/5/17 17:24
 * @Version 1.0
 */
public interface PlatformTransferDetailService extends IService<PlatformTransferDetaillBean> {



    /***
     * 插入 平台交易记录
     * @author aofaming
     * @date 2024/5/11 16:32
     * @param bean
     * @return int
     */
    int add(AddPlatformTransferDetailReqVo bean);





    /***
     * 批量添加平台交易明细表
     * @author aofaming
     * @date 2024/5/17 9:38
     * @param list

     */
    void batchInsert(List<AddPlatformTransferDetailReqVo> list);

    /***
     * @description 交易明细发送接口
     * @author qinjing
     * @date 2024/5/24 11:00
     * @param
     * @return
     */
    void platformTransferDetailSendData();

    /***
     * @description 交易明细接收接口
     * @author qinjing
     * @date 2024/5/24 11:01
     * @param
     * @return
     */
    void platformTransferDetailReceive(List<PlatformTransferDetaillVo> platformTransferDetaillVos);

}

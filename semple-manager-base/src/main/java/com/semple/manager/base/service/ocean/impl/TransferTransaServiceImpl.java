package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.TransferTransaBean;
import com.semple.manager.base.mapper.ocean.TransferTransaMapper;
import com.semple.manager.base.service.ocean.TransferTransaService;
import com.semple.manager.base.vo.req.UpdateTransferTransaStatusReqVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @ClassName TransferTransaServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:48
 * @Version 1.0
 */
@Service
public class TransferTransaServiceImpl extends ServiceImpl<TransferTransaMapper, TransferTransaBean> implements TransferTransaService {


    @Autowired
    private TransferTransaMapper transferTransaMapper;



    @Override
    public int updateTransferStatus(UpdateTransferTransaStatusReqVo reqVo) {
        TransferTransaBean  transferTransaBean=new TransferTransaBean();
        transferTransaBean.setTransferStatus(reqVo.getTransferStatus());
        transferTransaBean.setTransTotalId(reqVo.getTransTotalId());
        return transferTransaMapper.updateByTransTotalId(transferTransaBean);
    }
}

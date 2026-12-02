package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.TransferCapitalBean;
import com.semple.manager.base.mapper.ocean.TransferCapitalMapper;
import com.semple.manager.base.service.ocean.TransferCapitalService;
import com.semple.manager.base.vo.req.UpdateTransferCapitaStatusReqVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @ClassName TransferCapitalServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 11:57
 * @Version 1.0
 */
@Service
public class TransferCapitalServiceImpl extends ServiceImpl<TransferCapitalMapper, TransferCapitalBean> implements TransferCapitalService {

    @Autowired
    private TransferCapitalMapper transferCapitalMapper;



    @Override
    public int updateTransferStatus(UpdateTransferCapitaStatusReqVo reqVO) {
        TransferCapitalBean bean =new TransferCapitalBean();
        bean.setTransId(reqVO.getTransId());
        bean.setFailReason(reqVO.getFailReason());
        bean.setCapitalType(reqVO.getCapitalType());
        bean.setTransferStatus(reqVO.getTransferStatus());
        return transferCapitalMapper.updateTransferCapitalStatus(bean);
    }
}

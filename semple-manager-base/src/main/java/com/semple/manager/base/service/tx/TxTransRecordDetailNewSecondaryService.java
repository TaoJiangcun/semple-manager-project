package com.semple.manager.base.service.tx;

import com.semple.manager.base.bean.tx.TxTransRecordDetailNewSecondary;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;

import java.util.List;

public interface TxTransRecordDetailNewSecondaryService {




    void insert(List<TxTransRecordDetailNewSecondary> list);




    void updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo>  list);
}

package com.semple.manager.base.service.xhs;

import com.semple.manager.base.bean.xhs.XhsTransRecordDetailNewSecondary;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;

import java.util.List;

public interface XhsTransRecordDetailNewSecondaryService {



    void insert(List<XhsTransRecordDetailNewSecondary> list);





    void updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo>  list);
}

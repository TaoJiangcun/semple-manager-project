package com.semple.manager.base.service.ocean;

import com.semple.manager.base.bean.ocean.TransRecordOceanDetailNewSecondary;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.UpdateTranDetailFrozenAmountReqVo;

import java.util.List;

public interface TransRecordOceanDetailNewSecondaryService {




   /**
    * 批量添加
    * @param detailList
    */
   void   batchInsert(List<AddTransRecordDetailReqVo> detailList);




   void insert(List<TransRecordOceanDetailNewSecondary>  list);




   void updateFrozenAmount(List<UpdateTranDetailFrozenAmountReqVo>  list);
}

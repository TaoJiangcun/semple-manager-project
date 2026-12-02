package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.PlatformTransferDetaillBean;
import com.semple.manager.base.bean.ocean.TransactionDetail;
import com.semple.manager.base.vo.req.PlatformTransferDetaillVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName PlatformTransferDetailDao
 * @Description 平台交易明细表dao
 * @Author aofaming
 * @Date 2024/5/17 17:14
 * @Version 1.0
 */
@Repository
public interface PlatformTransferDetailMapper extends BaseMapper<PlatformTransferDetaillBean> {




    /***
     * 插入 平台交易记录
     * @author aofaming
     * @date 2024/5/11 16:32
     * @param bean
     * @return int
     */
    int add(PlatformTransferDetaillBean bean);





    /***
     * 批量添加平台交易明细表
     * @author aofaming
     * @date 2024/5/17 9:38
     * @param list

     */
    void batchInsert(List<PlatformTransferDetaillBean> list);

    Integer selectCount(@Param("startDate") String startDate, @Param("endDate") String endDate);

    List<TransactionDetail> sendData(@Param("startDate") String startDate, @Param("endDate") String endDate,
                                     @Param("first") Integer first, @Param("row") Integer row);

    void insertList(@Param("list") List<PlatformTransferDetaillVo> platformTransferDetaillVos);
}

package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.PlatformTransferBean;
import com.semple.manager.base.bean.ocean.Transaction;
import com.semple.manager.base.vo.req.PlatformTransferVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;


import java.math.BigDecimal;
import java.util.List;


/**
 * @ClassName PlatformTransferDao
 * @Description 平台交易表dao
 * @Author aofaming
 * @Date 2024/5/11 11:48
 * @Version 1.0
 */
@Repository
public interface PlatformTransferMapper extends BaseMapper<PlatformTransferBean> {
    
    
    /***
     * 插入 平台交易记录
     * @author aofaming
     * @date 2024/5/11 16:32
       * @param bean 
       * @return int 
     */
    int add(PlatformTransferBean bean);




    /***
     * 更新
     * @author aofaming
     * @date 2024/5/11 18:55

       * @return int
     */
    int updatePlatformTransfer(PlatformTransferBean bean);



    /***
     *批量插入
     * @author aofaming
     * @date 2024/5/17 9:38
       * @param list 
       
     */
    void batchInsert(List<PlatformTransferBean> list);


    /***
     * @description 查询前一天交易记录条数
     * @author qinjing
     * @date 2024/5/24 11:28
     * @param
     * @return
     */
    Integer selectCount(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /***
     * @description 查询前一天交易记录，以10条为单位进行返回
     * @author qinjing
     * @date 2024/5/24 11:29
     * @param
     * @return
     */
    List<Transaction> sendData(@Param("startDate") String startDate, @Param("endDate") String endDate,
                               @Param("first") Integer first, @Param("row") Integer row);


    /***
     * 查询重新充值记录
     * @author aofaming
     * @date 2024/5/22 12:43
       * @param id 
       * @return PlatformTransferBean 
     */
    PlatformTransferBean queryRecharegeRecord(@Param("id") String id);


    /***
     * @description 插入交易记录
     * @author qinjing
     * @date 2024/5/24 11:27
     * @param
     * @return
     */
    void insertList(@Param("list") List<PlatformTransferVo> platformTransferVos);




    /***
     * 根据广告账户id查询充值交易记录
     * @author aofaming
     * @date 2024/5/22 19:13
       * @param advertiserId 
       * @return List<PlatformTransferBean> 
     */
    List<GetAdvRechargeRespVo> queryByAdvId(@Param("advertiserId") String advertiserId);

    /***
     * @description 更新交易状态
     * @author qinjing
     * @date 2024/5/24 11:27
     * @param
     * @return
     */
    void updateState(@Param("id") String id, @Param("tranStatus") String tranStatus);


    /***
     * 查询备款账户充值金额
     * @author aofaming
     * @date 2024/6/6 17:15
       * @param reserveFund
       * @return BigDecimal
     */
    BigDecimal  queryRechargeTotalAmount(@Param("reserveFund") String reserveFund);
}

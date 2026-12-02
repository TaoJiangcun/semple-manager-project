package com.semple.manager.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.vo.req.BatchInserReqVo;
import com.semple.manager.data.vo.req.QueryAcctListReqVo;

import java.util.List;

/**
 * @ClassName AdvAcctService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 10:39
 * @Version 1.0
 */
public interface AdvAcctService {




    /***
     * 添加账户
     * @author aofaming
     * @date 2024/11/5 11:04
       * @param advAcct
       * @return int
     */
    int insertAdvAcct(AdvAcct advAcct);


    /***
     * 批量添加
     * @author aofaming
     * @date 2024/11/5 11:04
       * @param reqVo

     */
    void batchInsert(BatchInserReqVo reqVo);



    /***
     * 分页查询账户
     * @author aofaming
     * @date 2024/11/5 11:04
       * @param reqVo
       * @return Page<AdvAcct>
     */
    Page<AdvAcct> queryList(QueryAcctListReqVo reqVo);


    /**
     * 查询所有账号
     * @author aofaming
     * @date 2024/11/5 11:03
       * @param acctType
 * @param agentType
       * @return List<AdvAcct>
     */
    List<String> queryAll( String acctType,String agentType);



   int delete(Long id);


   void batchDelete(Long[] ids);
}

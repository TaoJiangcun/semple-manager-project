package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AcctTypeInfo;
import com.semple.manager.base.vo.req.AddAcctTypeFixedAcctReqVo;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoPageRespVo;
import com.semple.manager.base.vo.resp.QueryAcctTypeInfoRespVo;

import java.util.List;

/**
 * @ClassName AcctTypeInfoService
 * @Description 账户分类信息服务
 * @Author aofaming
 * @Date 2024/7/8 18:09
 * @Version 1.0
 */
public interface AcctTypeInfoService {


    /***
     * 添加平台
     * @author aofaming
     * @date 2024/7/8 18:13
     * @param acctTypeInfos
     * @return Integer
     */
    boolean add(List<AcctTypeInfo> acctTypeInfos, String updateBy, Long corporateId);

    boolean addOrUpdate(AddAcctTypeFixedAcctReqVo addReqVo, String updateBy);



    /***
     * 删除
     * @author aofaming
     * @date 2024/7/8 18:16
     * @param
     * @return Integer
     */
    Integer delete(Long id, String updateBy);



    /***
     * @author feilong
     * @description //分页查询
     * @date  2024/7/26 下午5:19
     * @param pageIndex
     * @param pageSize
     * @param acctTypeName
     * @return * @return {@link Page<QueryAcctTypeInfoRespVo> }
     **/
    Page<QueryAcctTypeInfoPageRespVo> findPage(Integer pageIndex, Integer pageSize, Long agentId, String acctTypeName);

    List<QueryAcctTypeInfoRespVo> findAcctTypeRuleIdIsNull(Long agentId, Integer flag);

    List<QueryAcctTypeInfoRespVo> findAll(Long corporateId, Long agentId, String acctTypeName);


    List<AcctTypeInfoRespVo> queryByIds(List<Long> ids);
}

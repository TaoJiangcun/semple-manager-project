package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.KuaishouAcctApply;
import com.semple.manager.base.vo.req.QueryKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryKuaishouAcctApplyRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @ClassName KuaishouAcctApplyMapper
 * @Description 快手开户申请mapper
 * @Author aofaming
 * @Date 2024/6/28 18:27
 * @Version 1.0
 */
@Repository
public interface KuaishouAcctApplyMapper extends BaseMapper<KuaishouAcctApply> {



    /***
     * 分页查询
     * @author aofaming
     * @date 2024/7/1 15:30
     * @param page
     * @param littleRedbookAcctApply
     * @return Page<QueryLittleRedBookAcctApplyRespVo>
     */
    Page<QueryKuaishouAcctApplyRespVo> queryList(Page<QueryKuaishouAcctApplyReqVo> page,@Param("kuaishouAcctApply") KuaishouAcctApply kuaishouAcctApply);
}

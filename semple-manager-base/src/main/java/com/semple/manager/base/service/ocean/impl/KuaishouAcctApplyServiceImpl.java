package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.KuaishouAcctApply;
import com.semple.manager.base.mapper.ocean.KuaishouAcctApplyMapper;
import com.semple.manager.base.service.ocean.KuaishouAcctApplyService;
import com.semple.manager.base.vo.req.AddKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryKuaishouAcctApplyRespVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @ClassName KuaishouAcctApplyServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/28 18:26
 * @Version 1.0
 */
@Service
public class KuaishouAcctApplyServiceImpl implements KuaishouAcctApplyService {


    @Autowired
    private KuaishouAcctApplyMapper kuaishouAcctApplyMapper;

    @Autowired(required = true)
    private HttpServletRequest httpServletRequest;

    @Override
    public int add(AddKuaishouAcctApplyReqVo reqVo) {
        KuaishouAcctApply ksAcctApply = new KuaishouAcctApply();
        BeanUtils.copyProperties(reqVo, ksAcctApply);
        ksAcctApply.setCreateBy(httpServletRequest.getHeader("userId"));
        return kuaishouAcctApplyMapper.insert(ksAcctApply);
    }

    @Override
    public int updateKuaishouAcctApply(KuaishouAcctApply kuaishouAcctApply) {
        kuaishouAcctApply.setUpdateBy(httpServletRequest.getHeader("userId"));
        return kuaishouAcctApplyMapper.updateById(kuaishouAcctApply);
    }

    @Override
    public int deleteById(Long id) {
        KuaishouAcctApply ksAcctApply = new KuaishouAcctApply();
        ksAcctApply.setId(id);
        ksAcctApply.setUpdateBy(httpServletRequest.getHeader("userId"));
        return kuaishouAcctApplyMapper.deleteById(ksAcctApply);
    }

    @Override
    public Page<QueryKuaishouAcctApplyRespVo> queryList(QueryKuaishouAcctApplyReqVo reqVo) {
        Page<QueryKuaishouAcctApplyReqVo>  page = new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
        KuaishouAcctApply kuaishouAcctApply = new KuaishouAcctApply();
        kuaishouAcctApply.setCustId(reqVo.getCustId());
        kuaishouAcctApply.setResponsId(reqVo.getResponsId());
        kuaishouAcctApply.setAgentCode(reqVo.getAgentCode());
        return kuaishouAcctApplyMapper.queryList(page,kuaishouAcctApply);
    }
}

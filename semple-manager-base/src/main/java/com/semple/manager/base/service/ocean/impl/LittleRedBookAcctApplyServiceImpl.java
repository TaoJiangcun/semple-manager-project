package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.LittleredbookAcctApply;
import com.semple.manager.base.mapper.ocean.LittleRedBookAcctMapper;
import com.semple.manager.base.service.ocean.LittleRedBookAcctApplyService;
import com.semple.manager.base.vo.req.AddLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryLittleRedBookAcctApplyRespVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName LittleRedBookAcctApplyServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/28 17:53
 * @Version 1.0
 */
@Service
public class LittleRedBookAcctApplyServiceImpl  implements LittleRedBookAcctApplyService {


    @Autowired
    private LittleRedBookAcctMapper littleRedBookAcctMapper;

    @Override
    public int add(AddLittleRedBookAcctApplyReqVo reqVo) {
        LittleredbookAcctApply littleRedbookAcctApply =  new LittleredbookAcctApply();
        BeanUtils.copyProperties(reqVo,littleRedbookAcctApply);
        return littleRedBookAcctMapper.insert(littleRedbookAcctApply);
    }

    @Override
    public int updateLittleRedBookAcctApply(LittleredbookAcctApply littleRedbookAcctApply) {
        return littleRedBookAcctMapper.updateById(littleRedbookAcctApply);
    }

    @Override
    public int deleteById(Long id) {
        LittleredbookAcctApply littleRedbookAcctApply =  new LittleredbookAcctApply();
        littleRedbookAcctApply.setId(id);
        return littleRedBookAcctMapper.deleteById(littleRedbookAcctApply);
    }

    @Override
    public Page<QueryLittleRedBookAcctApplyRespVo> queryList(QueryLittleRedBookAcctApplyReqVo reqVo) {
        Page<QueryLittleRedBookAcctApplyReqVo>  page = new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
        LittleredbookAcctApply littleRedbookAcctApply= new LittleredbookAcctApply();
        littleRedbookAcctApply.setCustId(reqVo.getCustId());
        littleRedbookAcctApply.setResponsId(reqVo.getResponsId());
        littleRedbookAcctApply.setAgentCode(reqVo.getAgentCode());
        return littleRedBookAcctMapper.queryList(page,littleRedbookAcctApply);
    }
}

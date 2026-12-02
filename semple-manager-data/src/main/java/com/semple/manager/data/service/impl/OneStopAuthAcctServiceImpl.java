package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.data.bean.OneStopAuthAcct;
import com.semple.manager.data.mapper.OneStopAuthAcctMapper;
import com.semple.manager.data.service.OneStopAuthAcctService;
import com.semple.manager.data.vo.req.AddOneStopAuthAcctReqVo;
import com.semple.manager.data.vo.resp.OneStopAuthAcctRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class OneStopAuthAcctServiceImpl  extends ServiceImpl<OneStopAuthAcctMapper, OneStopAuthAcct>  implements OneStopAuthAcctService {

    @Override
    public void add(AddOneStopAuthAcctReqVo reqVo) {
        String accts = reqVo.getAccts().trim().replaceAll("\n", ",");
        List<String> list = new ArrayList<>(Arrays.asList(accts.split(",")));
        List<OneStopAuthAcct> oneStopAuthAccts = new ArrayList<>();
        for (String acct : list) {
            OneStopAuthAcct oneStopAuthAcct = new OneStopAuthAcct();
            oneStopAuthAcct.setOneStopAuthAcct(acct);
            oneStopAuthAcct.setAddTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT));
            oneStopAuthAcct.setPlatform(reqVo.getPlatform());
            oneStopAuthAccts.add(oneStopAuthAcct);
        }
        this.saveBatch(oneStopAuthAccts);
    }

    @Override
    public Page<OneStopAuthAcctRespVo> queryList(Integer pageIndex, Integer pageSize, String platform) {
        Page page = new Page(pageIndex,pageSize);
        return this.baseMapper.queryList(page,platform);
    }


    @Override
    public Integer deleteById(Long id) {
        return this.baseMapper.deleteById(id);
    }
}

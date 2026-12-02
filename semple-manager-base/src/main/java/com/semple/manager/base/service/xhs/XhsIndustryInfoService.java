package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsIndustryInfo;
import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;

import java.util.List;

public interface XhsIndustryInfoService extends IService<XhsIndustryInfo> {
    List<XhsIndustryInfoRespVo> getIndustryInfoList(Integer  taxonomylevel);
    void syncIndustryInfo();
}

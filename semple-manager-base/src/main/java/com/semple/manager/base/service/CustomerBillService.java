package com.semple.manager.base.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.GetCustBillReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerBillRespVo;

public interface CustomerBillService {




    Page<QueryCustomerBillRespVo> queryList(GetCustBillReqVo reqVo);

}

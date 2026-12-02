package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CustomerInvoiceInformatio;
import com.semple.manager.base.vo.req.AddCustomerInvoiceInformatioReqVo;
import com.semple.manager.base.vo.req.ocean.InvoiceInformatioPageReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerInvoiceInformatioRespVo;

import java.util.List;

/**
 * @author longfei
 * @classname CustomerInvoiceInformatioService
 * @date 2024-11-14 10:37
 * @description 开票信息
 */
public interface CustomerInvoiceInformatioService extends IService<CustomerInvoiceInformatio> {

    /**
     * @author longfei
     * @date 2024-11-14 16:35:31
     * @description 新增开票信息
     */
    Boolean addCustomerInvoiceInformatio(AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo, String createBy);

    /**
     * @author longfei
     * @date 2024-11-14 16:35:49
     * @description 修改开票信息
     */
    Boolean updateCustomerInvoiceInformatio(Long id,AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo, String updateBy);

    /**
     * @author longfei
     * @date 2024-11-14 16:36:19
     * @description 删除开票信息
     */
    Boolean deleteCustomerInvoiceInformatio(Long id, String updateBy);

    /**
     * @author longfei
     * @date 2024-11-14 16:36:33
     * @description 查询开票信息详情
     */
    QueryCustomerInvoiceInformatioRespVo findDetail(Long id);

    /**
     * @author longfei
     * @date 2024-11-14 16:36:51
     * @description 查询开票信息列表
     */
    Page<QueryCustomerInvoiceInformatioRespVo> findPage(InvoiceInformatioPageReqVo param);

    /**
     * @author longfei
     * @date 2024-11-14 16:37:06
     * @description 查询开票信息下拉列表
     */
    List<QueryCustomerInvoiceInformatioRespVo> findSelect(String custId, String invoiceTitle);

    List<CustomerInvoiceInformatio> findByCustIdAndInvoiceTitle(String custId, String invoiceTitle);
}

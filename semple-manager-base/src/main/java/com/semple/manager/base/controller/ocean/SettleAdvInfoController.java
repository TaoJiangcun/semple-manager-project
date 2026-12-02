package com.semple.manager.base.controller.ocean;


import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportSettleAdvInfoRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.SettleAdvInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.SettleAdvInfoService;
import com.semple.manager.base.vo.resp.SettleAdvInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/settle/adv/")
public class SettleAdvInfoController {



    @Autowired
    private SettleAdvInfoService settleAdvInfoService;



    @Autowired
    private SettleAdvInfoExportServiceImpl settleAdvInfoExportService;


    /***
     * 查询结算账户列表
     * @param id
     * @return
     */
    @GetMapping("queryList")
    public Result<List<SettleAdvInfoRespVo>> queryList(@RequestParam("id") String id){
        return Result.success(settleAdvInfoService.queryList(id));
    }


    /***
     * 导入结算账户
     * @param filePath
     * @param calculateType
     * @param custId
     * @param corporateId
     * @param userId
     * @return
     */
    @GetMapping("import/excel")
    public Result<Map<String,Object>>  importExcel(@RequestParam("filePath") String filePath,
                                                   @RequestParam("calculateType") String calculateType,
                                                   @RequestParam("custId") String custId,
                                                   @RequestHeader Long corporateId,
                                                   @RequestHeader String userId){
        return Result.success(settleAdvInfoService.importExcel(filePath, calculateType, custId, corporateId, userId));
    }


    /****
     * 删除账户
     * @param id
     * @return
     */
    @DeleteMapping("delete")
    public Result<Integer> delete(@RequestParam("id") String id){
        return Result.success(settleAdvInfoService.delete(id));
    }



    @GetMapping("export")
    @PreAuthorize(prems = "settle:adv:export")
    public Result<Boolean> export(@RequestParam("id") String id, @RequestHeader String userId) {
        return Result.success(settleAdvInfoExportService.executeExport(id, ExportTypeEnum.SETTLE_ADV_INFO_LIST, userId, ExportSettleAdvInfoRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }
}

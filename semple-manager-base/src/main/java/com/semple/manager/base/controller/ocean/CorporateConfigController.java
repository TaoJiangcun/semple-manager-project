package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.CorporateConfig;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.vo.req.AddCorporateConfigReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("corporate/config/")
public class CorporateConfigController {
    @Autowired
    private CorporateConfigService corporateConfigService;

    /***
     * @author feilong
     * @description 新增配置信息
     * @date 2024/6/27 下午5:57
     * @param corporateConfig
     * @return * @return {@link Result<CorporateConfigRespVo> }
     **/
    @PostMapping("addOrUpdate")
    @PreAuthorize(prems = "corporate")
    public Result<Boolean> insert(@RequestHeader Long corporateId, @Valid @RequestBody AddCorporateConfigReqVo corporateConfig) {
        corporateConfig.setCorporateId(corporateId);
        return Result.success(corporateConfigService.addOrUpdate(corporateConfig));
    }

    /***
     * @author feilong
     * @description 更新配置信息
     * @date 2024/6/27 下午5:59
     * @param id
     * @param corporateConfig
     * @return * @return {@link Result<String> }
     **/
    @PutMapping("update")
    public Result<String> update(@NotNull(message = "id不可为空") @PathVariable Long id, @Valid @RequestBody CorporateConfig corporateConfig) {
        return corporateConfigService.update(id, corporateConfig);
    }


    /**
     * @param id
     * @return * @return {@link Result< String> }
     * @author feilong
     * @description 删除配置信息
     * @date 2024/6/27 下午6:00
     **/
    @DeleteMapping("delete/{id}")
    public Result<String> delete(@NotNull(message = "id不可为空") @PathVariable Long id) {
        return corporateConfigService.delete(id);
    }

    @GetMapping("find")
    public Result<List<CorporateConfigRespVo>> find(@NotNull(message = "翻页索引不可为空") Integer pageIndex,
                                                    @NotNull(message = "翻页大小不可为空") Integer pageSize) {
        return corporateConfigService.find(pageIndex, pageSize);
    }

    @GetMapping("findOne")
    public Result<CorporateConfigRespVo> findOne(
            @RequestHeader("corporateId") Long corporateId,
            @RequestParam("corporationConfigTypeName") String corporationConfigTypeName
    ) {
        return Result.success(corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, corporationConfigTypeName));
    }


    @GetMapping("selectOne")
    public Result<CorporateConfigRespVo> selectOne(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("corporationConfigTypeName") String corporationConfigTypeName
    ) {
        return Result.success(corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, corporationConfigTypeName));
    }
}

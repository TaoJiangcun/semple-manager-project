package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.Corporate;
import com.semple.manager.base.service.ocean.CorporateService;
import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("corporate/")
public class CorporateController {

    @Autowired
    private CorporateService corporateService;

    /**
     * @author feilong
     * @description 新增公司信息
     * @date  2024/6/27 下午2:07
     * @param corporate  公司对象
     * @return * @return {@link Result<Corporate> }
     **/
    @PostMapping("addOrUpdate")
    @PreAuthorize(prems = "corporate")
    public Result<Boolean> addOrUpdate(@Valid @RequestBody Corporate corporate) {
        return Result.success(corporateService.addOrUpdate(corporate));
    }

    /**
     * @author feilong
     * @description 删除公司信息
     * @date  2024/6/27 下午2:07
     * @param id  记录id
     * @return * @return {@link Result< String> }
     **/
    @DeleteMapping("delete/{id}")
    public Result<String> delete(@NotNull(message = "id不可为空") @PathVariable("id") Long id) {
      return corporateService.deleteByPrimaryKey(id);
    }

    /***
     * @author feilong
     * @description //TODO
     * @date  2024/6/27 下午2:05
     * @param id  记录id
     * @param corporate 公司参数
     * @return * @return {@link Result }
     **/
    @PutMapping("update/{id}")
    public Result update(@NotNull(message = "id不可为空") @PathVariable("id") Long id,
                                 @RequestBody Corporate corporate) {
        return corporateService.updateByPrimaryKeySelective(id, corporate);
    }


    /**
     * @author feilong
     * @description 获取全部信息
     * @date  2024/6/27 下午2:05
     * @param pageIndex 分页索引
     * @param pageSize  分页大小
     * @return * @return {@link Result<List<CorporateRespVo>> }
     **/
    @GetMapping("find")
    public Result<Page<CorporateRespVo>> find(@NotNull(message = "翻页索引不可为空") @RequestParam("pageIndex") Integer pageIndex,
                                              @NotNull(message = "翻页大小不可为空") @RequestParam("pageSize") Integer pageSize) {
        return  Result.success(corporateService.selectAll(pageIndex, pageSize));
    }

    @GetMapping("find/list")
    public Result<List<CorporateRespVo>> findList() {
        return Result.success(corporateService.findList());
    }

    @GetMapping("find/detail")
    @PreAuthorize(prems = "corporate")
    public Result<CorporateRespVo> findOne(@RequestHeader("corporateId") Long corporateId) {
        return Result.success(corporateService.findOne(corporateId));
    }

}

package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.bean.ocean.CorporateConfigType;
import com.semple.manager.base.service.ocean.CorporateConfigTypeService;
import com.semple.manager.base.vo.resp.CorporateConfigTypeRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("corporate/config/type")
public class CorporateConfigTypeController {

    @Autowired
    private CorporateConfigTypeService corporateConfigTypeService;

    /**
     * @author feilong
     * @description 新增公司配置类型
     * @date  2024/6/27 下午2:24
     * @param corporateConfigType 配置类型对象
     * @return * @return {@link Result< CorporateConfigType> }
     **/
    @PostMapping("insert")
    public Result<CorporateConfigTypeRespVo> insert(@Valid  @RequestBody CorporateConfigType corporateConfigType) {
        return corporateConfigTypeService.insertCorporateConfigType(corporateConfigType);
    }

    /**
     * @author feilong
     * @description 更新公司配置类型
     * @date  2024/6/27 下午2:26
     * @param id  记录id
     * @param corporateConfigType  配置类型对象
     * @return * @return {@link Result<String> }
     **/
    @PutMapping("update/{id}")
    public Result<String> update(@NotNull(message = "id不可为空")  @PathVariable Long id, @Valid @RequestBody CorporateConfigType corporateConfigType){
        return corporateConfigTypeService.updateCorporateConfigType(id, corporateConfigType);
    }

    /**
     * @author feilong
     * @description 删除公司配置
     * @date  2024/6/27 下午2:28
     * @param id  记录id
     * @return * @return {@link Result<String> }
     **/
    @DeleteMapping("delete/{id}")
    public Result<String> delete(@NotNull(message = "id不可为空") @PathVariable Long id){
        return corporateConfigTypeService.deleteCorporateConfigType(id);
    }

    /**
     * @author feilong
     * @description 分页获取公司配置信息
     * @date  2024/6/27 下午2:32
     * @param pageIndex  翻页索引
     * @param pageSize  翻页大小
     * @return * @return {@link Result<List<CorporateConfigType>> }
     **/
    @GetMapping("find")
    public Result<List<CorporateConfigTypeRespVo>> find(@NotNull(message = "翻页索引不可为空") Integer pageIndex,
                                                        @NotNull(message = "翻页大小不可为空") Integer pageSize){
        return corporateConfigTypeService.selectCorporateConfigTypeList(pageIndex, pageSize);
    }
}

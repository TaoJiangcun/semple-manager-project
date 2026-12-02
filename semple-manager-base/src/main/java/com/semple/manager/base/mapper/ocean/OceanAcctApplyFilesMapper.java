package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.OceanAcctApplyFiles;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName OceanAcctApplyFilesMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/13 18:12
 * @Version 1.0
 */
@Repository
public interface OceanAcctApplyFilesMapper extends BaseMapper<OceanAcctApplyFiles> {





    /***
     * 批量新增
     * @author aofaming
     * @date 2024/8/13 18:24
       * @param list

     */
    void batchInsert(List<OceanAcctApplyFiles> list);



    /***
     * 根据申请id 和类型查询 开户申请文件
     * @author aofaming
     * @date 2024/8/15 11:53
       * @param applyId 
 * @param type 
       * @return List<String> 
     */
    List<String> queryAcctApplyFiles(@Param("applyId") Long applyId,@Param("type")String type);
}

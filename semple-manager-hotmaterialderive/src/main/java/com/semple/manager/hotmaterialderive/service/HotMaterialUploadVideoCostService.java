package com.semple.manager.hotmaterialderive.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.req.vo.AddVideoReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.UploadVideoCostRespVo;
import org.springframework.web.bind.annotation.RequestParam;

public interface HotMaterialUploadVideoCostService {




    Page<UploadVideoCostRespVo>  queryList(Integer pageIndex, Integer pageSize,Long corporateId);




    void addVideo(AddVideoReqVo reqVo, Long corporateId,String userId);
}

package com.semple.manager.hotmaterialderive.req.vo;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class UploadMaterialReqVo implements java.io.Serializable  {


    private String advertiserId;

    private List<String> videoIds;
}

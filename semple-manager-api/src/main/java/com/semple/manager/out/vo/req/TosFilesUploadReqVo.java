package com.semple.manager.out.vo.req;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

/**
 * @ClassName TosFilesUploadReqVo
 * @Description 桶文件批量上传
 * @Author aofaming
 * @Date 2024/3/1 15:24
 * @Version 1.0
 */
@Data
public class TosFilesUploadReqVo implements Serializable {


    private MultipartFile file;

    private String id;
}

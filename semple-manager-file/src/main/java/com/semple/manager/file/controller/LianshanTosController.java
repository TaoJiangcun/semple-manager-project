package com.semple.manager.file.controller;

import com.semple.manager.file.service.LianshanTosService;
import com.semple.manager.out.vo.req.TosFilesUploadReqVo;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @ClassName LianshanTosController
 * @Description 连山tos对象存储桶操作
 * @Author aofaming
 * @Date 2024/2/21 17:52
 * @Version 1.0
 */

@RestController
@RequestMapping("/tos/")
@Slf4j
public class LianshanTosController {



    @Autowired
    private LianshanTosService lianshanTosService;






    /***
     *
     * @author aofaming
     * @date 2024/2/21 18:26
       * @param file
       * @return Result<String>
     */
    @PostMapping("filesUpload.do")
    public Result<Map<String,String>>  filesUpload(@RequestParam("fileList") List<TosFilesUploadReqVo> fileList){
        return Result.success(lianshanTosService.filesUpload(fileList));
    }



    /***
     *
     * @author aofaming
     * @date 2024/2/21 18:26
     * @param file
     * @return Result<String>
     */
    @PostMapping(path="fileUpload.do",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String,String>>  fileUpload(@RequestPart("file") MultipartFile file, @RequestParam("id") String id){
        return Result.success(lianshanTosService.fileUpload(file,id));
    }

    /***
     *
     * @author aofaming
     * @date 2024/2/21 18:26
     * @param file
     * @return Result<String>
     */
    @PostMapping(path="filesUpload.do",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String,String>>  filesUpload(@RequestPart("file") MultipartFile file){
        return Result.success(lianshanTosService.filesUpload(file,null));
    }



    /***
     * 查询桶下 指定目录文件
     * @author aofaming
     * @date 2024/2/23 15:47
       * @param batchId
       * @return Result<List<Map<Object>>>
     */
    @GetMapping("listFile.do")
    public Result<List<Map<String, Object>>> listFile(@RequestParam("batchId") String batchId){
        return Result.success(lianshanTosService.listFile(batchId));
    }
    
    
    /***
     * 下载文件到本地
     * @author aofaming
     * @date 2024/2/28 16:52
       * @param url 
 * @param response 
       
     */
    @GetMapping("downloadFile.do")
    public void  downloadFile(@RequestParam("url") String url, HttpServletResponse response){
        lianshanTosService.downloadFile(url,response);
    }
}

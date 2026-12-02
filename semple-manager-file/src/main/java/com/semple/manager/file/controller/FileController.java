package com.semple.manager.file.controller;

import com.semple.manager.file.service.FileService;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @ClassName FileController
 * @Description 文件处理
 * @Author aofaming
 * @Date 2024/1/11 10:59
 * @Version 1.0
 */
@RestController
@Slf4j
public class FileController {

    @Autowired
    private FileService fileService;


    @PostMapping("upload.do")
    public Result<String> uploadFile(@RequestParam(value = "file", required = true) MultipartFile file){
        return Result.success(fileService.upload(file));
    }


    @PostMapping("uploadFile")
    public Result<String> uploadFile(@RequestParam(value = "file", required = true) MultipartFile file, @RequestParam("path") String path){
        return Result.success(fileService.uploadFile(file,path));
    }


    @GetMapping("getDownloadUrl")
    public Result<String> getDownloadUrl(@RequestParam("fileName") String fileName,@RequestParam("path") String path){
        return Result.success(fileService.getDownloadUrl(fileName,path));
    }
}

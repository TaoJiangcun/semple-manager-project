package com.semple.manager.file.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @ClassName FileService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/1/11 11:02
 * @Version 1.0
 */
public interface FileService {



    String upload(MultipartFile file);



    String uploadFile(MultipartFile file, String type);


    String getDownloadUrl(String fileName,String path);
}

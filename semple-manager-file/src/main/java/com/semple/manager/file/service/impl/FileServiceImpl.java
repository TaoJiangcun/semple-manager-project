package com.semple.manager.file.service.impl;

import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.file.config.BaseConfig;
import com.semple.manager.file.service.FileService;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName FileServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/1/11 11:02
 * @Version 1.0
 */
@Service
@Slf4j
public class FileServiceImpl implements FileService {


    @Autowired
    private BaseConfig baseConfig;

    @Override
    public String upload(MultipartFile file) {
        FileOutputStream outs=null;
        try {
            InputStream ins = file.getInputStream();

            String day = DateUtils.dateToStr(new Date());
            String path = "transpic".concat(File.separator).concat(day);
            String uploadPath = baseConfig.oceanTransPicPath.concat(path);
            File filePath = new File(uploadPath);
            if (!filePath.exists()) {
                filePath.mkdirs();
            }
            Long timestamp = System.currentTimeMillis();
            String fileName = timestamp+".png";
            String allPath = uploadPath.concat(File.separator).concat(fileName);
            outs = new FileOutputStream(allPath);
            int len;
            byte[] bytes = new byte[1024];
            //读取一个bytes的文件内容
            while ((len = ins.read(bytes)) != -1) {
                outs.write(bytes, 0, len);
            }
            log.info("上传成功：{}", allPath);
            return baseConfig.oceanSempleDomainName.concat(path).concat(File.separator).concat(fileName);
        } catch (Exception e) {
            log.error("上传异常！{}", ExceptionUtils.getThrowables(e));
        }finally {
            if(outs!=null){
                try {
                    outs.close();
                }catch (Exception e){
                    log.error("关闭流异常！{}", ExceptionUtils.getThrowables(e));
                }
            }
        }
        return null;
    }

    @Override
    public String uploadFile(MultipartFile file, String path) {
        String filepath = "file/uploadfile/".concat(path);
        String uploadPath = baseConfig.oceanTransPicPath.concat(filepath);
        File filePath = new File(uploadPath);
        if (!filePath.exists()) {
            filePath.mkdirs();
        }
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String historyFileName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String fileName = historyFileName + System.currentTimeMillis() + suffix;
        String allPath = uploadPath.concat(File.separator).concat(fileName);
        try {
            file.transferTo(new File(allPath));
        } catch (IOException e) {
            log.error("上传文件记录失败{}", ExceptionUtils.getStackTrace(e));
        }
        return fileName;
    }

    @Override
    public String getDownloadUrl(String fileName,String  path) {
        String filepath = "file/uploadfile/".concat(path);
        return baseConfig.oceanSempleDomainName.concat(filepath).concat(File.separator).concat(fileName);
    }
}

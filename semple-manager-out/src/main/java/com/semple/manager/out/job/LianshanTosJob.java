package com.semple.manager.out.job;

import com.semple.manager.common.service.LianshanTosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @ClassName LianshanTosJob
 * @Description 连山存储桶定时任务
 * @Author aofaming
 * @Date 2024/3/8 15:33
 * @Version 1.0
 */
@Component
@Slf4j
public class LianshanTosJob {


    @Autowired
    private LianshanTosService lianshanTosService;



    /***
     * 删除存储桶上传后 存在云服务器的临时文件定时任务
     * @author aofaming
     * @date 2024/3/8 15:47
       
       
     */
    public void deleteTempFile(){
        lianshanTosService.deleteTempFile();
    }

}

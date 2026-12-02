package com.semple.manager.common.util;

import com.volcengine.tos.TOSV2;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * @ClassName ClearBufferThread
 * @Description TODO
 * @Author aofaming
 * @Date 2024/1/22 16:38
 * @Version 1.0
 */
@Slf4j
public class ClearBufferThread implements Runnable {

    private InputStream inputStream;

    private TOSV2 tos;

    private String bucketName;

    private String file;

    private String objectKey;



    public ClearBufferThread(InputStream inputStream,TOSV2 tos,String bucketName,String file,String objectKey){
        this.inputStream = inputStream;
        this.tos = tos;
        this.bucketName = bucketName;
        this.file = file;
        this.objectKey = objectKey;
    }

    @Override
    public void run() {
        try{
            String result=null;
            BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
            while((result=br.readLine()) != null){
                log.info("job result [" + result + "]");
            }
            FileTosUploadUtil.uploadLargeFile(tos, bucketName, file, objectKey);
        } catch(Exception e){
            throw new RuntimeException(e);
        }
    }
}

package com.semple.manager.common.util;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * @ClassName CleanErrorBufferThread
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/14 18:36
 * @Version 1.0
 */
@Slf4j
public class CleanErrorBufferThread implements Runnable {
    private InputStream inputStream;

    public CleanErrorBufferThread(InputStream inputStream){
        this.inputStream = inputStream;
    }

    @Override
    public void run() {
        try{
            String result=null;
            BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
            while((result=br.readLine()) != null){
                log.info("job result [" + result + "]");
            }
        } catch(Exception e){
            throw new RuntimeException(e);
        }
    }
}

package com.semple.manager.base.service.ocean;

import com.semple.manager.out.vo.req.TosFilesUploadReqVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @ClassName LianshanTosService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/2/21 18:20
 * @Version 1.0
 */
public interface LianshanTosService {






    /***
     * 断点续传文件到桶
     * @author aofaming
     * @date 2024/2/21 18:52
       * @param file 
       * @return String 
     */
    Map<String,String> filesUpload(List<TosFilesUploadReqVo> fileList);



    /***
     * 断点续传文件到桶
     * @author aofaming
     * @date 2024/2/21 18:52
     * @param file
     * @return String
     */
    Map<String,String> fileUpload(MultipartFile file, String id);


    Map<String,String> filesUpload(MultipartFile file, String id);
    Map<String,String> videoUpload(MultipartFile file);

    /***
     * 同步上传字节数组到桶，上传完成才返回公网地址；失败抛异常。
     * 用于回调等需要"返回地址立即可访问"的场景（异步 filesUpload 返回的是预测地址）。
     * @param bytes 文件字节
     * @param objectKey 桶内对象键（含目录与带扩展名文件名）
     * @return 桶公网域名 + objectKey
     */
    String uploadBytesSync(byte[] bytes, String objectKey);


    /***
     * 列举对象
     * @author aofaming
     * @date 2024/2/23 14:58
       
       * @return Map<Object> 
     */
    List<Map<String,Object>> listFile(String batchId);





    /***
     * 删除3个月之前的对象存储桶中对象
     * @author aofaming
     * @date 2024/2/26 16:39
       
       
     */
    void deleteObjectBeforeThreeMoth();
    
    /***
     * 删除云服务器临时文件
     * @author aofaming
     * @date 2024/2/26 10:39
       
       
     */
    void  deleteTempFile();




    /***
     * 文件下载
     * @author aofaming
     * @date 2024/2/28 16:51
       * @param url 
 * @param response 
       
     */
    void downloadFile(String url, HttpServletResponse response);


}

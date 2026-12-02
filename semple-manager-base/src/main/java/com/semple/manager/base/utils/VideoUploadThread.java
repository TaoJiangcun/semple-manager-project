package com.semple.manager.base.utils;

import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TosClientException;
import com.volcengine.tos.TosServerException;
import com.volcengine.tos.comm.event.DataTransferListener;
import com.volcengine.tos.comm.event.DataTransferType;
import com.volcengine.tos.comm.event.UploadEventType;
import com.volcengine.tos.model.object.GetObjectV2Input;
import com.volcengine.tos.model.object.GetObjectV2Output;
import com.volcengine.tos.model.object.ObjectMetaRequestOptions;
import com.volcengine.tos.model.object.UploadEventListener;
import com.volcengine.tos.model.object.UploadFileV2Input;
import com.volcengine.tos.model.object.UploadFileV2Output;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @ClassName FileUploadThread
 * @Description 文件上传线程
 * @Author aofaming
 * @Date 2024/2/22 11:07
 * @Version 1.0
 */
@Slf4j
public class VideoUploadThread implements Runnable {


    private byte[] fileBytes;

    private String originalFileName;


    private String filename;

    private String uploadPath;

    private TOSV2 tos;

    private String bucketName;

    private String objectKey;


    private String snapshotPath;

    public VideoUploadThread(byte[] fileBytes, String originalFileName , String uploadPath, TOSV2 tos, String bucketName, String objectKey,String snapshotPath) {
        this.fileBytes = fileBytes;
        this.originalFileName = originalFileName;
        this.filename = filename;
        this.uploadPath = uploadPath;
        this.tos = tos;
        this.bucketName = bucketName;
        this.objectKey = objectKey;
        this.snapshotPath = snapshotPath;
    }

    @Override
    public void run() {
        FileOutputStream outs = null;
        String allPath = null;
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(fileBytes);
            allPath = uploadPath.concat(File.separator).concat(originalFileName);
            outs = new FileOutputStream(allPath);
            int len;
            byte[] bytes = new byte[1024];
            //读取一个bytes的文件内容
            while ((len = byteArrayInputStream.read(bytes)) != -1) {
                outs.write(bytes, 0, len);
            }
            log.info("上传到云服务成功：{}", allPath);
            uploadLargeFile(tos,bucketName,allPath, objectKey,snapshotPath);
        } catch (Exception e) {
            log.error("上传异常！{}", ExceptionUtils.getThrowables(e));
        } finally {
            try {
                if (outs != null) {
                    outs.close();
                }
            } catch (Exception e) {
                log.error("关闭流异常！{}", ExceptionUtils.getThrowables(e));
            }
        }
    }


    private void uploadLargeFile(TOSV2 tos, String bucketName, String file, String objectKey,String snapshotPath) {
        // taskNum 设置并发上传的并发数，范围为 1-1000，默认为 1
        int taskNum = 10;
        // partSize 设置文件分片大小，范围为 5MB-5GB，默认为 20MB
        long partSize = 50 * 1024 * 1024;
        // enableCheckpoint 设置是否开启断点续传功能，开启则会在本地记录上传进度
        boolean enableCheckpoint = true;
        // checkpointFilePath 设置断点续传记录文件存放位置，若不设置则默认在 uploadFileDirectory 路径下生成
        // 其格式为 {uploadFileDirectory}.{bucket+objectKey 的 Base64Md5 值}.upload
        try {
            UploadFileV2Input input = new UploadFileV2Input().setBucket(bucketName).setKey(objectKey)
                    .setFilePath(file).setEnableCheckpoint(enableCheckpoint)
                    .setPartSize(partSize).setTaskNum(taskNum);
            UploadEventListener listener = uploadEvent -> {
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCreateMultipartUploadSucceed) {
                    log.info("断点续传成功");
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCreateMultipartUploadFailed) {
                    log.info("断点续传失败,重新上传");
                    tos.uploadFile(input);
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventUploadPartSucceed) {
                    log.info("断点续传成功");
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventUploadPartFailed) {
                    log.info("断点续传失败,重新上传");
                    tos.uploadFile(input);
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventUploadPartAborted) {
                    log.info("断点续传失败,重新上传!");
                    tos.uploadFile(input);
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCompleteMultipartUploadSucceed) {
                    log.info("断点续传成功");
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCompleteMultipartUploadFailed) {
                    log.info("断点续传失败，重新上传");
                    tos.uploadFile(input);
                }
            };

            // 以下代码展示如何设置客户端限速
            // 配置上传对象最大限速为 20MB/s，平均限速为 5MB/s。
//            RateLimiter limiter = new DefaultRateLimiter(20 * 1024 * 1024, 5 * 1024 * 1024);
//            input.setRateLimiter(limiter);
            input.setUploadEventListener(listener);

            // 以下代码展示如何处理进度条
            // 在 ObjectMetaRequestOptions 中设置文件大小，可在进度条中显示 total 总长度，否则 DataTransferStatus.getTotalBytes 值为 -1。
            ObjectMetaRequestOptions options = new ObjectMetaRequestOptions().setContentLength(new File(file).length());
            input.setOptions(options);
            // 自定义实现 DataTransferListener，实现进度条功能
            input.setDataTransferListener(getDataTransferListener());
            UploadFileV2Output output = tos.uploadFile(input);
            String style = "video/snapshot,t_300"; //视频截帧，截取第 300ms 的视频帧
            GetObjectV2Input snapsInput = new GetObjectV2Input().setBucket(bucketName).setKey(objectKey).setProcess(style)
                    .setSaveBucket(Base64.getUrlEncoder().encodeToString(bucketName.getBytes(StandardCharsets.UTF_8)))
                    .setSaveObject(Base64.getUrlEncoder().encodeToString(snapshotPath.getBytes(StandardCharsets.UTF_8)));
            try (ByteArrayOutputStream stream = new ByteArrayOutputStream();
                 GetObjectV2Output snapsOutput = tos.getObject(snapsInput)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = snapsOutput.getContent().read(buffer)) != -1) {
                    stream.write(buffer, 0, length);
                }
                String respBody = stream.toString("UTF-8");
                log.info("Image inspect success, inspect info is " + respBody);
            } catch (Exception e) {
                log.error("获取图片截帧异常！{}", ExceptionUtils.getStackTrace(e));
            }
            log.info("上传文件成功！, 对象的 etag： {},对象的 crc64 ： {},删除文件：{} ", output.getEtag(), output.getHashCrc64ecma());
        } catch (TosClientException e) {
            // 操作失败，捕获客户端异常，一般情况是请求参数错误，此时请求并未发送
            log.error("上传文件失败, 异常信息:{}", ExceptionUtils.getThrowables(e));
        } catch (TosServerException e) {
            // 操作失败，捕获服务端异常，可以获取到从服务端返回的详细错误信息
            log.error("上传文件失败,异常信息:{}", ExceptionUtils.getThrowables(e));
            log.error("StatusCode: {},Code,{},Message:{}, RequestID:{}", e.getStatusCode(), e.getCode(), e.getMessage(), e.getRequestID());
        } catch (Exception e) {
            // 作为兜底捕获其他异常，一般不会执行到这里
            log.error("上传文件异常, 异常信息:{} ", ExceptionUtils.getThrowables(e));
        }
    }


    /***
     * 追踪断点续传进度
     * @author aofaming
     * @date 2024/2/22 18:32

     * @return DataTransferListener
     */
    private DataTransferListener getDataTransferListener() {
        // 自定义实现 DataTransferListener 的 dataTransferStatusChange 接口
        return dataTransferStatus -> {
            if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_STARTED) {
                log.info("上传文件开始");
            } else if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_RW) {
                BigDecimal d = new BigDecimal(dataTransferStatus.getConsumedBytes())
                        .divide(new BigDecimal(dataTransferStatus.getTotalBytes()), 2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
                log.info("上传文件,  已经发送 %{} , 总共 {} bytes.\n",
                        d.intValue(),
                        dataTransferStatus.getTotalBytes());
            } else if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_FAILED) {
                BigDecimal d = new BigDecimal(dataTransferStatus.getConsumedBytes())
                        .divide(new BigDecimal(dataTransferStatus.getTotalBytes()), 2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
                log.info("上传文件 失败, 已经发送 %{}, 总共 {} bytes.\n",
                        d.intValue(), dataTransferStatus.getTotalBytes());
            } else if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_SUCCEED) {
                log.info("上传文件 成功, 已经发送 {} bytes, 总共 {} bytes.\n",
                        dataTransferStatus.getConsumedBytes(), dataTransferStatus.getTotalBytes());
            }
        };
    }
}

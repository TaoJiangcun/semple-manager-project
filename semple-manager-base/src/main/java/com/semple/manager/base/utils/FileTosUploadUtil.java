package com.semple.manager.base.utils;

import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import com.volcengine.tos.TosClientException;
import com.volcengine.tos.TosServerException;
import com.volcengine.tos.comm.event.DataTransferListener;
import com.volcengine.tos.comm.event.DataTransferType;
import com.volcengine.tos.comm.event.UploadEventType;
import com.volcengine.tos.model.object.ObjectMetaRequestOptions;
import com.volcengine.tos.model.object.UploadEventListener;
import com.volcengine.tos.model.object.UploadFileV2Input;
import com.volcengine.tos.model.object.UploadFileV2Output;
import lombok.extern.slf4j.Slf4j;


import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 上传本地文件到 TOS，记录断点续传事件及传输进度。
 *
 * @Author aofaming
 * @Date 2024/2/22 11:07
 * @Version 1.0
 */
@Slf4j
public class FileTosUploadUtil {


    /**
     * 使用进程环境中的 TOS 凭据上传本地文件，失败时向调用方传播原始异常。
     *
     * @param region     TOS 区域
     * @param endpoint   TOS 服务地址
     * @param bucketName 存储桶名称
     * @param file       本地文件路径
     * @param objectKey  存储桶中的对象键
     * @throws TosClientException 客户端上传失败
     * @throws TosServerException 服务端拒绝上传
     */
    public static void uploadLargeFile(String region, String endpoint, String bucketName, String file, String objectKey) {

        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");

        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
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
            // SDK 同步调用失败回调；在回调内再次上传会无限递归，重试交由 SDK 处理。
            UploadEventListener listener = uploadEvent -> {
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCreateMultipartUploadSucceed) {
                    log.info("断点续传成功");
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCreateMultipartUploadFailed) {
                    log.info("断点续传失败");
                    log.warn("TOS 上传失败事件：{}", uploadEvent.getUploadEventType(), uploadEvent.getTosException());
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventUploadPartSucceed) {
                    log.info("断点续传成功");
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventUploadPartFailed) {
                    log.info("断点续传失败");
                    log.warn("TOS 上传失败事件：{}", uploadEvent.getUploadEventType(), uploadEvent.getTosException());
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventUploadPartAborted) {
                    log.info("断点续传失败!");
                    log.warn("TOS 上传失败事件：{}", uploadEvent.getUploadEventType(), uploadEvent.getTosException());
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCompleteMultipartUploadSucceed) {
                    log.info("断点续传成功");
                }
                if (uploadEvent.getUploadEventType() == UploadEventType.UploadEventCompleteMultipartUploadFailed) {
                    log.info("断点续传失败");
                    log.warn("TOS 上传失败事件：{}", uploadEvent.getUploadEventType(), uploadEvent.getTosException());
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
            log.info("上传文件成功！, 对象的 etag： {},对象的 crc64 ： {} ", output.getEtag(), output.getHashCrc64ecma());
        } catch (TosClientException e) {
            // 操作失败，捕获客户端异常，一般情况是请求参数错误，此时请求并未发送
            log.error("TOS 客户端上传失败", e);
            throw e;
        } catch (TosServerException e) {
            // 操作失败，捕获服务端异常，可以获取到从服务端返回的详细错误信息
            log.error("TOS 服务端上传失败", e);
            log.error("StatusCode: {},Code,{},Message:{}, RequestID:{}", e.getStatusCode(), e.getCode(), e.getMessage(), e.getRequestID());
            throw e;
        } catch (RuntimeException e) {
            // 作为兜底捕获其他异常，一般不会执行到这里
            log.error("上传文件异常", e);
            throw e;
        }
    }


    /**
     * 追踪断点续传进度，未知或零总长度不计算百分比。
     *
     * @return 跳过未知或零总长度百分比计算的进度监听器
     * @author aofaming
     * @date 2024/2/22 18:32
     */
    private static DataTransferListener getDataTransferListener() {
        // 自定义实现 DataTransferListener 的 dataTransferStatusChange 接口
        return dataTransferStatus -> {
            if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_STARTED) {
                log.info("上传文件开始");
            } else if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_RW) {
                BigDecimal d = dataTransferStatus.getTotalBytes() <= 0 ? BigDecimal.ZERO : new BigDecimal(dataTransferStatus.getConsumedBytes())
                        .divide(BigDecimal.valueOf(dataTransferStatus.getTotalBytes()), 2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
                log.info("上传文件,  已经发送 %{} , 总共 {} bytes.\n",
                        d.intValue(),
                        dataTransferStatus.getTotalBytes());
            } else if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_FAILED) {
                BigDecimal d = dataTransferStatus.getTotalBytes() <= 0 ? BigDecimal.ZERO : new BigDecimal(dataTransferStatus.getConsumedBytes())
                        .divide(BigDecimal.valueOf(dataTransferStatus.getTotalBytes()), 2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
                log.info("上传文件 失败, 已经发送 %{}, 总共 {} bytes.\n",
                        d.intValue(), dataTransferStatus.getTotalBytes());
            } else if (dataTransferStatus.getType() == DataTransferType.DATA_TRANSFER_SUCCEED) {
                log.info("上传文件 成功, 已经发送 {} bytes, 总共 {} bytes.\n",
                        dataTransferStatus.getConsumedBytes(), dataTransferStatus.getTotalBytes());
            }
        };
    }
}

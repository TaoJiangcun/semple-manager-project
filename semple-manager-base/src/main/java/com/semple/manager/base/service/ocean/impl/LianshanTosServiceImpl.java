package com.semple.manager.base.service.ocean.impl;

import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.service.ocean.LianshanTosService;
import com.semple.manager.base.utils.FileUploadThread;
import com.semple.manager.base.utils.VideoUploadThread;
import com.semple.manager.out.vo.req.TosFilesUploadReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import com.volcengine.tos.TOSV2;
import com.volcengine.tos.TOSV2ClientBuilder;
import com.volcengine.tos.TosClientException;
import com.volcengine.tos.TosServerException;
import com.volcengine.tos.comm.event.DownloadEventType;
import com.volcengine.tos.model.object.*;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName LianshanTosServiceImpl
 * @Description 连山tos对象存储桶操作
 * @Author aofaming
 * @Date 2024/2/21 18:23
 * @Version 1.0
 */
@Service
@Slf4j
public class LianshanTosServiceImpl implements LianshanTosService {

    @Autowired
    private BaseConfig baseConfig;

    @Override
    public Map<String, String> filesUpload(List<TosFilesUploadReqVo> fileList) {
        //1.多线程批量上传文件到云服务器
        ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String path = "temp".concat(File.separator).concat(timestamp);
        String uploadPath = baseConfig.tosTempPath.concat(path);
        File filePath = new File(uploadPath);
        if (!filePath.exists()) {
            filePath.mkdirs();
        }

        //2.遍历上传到云服务器的文件夹
        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);

        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("batchId", timestamp);
        String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
        log.info("执行文件批量上传开始");
        try {
            for (TosFilesUploadReqVo reqVo : fileList) {
                MultipartFile file = reqVo.getFile();
                String id = reqVo.getId();
                String originalFileName = file.getOriginalFilename();
                String filename = originalFileName.substring(0, originalFileName.lastIndexOf("."));
                String day = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
                String objectKey = day.concat("/").concat(timestamp).concat("/").concat(originalFileName);
                FileUploadThread thread = new FileUploadThread(file.getBytes(),originalFileName, uploadPath, tos, bucketName, objectKey, id);
                executor.execute(thread);
                resultMap.put(filename, tosVideoBucketDomain.concat(objectKey));
            }
            log.info("执行文件批量上传结束");
        } catch (Exception e) {
            log.error("文件对象上传到tos桶出现异常！，异常信息{}", ExceptionUtils.getThrowables(e));
        }
        return resultMap;
    }


    @Override
    public Map<String, String> fileUpload(MultipartFile file, String id) {
        //1.多线程批量上传文件到云服务器
        ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String path = "temp".concat(File.separator).concat(timestamp);
        String uploadPath = baseConfig.tosTempPath.concat(path);
        File filePath = new File(uploadPath);
        if (!filePath.exists()) {
            filePath.mkdirs();
        }
        //2.遍历上传到云服务器的文件夹
        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);

        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("batchId", timestamp);
        String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
        log.info("执行文件批量上传开始");
        try {
            String originalFileName = file.getOriginalFilename();
            String filename = originalFileName.substring(0, originalFileName.lastIndexOf("."));
            String day = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
            String objectKey = day.concat("/").concat(timestamp).concat("/").concat(originalFileName);
            FileUploadThread thread = new FileUploadThread(file.getBytes(),originalFileName, uploadPath, tos, bucketName, objectKey,id);
            executor.execute(thread);
            resultMap.put(filename, tosVideoBucketDomain.concat(objectKey));
            log.info("执行文件批量上传结束");
        } catch (Exception e) {
            log.error("文件对象上传到tos桶出现异常！，异常信息{}", ExceptionUtils.getThrowables(e));
        }
        return resultMap;
    }

    @Override
    public Map<String, String> filesUpload(MultipartFile file,String id) {
        //1.多线程批量上传文件到云服务器
        ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
        String day = DateUtils.dateToStr(new Date());
        String path = "transpic".concat(File.separator).concat(day);
        String allPath = baseConfig.oceanTransPicPath.concat(path);
        File filePath = new File(allPath);
        if (!filePath.exists()) {
            filePath.mkdirs();
        }
        //2.遍历上传到云服务器的文件夹
        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        Map<String, String> resultMap = new HashMap<>();
        String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
        log.info("执行文件批量上传开始");
        try {
            String originalFileName = file.getOriginalFilename();
            String filename = originalFileName.substring(0, originalFileName.lastIndexOf("."));
            String objectKey = day.concat("/").concat(originalFileName);
            FileUploadThread thread = new FileUploadThread(file.getBytes(),originalFileName, allPath, tos, bucketName, objectKey,id);
            executor.execute(thread);
            resultMap.put("url", tosVideoBucketDomain.concat(objectKey));
            log.info("执行文件批量上传结束");
        } catch (Exception e) {
            log.error("文件对象上传到tos桶出现异常！，异常信息{}", ExceptionUtils.getThrowables(e));
        }
        return resultMap;
    }



    @Override
    public Map<String, String> videoUpload(MultipartFile file) {
        //1.多线程批量上传文件到云服务器
        ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String path = "temp".concat(File.separator).concat(timestamp);
        String uploadPath = baseConfig.tosTempPath.concat(path);
        File filePath = new File(uploadPath);
        if (!filePath.exists()) {
            filePath.mkdirs();
        }
        //2.遍历上传到云服务器的文件夹
        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        Map<String, String> resultMap = new HashMap<>();
        String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
        log.info("执行文件批量上传开始");
        try {
            String originalFileName = file.getOriginalFilename();
            String filename = originalFileName.substring(0, originalFileName.lastIndexOf("."));
            String day = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
            String objectKey = day.concat("/").concat(timestamp).concat("/").concat(originalFileName);
            String snapshotPath = day.concat("/").concat(timestamp).concat("/").concat(filename+"_snapshot.jpg");
            VideoUploadThread thread = new VideoUploadThread(file.getBytes(),originalFileName,uploadPath, tos, bucketName, objectKey,snapshotPath);
            executor.execute(thread);
            resultMap.put("url", tosVideoBucketDomain.concat(objectKey));
            resultMap.put("posterUrl", tosVideoBucketDomain.concat(snapshotPath));
            resultMap.put("filename", originalFileName);
            log.info("执行文件批量上传结束");
        } catch (Exception e) {
            log.error("文件对象上传到tos桶出现异常！，异常信息{}", ExceptionUtils.getThrowables(e));
        }
        return resultMap;
    }

    public void deleteTempFile() {
        String basePath = baseConfig.tosTempPath.concat("temp");
        File basePathFile = new File(basePath);
        File[] files = basePathFile.listFiles();
        String timestamp = DateUtils.currentbeforeThirtyMin(DateUtils.DATETIME_FORMAT_SHORT);
        for (File file : files) {
            String dicName = file.getName();
            dicName = dicName.substring(0, 14);
            String pa = file.getPath();
            Date dicDate = DateUtils.strToDate(dicName, DateUtils.DATETIME_FORMAT_SHORT);
            Date currentbeforeThirtyDate = DateUtils.strToDate(timestamp, DateUtils.DATETIME_FORMAT_SHORT);
            if (dicDate.before(currentbeforeThirtyDate)) {
                delFile(new File(pa));
            }
        }
        log.info("删除临时文件完成！");
    }


    private void delFile(File index) {
        if (index.isDirectory()) {
            File[] files = index.listFiles();
            for (File file : files) {
                if (file.isDirectory()) {
                    delFile(file);
                } else {
                    file.delete();
                }
            }
        }
        index.delete();
    }

    @Override
    public String uploadBytesSync(byte[] bytes, String objectKey) {
        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        try (InputStream in = new ByteArrayInputStream(bytes)) {
            PutObjectInput putObjectInput = new PutObjectInput().setBucket(bucketName).setKey(objectKey).setContent(in);
            PutObjectOutput output = tos.putObject(putObjectInput);
            log.info("同步上传tos桶成功, objectKey={}, etag={}, crc64={}", objectKey, output.getEtag(), output.getHashCrc64ecma());
            return baseConfig.tosVideoBucketDomain.concat(objectKey);
        } catch (TosClientException | TosServerException e) {
            log.error("同步上传tos桶失败, objectKey={}", objectKey, e);
            throw new IllegalStateException("同步上传tos桶失败, objectKey=" + objectKey, e);
        } catch (IOException e) {
            log.error("同步上传tos桶流异常, objectKey={}", objectKey, e);
            throw new IllegalStateException("同步上传tos桶失败, objectKey=" + objectKey, e);
        }
    }

    private static void uploadSmallFile(TOSV2 tos, String bucketName, InputStream fileInputStream, String objectKey) {
        try {
            PutObjectInput putObjectInput = new PutObjectInput().setBucket(bucketName).setKey(objectKey).setContent(fileInputStream);
            PutObjectOutput output = tos.putObject(putObjectInput);
            log.info("上传文件成功, 对象的 etag：{},对象的 crc64：{} ", output.getEtag(), output.getHashCrc64ecma());
        } catch (TosClientException e) {
            // 操作失败，捕获客户端异常，一般情况是请求参数错误，此时请求并未发送
            log.error("上传文件失败, 异常信息:{}", ExceptionUtils.getThrowables(e));
        } catch (TosServerException e) {
            // 操作失败，捕获服务端异常，可以获取到从服务端返回的详细错误信息
            log.error("上传文件失败,异常信息:{}", ExceptionUtils.getThrowables(e));
            log.error("StatusCode: {},Code,{},Message:{}, RequestID:{}", e.getStatusCode(), e.getCode(), e.getMessage(), e.getRequestID());
        } catch (Exception e) {
            // 作为兜底捕获其他异常，一般不会执行到这里
            log.error("上传文件失败，异常信息:{} ", ExceptionUtils.getThrowables(e));
        }
    }


    /***
     * 获取文件夹下文件列表
     * @author aofaming
     * @date 2024/2/22 18:32
     * @param filePath
     * @return List<String>
     */
    private List<String> getFileListFromPath(String filePath) {
        List<String> fileList = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return fileList;
        }
        File[] files = file.listFiles();
        if (files == null || files.length == 0) {
            return fileList;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                fileList.addAll(getFileListFromPath(f.getPath()));
            } else {
                fileList.add(f.getPath());
            }
        }
        return fileList;
    }


    @Override
//    @Scheduled(cron = "0 0 22 * * ?")
    public void deleteObjectBeforeThreeMoth() {
        String currentbeforeThreeMothDate = DateUtils.currentbeforeThreeMoth(DateUtils.DATE_DEFAULT_SHORT_FORMAT);
        String delimiter = "/";
        String prefix = currentbeforeThreeMothDate.concat("/");

        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        int maxKeys = 10;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        List<ObjectTobeDeleted> objs = new ArrayList<>();
        try {
            boolean isTruncated = true;
            String continuationToken = null;
            while (isTruncated) {
                ListObjectsType2Input input = new ListObjectsType2Input().setBucket(bucketName)
                        .setMaxKeys(maxKeys).setDelimiter(delimiter).setPrefix(prefix).setContinuationToken(continuationToken);
                ListObjectsType2Output output = tos.listObjectsType2(input);
                log.info("列举对象成功，truncate:{}, token:{}", output.isTruncated(), output.getNextContinuationToken());
                if (output.getContents() != null) {

                    for (int i = 0; i < output.getContents().size(); i++) {
                        ListedObjectV2 object = output.getContents().get(i);
                        objs.add(new ObjectTobeDeleted().setKey(object.getKey()));
                    }
                }
                if (output.getCommonPrefixes() != null) {
                    for (int i = 0; i < output.getCommonPrefixes().size(); i++) {
                        ListedCommonPrefix commonPrefix = output.getCommonPrefixes().get(i);
                        log.info("列出前缀目录是 {}", commonPrefix.getPrefix());
                        // commonPrefix 为子目录，可用其作为 prefix 参数继续往下列举
                        listCommonPre(bucketName, maxKeys, delimiter, commonPrefix.getPrefix(), tos, objs);
                    }
                }
                isTruncated = output.isTruncated();
                continuationToken = output.getNextContinuationToken();
            }

            if (!CollectionUtils.isEmpty(objs)) {
                DeleteMultiObjectsV2Input input = new DeleteMultiObjectsV2Input().setBucket(bucketName).setObjects(objs);
                DeleteMultiObjectsV2Output output = tos.deleteMultiObjects(input);
                log.info("批量删除对象成功 !");
                if (output.getDeleteds() != null) {
                    for (int i = 0; i < output.getDeleteds().size(); i++) {
                        Deleted deleted = output.getDeleteds().get(i);
                        log.info("删除的对象是{} ", deleted);
                    }
                }
                if (output.getErrors() != null) {
                    for (int i = 0; i < output.getErrors().size(); i++) {
                        DeleteError error = output.getErrors().get(i);
                        log.info("删除对象出错是{} ", error);
                    }
                }
            } else {
                log.info("对象存储桶中无3个月前当天数据，不需删除！");
            }
        } catch (TosClientException e) {
            log.error("删除文件失败, 异常信息:{}", ExceptionUtils.getThrowables(e));
        } catch (TosServerException e) {
            log.error("删除文件失败,异常信息:{}", ExceptionUtils.getThrowables(e));
            log.error("StatusCode: {},Code,{},Message:{}, RequestID:{}", e.getStatusCode(), e.getCode(), e.getMessage(), e.getRequestID());
        } catch (Exception e) {
            log.error("删除文件失败，异常信息:{} ", ExceptionUtils.getThrowables(e));
        }

    }

    @Override
    public List<Map<String, Object>> listFile(String batchId) {
        batchId = batchId.trim();
        String delimiter = "/";
        String prefix = "";
        if (!StringUtils.isEmpty(batchId)) {
            String day = batchId.substring(0, 8);
            prefix = day.concat("/");
        } else {
            prefix = "";
        }
        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        int maxKeys = 10;
        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        List<Map<String, Object>> resultList = new ArrayList<>();
        try {
            boolean isTruncated = true;
            String continuationToken = null;
            while (isTruncated) {
                ListObjectsType2Input input = new ListObjectsType2Input().setBucket(bucketName)
                        .setMaxKeys(maxKeys).setDelimiter(delimiter).setPrefix(prefix).setContinuationToken(continuationToken);
                ListObjectsType2Output output = tos.listObjectsType2(input);

                log.info("列举对象成功，truncate:{}, token:{}", output.isTruncated(), output.getNextContinuationToken());
                if (output.getContents() != null) {

                    for (int i = 0; i < output.getContents().size(); i++) {
                        Map<String, Object> resultMap = new HashMap<>();
                        ListedObjectV2 object = output.getContents().get(i);
                        resultMap.put("key", object.getKey());
                        resultMap.put("size", object.getSize());
                        resultMap.put("storageClass", object.getStorageClass());
                        resultMap.put("etag", object.getEtag());
                        resultMap.put("lastModified", object.getLastModified());
                        resultMap.put("hashCrc64ecma", object.getHashCrc64ecma());
                        resultList.add(resultMap);
                    }
                }
                if (output.getCommonPrefixes() != null) {
                    for (int i = 0; i < output.getCommonPrefixes().size(); i++) {
                        ListedCommonPrefix commonPrefix = output.getCommonPrefixes().get(i);
                        log.info("列出前缀目录是 {}", commonPrefix.getPrefix());
                        // commonPrefix 为子目录，可用其作为 prefix 参数继续往下列举
                        listCommonPrefix(bucketName, maxKeys, delimiter, commonPrefix.getPrefix(), tos, resultList);
                    }
                }
                isTruncated = output.isTruncated();
                continuationToken = output.getNextContinuationToken();
            }
        } catch (TosClientException e) {
            log.error("列举文件失败, 异常信息:{}", ExceptionUtils.getThrowables(e));
        } catch (TosServerException e) {
            log.error("列举文件失败,异常信息:{}", ExceptionUtils.getThrowables(e));
            log.error("StatusCode: {},Code,{},Message:{}, RequestID:{}", e.getStatusCode(), e.getCode(), e.getMessage(), e.getRequestID());
        } catch (Exception e) {
            log.error("列举文件失败，异常信息:{} ", ExceptionUtils.getThrowables(e));
        }
        return resultList;
    }


    private static void listCommonPrefix(String bucketName, int maxKeys, String delimiter, String prefix, TOSV2 tos, List<Map<String, Object>> resultList) {
        boolean isTruncated = true;
        String continuationToken = null;
        while (isTruncated) {
            ListObjectsType2Input input = new ListObjectsType2Input().setBucket(bucketName).setMaxKeys(maxKeys)
                    .setDelimiter(delimiter).setContinuationToken(continuationToken).setPrefix(prefix);
            ListObjectsType2Output output = tos.listObjectsType2(input);
            log.info("列举对象成功, truncate {}, token {}.\n",
                    output.isTruncated(), output.getNextContinuationToken());
            if (output.getContents() != null) {
                for (int i = 0; i < output.getContents().size(); i++) {
                    ListedObjectV2 object = output.getContents().get(i);
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put("key", object.getKey());
                    resultMap.put("size", object.getSize());
                    resultMap.put("storageClass", object.getStorageClass());
                    resultMap.put("etag", object.getEtag());
                    resultMap.put("lastModified", object.getLastModified());
                    resultMap.put("hashCrc64ecma", object.getHashCrc64ecma());
                    resultList.add(resultMap);
                }
            }
            if (output.getCommonPrefixes() != null) {
                for (int i = 0; i < output.getCommonPrefixes().size(); i++) {
                    ListedCommonPrefix commonPrefix = output.getCommonPrefixes().get(i);
                    log.info("列出前缀目录是 {} ", commonPrefix.getPrefix());
                    listCommonPrefix(bucketName, maxKeys, delimiter, commonPrefix.getPrefix(), tos, resultList);
                }
            }
            isTruncated = output.isTruncated();
            continuationToken = output.getNextContinuationToken();
        }
    }


    private static void listCommonPre(String bucketName, int maxKeys, String delimiter, String prefix, TOSV2 tos, List<ObjectTobeDeleted> resultList) {
        boolean isTruncated = true;
        String continuationToken = null;
        while (isTruncated) {
            ListObjectsType2Input input = new ListObjectsType2Input().setBucket(bucketName).setMaxKeys(maxKeys)
                    .setDelimiter(delimiter).setContinuationToken(continuationToken).setPrefix(prefix);
            ListObjectsType2Output output = tos.listObjectsType2(input);
            log.info("列举对象成功, truncate {}, token {}.\n",
                    output.isTruncated(), output.getNextContinuationToken());
            if (output.getContents() != null) {
                for (int i = 0; i < output.getContents().size(); i++) {
                    ListedObjectV2 object = output.getContents().get(i);
                    resultList.add(new ObjectTobeDeleted().setKey(object.getKey()));

                }
            }
            if (output.getCommonPrefixes() != null) {
                for (int i = 0; i < output.getCommonPrefixes().size(); i++) {
                    ListedCommonPrefix commonPrefix = output.getCommonPrefixes().get(i);
                    log.info("列出前缀目录是 {} ", commonPrefix.getPrefix());
                    listCommonPre(bucketName, maxKeys, delimiter, commonPrefix.getPrefix(), tos, resultList);
                }
            }
            isTruncated = output.isTruncated();
            continuationToken = output.getNextContinuationToken();
        }
    }

    @Override
    public void downloadFile(String url, HttpServletResponse response) {


        String endpoint = baseConfig.tosEndpoint;
        String region = baseConfig.tosRegion;
        String accessKey = System.getenv("TOS_ACCESS_KEY");
        String secretKey = System.getenv("TOS_SECRET_KEY");
        String bucketName = baseConfig.tosBucketName;
        String objectKey = url.replace(baseConfig.tosVideoBucketDomain, "");
        String localDownloadPath = baseConfig.downloadPath.concat(objectKey);

        // taskNum 设置并发上传的并发数，范围为 1-1000
        int taskNum = 5;
        // partSize 设置文件分片大小，范围为 5MB - 5GB，默认为 20MB
        long partSize = 10 * 1024 * 1024;
        // enableCheckpoint 设置是否开启断点续传功能，开启则会在本地记录上传进度
        boolean enableCheckpoint = true;
        // checkpointFilePath 设置断点续传记录文件存放位置，若不设置则默认在 downloadFilePath 路径下生成
        // 其格式为 {downloadFilePath}.{bucket+objectKey+versionID 的 Base64Md5 值}.download

        TOSV2 tos = new TOSV2ClientBuilder().build(region, endpoint, accessKey, secretKey);
        InputStream inStream = null;
        try {
            DownloadFileInput input = new DownloadFileInput().setBucket(bucketName).setKey(objectKey)
                    .setFilePath(localDownloadPath).setEnableCheckpoint(enableCheckpoint)
                    .setPartSize(partSize).setTaskNum(taskNum);
            DownloadEventListener listener = downloadEvent -> {
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventCreateTempFileSucceed) {
                    log.info("event change, createTempFile succeed");
                }
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventCreateTempFileFailed) {
                    log.info("event change, createTempFile failed");
                    tos.downloadFile(input);
                }
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventDownloadPartSucceed) {
                    log.info("event change, downloadPart succeed");
                }
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventDownloadPartFailed) {
                    log.info("event change, downloadPart failed");
                    tos.downloadFile(input);
                }
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventDownloadPartAborted) {
                    log.info("event change, downloadPart aborted");
                }
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventRenameTempFileSucceed) {
                    log.info("event change, renameTempFile succeed");
                }
                if (downloadEvent.getDownloadEventType() == DownloadEventType.DownloadEventRenameTempFileFailed) {
                    log.info("event change, renameTempFile failed");
                    tos.downloadFile(input);
                }
            };
            input.setDownloadEventListener(listener);
            DownloadFileOutput output = tos.downloadFile(input);
            inStream = new FileInputStream(localDownloadPath);
            byte[] b = new byte[1024];
            int len;
            while ((len = inStream.read(b)) > 0) {
                response.getOutputStream().write(b, 0, len);
            }
        } catch (TosClientException e) {
            log.error("下载文件失败, 异常信息:{}", ExceptionUtils.getThrowables(e));
        } catch (TosServerException e) {
            log.error("下载文件失败,异常信息:{}", ExceptionUtils.getThrowables(e));
            log.error("StatusCode: {},Code,{},Message:{}, RequestID:{}", e.getStatusCode(), e.getCode(), e.getMessage(), e.getRequestID());
        } catch (Exception e) {
            log.error("下载文件失败，异常信息:{} ", ExceptionUtils.getThrowables(e));
        } finally {
            if (inStream != null) {
                try {
                    inStream.close();
                } catch (IOException e) {
                    log.error("下载文件关闭流异常信息:{} ", ExceptionUtils.getThrowables(e));
                }
            }
        }
    }
}

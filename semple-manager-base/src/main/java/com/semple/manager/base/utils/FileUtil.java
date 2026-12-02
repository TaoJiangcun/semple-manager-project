package com.semple.manager.base.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;

/**
 * @author feilong
 * @date 2025年02月20日 14:25
 * @description
 */
@Slf4j
public class FileUtil {
    public static MultipartFile convertFileToMultipartFile(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        return new MockMultipartFile(file.getName(), file.getName(), "application/octet-stream", input);
    }

    public static String getFileNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }

        // Remove query parameters if present
        String pathOnly = url.split("\\?")[0];

        // Get filename from path
        int lastSlashIndex = pathOnly.lastIndexOf('/');
        if (lastSlashIndex >= 0 && lastSlashIndex < pathOnly.length() - 1) {
            return pathOnly.substring(lastSlashIndex + 1);
        }

        return pathOnly;
    }

    /**
     * Extract file extension from URL
     * @param url URL string
     * @return File extension (e.g. ".jpg", ".png") or empty string if no extension found
     */
    public static String getFileExtensionFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }

        // Get filename from URL
        String fileName = getFileNameFromUrl(url);
        if (fileName.isEmpty()) {
            return "";
        }

        // Extract extension from filename
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex);
        }

        return "";
    }

    public static void downloadFileToLocal(String fileUrl, String localPath) throws MalformedURLException {
        URL url = new URL(fileUrl);
        File targetFile = new File(localPath);

        // 确保父目录存在
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        try (ReadableByteChannel channel = Channels.newChannel(url.openStream());
             FileOutputStream fos = new FileOutputStream(localPath);
             FileChannel fileChannel = fos.getChannel()) {
            fileChannel.transferFrom(channel, 0, Long.MAX_VALUE);
            // 验证文件是否存在
            if (!targetFile.exists() || targetFile.length() == 0) {
                throw new RuntimeException("文件下载失败或文件为空: " + localPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("下载文件失败: " + fileUrl, e);
        }
    }

    /**
     * Delete local temporary file after use
     *
     * @param filePath Local file path
     */
    public static void deleteLocalFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        try {
            File file = new File(filePath);
            if (file.exists()) {
                if (!file.delete())
                    log.error("Failed to delete local temporary file: {}", filePath);
            }
        } catch (Exception e) {
            log.error("Error deleting local temporary file: {}", filePath, e);
        }
    }


}

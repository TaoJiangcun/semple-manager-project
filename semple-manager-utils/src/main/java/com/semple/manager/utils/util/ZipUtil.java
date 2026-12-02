package com.semple.manager.utils.util;

import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveOutputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;

import java.io.*;

/**
 * @ClassName TarUtil
 * @Description 压缩帮助类
 * @Author aofaming
 * @Date 2024/4/17 12:05
 * @Version 1.0
 */
public class ZipUtil {

    private static final int BUFFER_SIZE = 2048;

    public static void compress(File sourceFile, File targetFile) throws IOException, ArchiveException {
        // 如果目标文件不存在，创建一个
        if (!targetFile.exists()) {
            targetFile.createNewFile();
        }

        OutputStream outputStream = new FileOutputStream(targetFile);
        ArchiveOutputStream archiveOutputStream = null;
        try {
            // 创建 RAR 归档输出流
            archiveOutputStream = new ArchiveStreamFactory().createArchiveOutputStream("zip", outputStream);

            // 打包文件
            compressRecursive(sourceFile, "", archiveOutputStream);
        } finally {
            // 关闭归档输出流
            if (archiveOutputStream != null) {
                archiveOutputStream.finish();
            }

            // 关闭输出流
            if (outputStream != null) {
                outputStream.close();
            }
        }
    }

    private static void compressRecursive(File file, String path, ArchiveOutputStream archiveOutputStream) throws IOException {
        String fileName = file.getName();
        String fileFullName = path + fileName;

        // 如果是目录，递归打包
        if (file.isDirectory()) {
            ArchiveEntry entry = archiveOutputStream.createArchiveEntry(file, fileFullName + "/");
            archiveOutputStream.putArchiveEntry(entry);
            archiveOutputStream.closeArchiveEntry();

            File[] files = file.listFiles();
            for (File subFile : files) {
                compressRecursive(subFile, fileFullName + "/", archiveOutputStream);
            }
        } else {
            // 如果是文件，直接打包
            InputStream inputStream = new FileInputStream(file);
            ArchiveEntry entry = archiveOutputStream.createArchiveEntry(file, fileFullName);
            archiveOutputStream.putArchiveEntry(entry);

            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                archiveOutputStream.write(buffer, 0, length);
            }

            archiveOutputStream.closeArchiveEntry();
            inputStream.close();
        }
    }

}

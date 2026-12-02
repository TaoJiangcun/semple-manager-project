package com.semple.manager.common.util;

import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveOutputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    public static void main(String[] args) {


        String content = "【账户充值】\\子账号ID: 67A42fa447411c0015652368\\n金额：5287.19\\n@星裴小助手  ";
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        content = content.replaceAll("\\p{Z}", "");
        Pattern pattern = Pattern.compile("投放账号ID(\\：|\\:)(\\d+).*?金额(\\：|\\:)([\\d.]+)");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            result.add(map);
        }
        Pattern pattern2 = Pattern.compile("子账号ID(\\：|\\:)([a-zA-Z0-9]+).*?金额(\\：|\\:)([\\d.]+)");
        Matcher matcher2 = pattern2.matcher(content);
        while (matcher2.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher2.group(2));
            map.put("amount", matcher2.group(4));
            result.add(map);
        }


        System.out.println( result);

    }


    public  boolean wxXhsRechargeMsgMatch(String source) {
        if ((source.contains("【账户充值】") && source.contains("投放账号ID") && source.contains("金额")) ||
                (source.contains("【账户充值】") && source.contains("子账号ID") && source.contains("金额"))){
            return true;
        } else {
            return false;
        }
    }

}

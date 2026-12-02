package com.semple.manager.utils.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * @filename HttpClientUtils
 * @description HTTP请求工具类
 * @autor aofaming
 * @date 2023/5/5 14:19
 */
@Slf4j
public class HttpClientUtils {

    private static int statusCode = 200;
    private static int statuscode = 201;

    /**
     * GET请求
     *
     * @param path 请求地址
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/5 14:29
     */
    public static String doGet(String path) throws IOException {
        log.info("请求url:{}", path);
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /**
     * POST请求
     *
     * @param path 请求地址
     * @param data 请求参数
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/5 14:30
     */
    public static String doPost(String path, String data) throws IOException {
        log.info("参数：{},请求url:{}", data, path);
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        try (OutputStream os = conn.getOutputStream()) {
            byte[] postData = data.getBytes(StandardCharsets.UTF_8);
            os.write(postData, 0, postData.length);
        }
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }



    public static String doPostRpa(String path, String data) throws IOException {
        log.info("参数：{},请求url:{}", data, path);
        URL url = new URL(path);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(20000);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] postData = data.getBytes(StandardCharsets.UTF_8);
            os.write(postData, 0, postData.length);
        } catch (SocketTimeoutException e) {
            log.error("doPostRpa 写入请求体超时，url: {}, 参数: {}", path, data, e);
            Map<String, String> errorMap = new HashMap<>();
            errorMap.put("code", "504");
            errorMap.put("message", "Read timed out during request body write");
            return JsonUtils.toJson(errorMap);
        }

        int responseCode;
        try {
            responseCode = conn.getResponseCode();
        } catch (SocketTimeoutException e) {
            log.error("doPostRpa 获取响应码超时，url: {}, 参数: {}", path, data, e);
            Map<String, String> errorMap = new HashMap<>();
            errorMap.put("code", "504");
            errorMap.put("message", "Read timed out during response code retrieval");
            return JsonUtils.toJson(errorMap);
        }

        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }


    /**
     * GET请求
     *
     * @param path    请求地址
     * @param headers 请求头
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/5 14:30
     */
    public static String doGet(String path, Map<String, String> headers) throws IOException {
        log.info("header:{} ,请求url:{}", JsonUtils.toJson(headers), path);
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        addHeaders(conn, headers);
        int responseCode = conn.getResponseCode();
        log.info("get 请求返回 responseCode：{}", responseCode);
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /**
     * GET请求
     *
     * @param path    请求地址
     * @param headers 请求头
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/5 14:30
     */
    public static String doGet(String path, String data, Map<String, String> headers) throws IOException, IllegalAccessException {
        log.info("header:{} ,请求url:{}", JsonUtils.toJson(headers), path);
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        addHeaders(conn, headers);
        try (OutputStream os = conn.getOutputStream()) {
            byte[] postData = data.getBytes(StandardCharsets.UTF_8);
            os.write(postData, 0, postData.length);
        }
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /**
     * POST请求
     *
     * @param path    请求地址
     * @param data    请求数据
     * @param headers 请求头
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/5 14:31
     */
    public static String doPost(String path, String data, Map<String, String> headers) throws IOException {
        log.info("参数：{}，header:{} ,请求url:{}", data, JsonUtils.toJson(headers), path);
        System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2,SSLv3");
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        conn.setDoOutput(true);
        addHeaders(conn, headers);


        try (OutputStream os = conn.getOutputStream()) {
            byte[] postData = data.getBytes(StandardCharsets.UTF_8);
            os.write(postData, 0, postData.length);
        }
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /**
     * POST请求
     *
     * @param path    请求地址
     * @param data    请求数据
     * @param headers 请求头
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/5 14:31
     */
    public static String doPatch(String path, String data, Map<String, String> headers) throws IOException {
        log.info("参数：{}，header:{} ,请求url:{}", data, JsonUtils.toJson(headers), path);
        System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2,SSLv3");
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("X-HTTP-Method-Override", "PATCH");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        conn.setDoOutput(true);
        addHeaders(conn, headers);


        try (OutputStream os = conn.getOutputStream()) {
            byte[] postData = data.getBytes(StandardCharsets.UTF_8);
            os.write(postData, 0, postData.length);
        }
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /***
     * @description
     * @author qinjing
     * @date 2024/4/25 16:27
     * @param path    请求地址
     * @param data    请求数据
     * @param headers 请求头
     * @return java.lang.String
     * @return
     */
    public static String doPostOcr(String path, String data, Map<String, String> headers) throws IOException {
        log.info("参数：{}，header:{} ,请求url:{}", data, JsonUtils.toJson(headers), path);
        System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2,SSLv3");
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        addHeaders(conn, headers);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] postData = data.getBytes(StandardCharsets.UTF_8);
            os.write(postData, 0, postData.length);
        }
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode || responseCode == statuscode) {
            Map<String, List<String>> headerFields = conn.getHeaderFields();
            String sb = headerFields.get("X-Subject-Token").get(0);

            log.info("请求url:{},结果:{}", path, sb.toString());
            return sb.toString();
        } else {
            // 读取返回数据
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /***
     *post表单请求
     * @author aofaming
     * @date 2024/2/28 9:53
     * @param path
     * @param data
     * @param
     * @return String
     */
    public static String doPostForm(String path, Map<String, Object> data, Map<String, String> headers) throws IOException {
        log.info("参数：{} ,请求url:{}", data, path);
        String twoHeaders = "--";
        String BOUNDARY = "011000010111000001101001";
        String end = "\r\n";
        BufferedReader in = null;
        URL url = new URL(path);
        HttpURLConnection conn = null;
        DataOutputStream outputStream = null;
        String rs = "";
        try {
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestProperty("Connection", "Keep-Alive");
            conn.setRequestProperty("Charset", "UTF-8");
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + BOUNDARY);
            addHeaders(conn, headers);
            outputStream = new DataOutputStream(conn.getOutputStream());
            Set<Map.Entry<String, Object>> entries = data.entrySet();
            for (Map.Entry<String, Object> entry : entries) {
                // 每次都清空buffer，避免写入上次的数据
                outputStream.writeBytes(twoHeaders + BOUNDARY + end);
                Object value = entry.getValue();
                if (!(value instanceof File)) {
                    outputStream.writeBytes("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"" + end);
                    outputStream.writeBytes(end);
                    outputStream.writeBytes(value.toString() + end);
                } else {
                    File file = (File) entry.getValue();
                    outputStream.writeBytes("Content-Disposition: form-data; name=\"" + entry.getKey() + "\";filename=\"" + file.getName() + "\"" + end + end);
                    FileInputStream ins = new FileInputStream(file.getPath());
                    int bytes = -1;
                    byte[] bufferOut = new byte[1024];
                    while ((bytes = ins.read(bufferOut)) != -1) {
                        outputStream.write(bufferOut, 0, bytes);
                    }
                    // 文件流后面添加换行，否则文件后面的一个参数会丢失
                    outputStream.writeBytes(end);
                    ins.close();
                }
            }
            if (entries != null && data.size() > 0) {
                outputStream.writeBytes(twoHeaders + BOUNDARY + twoHeaders + end);
            }
            outputStream.flush();
            try {
                int responseCode = conn.getResponseCode();
                if (responseCode == statusCode) {
                    in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    String line = "";
                    while ((line = in.readLine()) != null) {
                        rs += line;
                    }
                } else {
                    Map<String, String> map = new HashMap<>();
                    map.put("code", responseCode + "");
                    map.put("message", "");
                    map.put("msg", "");
                    return JsonUtils.toJson(map);
                }
                log.info("请求url:{},结果:{}", path, rs);
            } catch (Exception e) {
                log.error("请求表单数据异常 ，url为{},参数为{},异常信息为{}", path, data, ExceptionUtils.getThrowables(e));
                rs = null;
            }
            return rs;
        } finally {
            try {
                outputStream.close();
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
            }
            outputStream = null;
            if (conn != null)
                conn.disconnect();
            conn = null;
        }
    }

    /**
     * @param imageUrl 图片链接
     * @param savePath 保存地址
     * @return boolean
     * @author feilong
     * @date 2025/2/20 10:28
     * @description 下载图片请求
     */
    public static boolean downloadImage(String imageUrl, String savePath) {
        log.info("下载图片，url: {}, 保存路径: {}", imageUrl, savePath);
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(100000);
            conn.setReadTimeout(600000);
            int responseCode = conn.getResponseCode();
            if (responseCode == statusCode) {
                try (InputStream inputStream = conn.getInputStream();
                     FileOutputStream outputStream = new FileOutputStream(savePath)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                    log.info("图片下载成功，保存路径: {}", savePath);
                    return true;
                }
            } else {
                log.error("下载图片失败，url: {}, 返回状态码: {}", imageUrl, responseCode);
                return false;
            }
        } catch (IOException e) {
            log.error("下载图片异常，url: {}, 异常信息: {}", imageUrl, ExceptionUtils.getStackTrace(e));
            return false;
        }
    }


    /**
     * DELETE请求
     *
     * @param path    请求地址
     * @param headers 请求头
     * @return java.lang.String
     */
    public static String doDelete(String path, Map<String, String> headers) throws IOException {
        log.info("header:{} ,请求url:{}", JsonUtils.toJson(headers), path);
        System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2,SSLv3");
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(100000);
        conn.setReadTimeout(600000);
        addHeaders(conn, headers);
        int responseCode = conn.getResponseCode();
        if (responseCode == statusCode) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                log.info("请求url:{},结果:{}", path, sb.toString());
                return sb.toString();
            }
        } else {
            Map<String, String> map = new HashMap<>();
            if (conn.getErrorStream() != null) {
                StringBuffer strBuf = new StringBuffer();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        conn.getErrorStream(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line).append("\n");
                }
                String content = strBuf.toString();
                reader.close();
                map.put("code", responseCode + "");
                map.put("message", content);
                map.put("msg", content);
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, content);
            } else {
                map.put("code", responseCode + "");
                map.put("message", "");
                map.put("msg", "");
                log.info("http失败，url为{},返回状态码为{}，返回信息为{}", path, responseCode, "");
            }
            return JsonUtils.toJson(map);
        }
    }

    /**
     * 向指定的HttpURLConnection对象添加请求头。
     *
     * @param conn    HttpURLConnection对象
     * @param headers 包含请求头信息的Map对象。如果为null，则不添加请求头。
     * @return void
     * @author aofaming
     * @date 2023/5/5 14:32
     */
    private static void addHeaders(HttpURLConnection conn, Map<String, String> headers) {
        if (headers != null) {
            for (String key : headers.keySet()) {
                conn.setRequestProperty(key, headers.get(key));
            }
        }
    }

}

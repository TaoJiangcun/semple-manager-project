package com.semple.manager.common.service;

import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: ExcelDownloadService
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/10 14:52
 * @Version: 1.0
 */
public interface ExcelDownloadService {


    /****
     * 
     * @author aofaming
     * @date 2024/5/27 18:21
       * @param list 
       * @return ResponseEntity<byte[]> 
     */
    ResponseEntity<byte[]> downloadExcel(List<Map<String, Object>> list);
}

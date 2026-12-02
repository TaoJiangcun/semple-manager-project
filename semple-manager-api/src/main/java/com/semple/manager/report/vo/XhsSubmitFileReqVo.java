package com.semple.manager.report.vo;


import lombok.Data;

import java.util.List;

@Data
public class XhsSubmitFileReqVo implements java.io.Serializable {

    /**
     * 上双月第1个月份，格式yyyy-MM
     */
    private String date1;


    /**
     * 本双月第1个月份，格式yyyy-MM
     */
    private String date2;


    /**
     * 文件列表
     */
    private List<FileRecord> fileRecordList;


    @Data
    public static class FileRecord {
        /**
         * 报表名称
         **/
        private String reportType;


        /**
         * 文件路径
         **/
        private String filePath;
    }
}

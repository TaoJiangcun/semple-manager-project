package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/5/27 17:55
 * @description: 修改日志返回
 */
@Data
public class SysModifyLogRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String userId;

    private String userName;


    /**
     * 关联id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long relationId;

    /**
     * 操作时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改列表
     */
    private List<ModifyInfo> modifyInfoList;


    /**
     * 修改信息
     */
    @Data
    public static class ModifyInfo{

        /**
         * 字段名
         */
        private String columName;

        /**
         * 修改前数据
         */
        private String before;

        /**
         * 修改后数据
         */
        private String after;

        /**
         * 消息类型 1：文本  2：图片
         */
        private Integer dataType;
    }
}

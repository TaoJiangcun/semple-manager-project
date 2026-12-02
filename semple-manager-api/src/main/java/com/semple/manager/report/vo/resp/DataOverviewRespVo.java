package com.semple.manager.report.vo.resp;


import lombok.Data;

@Data
public class DataOverviewRespVo implements java.io.Serializable{

    private Integer type;


    private String  current;


    private String before;


    private String  ratio;
}

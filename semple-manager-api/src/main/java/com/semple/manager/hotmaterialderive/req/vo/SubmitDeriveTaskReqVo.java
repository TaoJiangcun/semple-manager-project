package com.semple.manager.hotmaterialderive.req.vo;

import lombok.Data;

import java.util.List;

@Data
public class SubmitDeriveTaskReqVo implements java.io.Serializable{


    private Long id;


    private List<String>  strategies;


    private List<String> excludeStrategies;
}

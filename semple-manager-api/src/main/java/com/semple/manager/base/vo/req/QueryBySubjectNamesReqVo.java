package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.List;

@Data
public class QueryBySubjectNamesReqVo implements java.io.Serializable{


    private List<String> list;

    private String custId;
}

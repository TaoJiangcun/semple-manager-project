package com.semple.manager.base.bean.ocean;

import lombok.Data;

import java.io.Serializable;

@Data
public class TokenResult  implements Serializable {
    private  ComTokenResult data;
    private Integer code;
    private String msg;

}

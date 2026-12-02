package com.semple.manager.base.vo.resp;


import lombok.Data;

import java.io.Serializable;

@Data
public class GetPayAcctRespVo implements Serializable {

    private Long id;

    private String custId;

    private String name;

    private String businessType;
}

package com.semple.manager.base.bean.ocean;

import lombok.Data;

import java.io.Serializable;

/**
 * 收款账户对应token返回对象
 */
@Data
public class ComTokenResult implements Serializable {
    private ComToken  result;

    /*private List<Comoption> options;
    private List<NResource> i18nResources;

    private Boolean hasMore;
    private String nextPageToken;*/
}

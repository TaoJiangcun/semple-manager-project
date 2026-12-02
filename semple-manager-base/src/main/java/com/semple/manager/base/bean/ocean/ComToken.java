package com.semple.manager.base.bean.ocean;

import lombok.Data;

import java.util.List;
@Data
public class ComToken {

    private List<Comoption> options;
    private List<NResource> i18nResources;

    private Boolean hasMore;
    private String nextPageToken;

}

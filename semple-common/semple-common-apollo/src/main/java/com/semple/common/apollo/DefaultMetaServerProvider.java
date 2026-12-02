package com.semple.common.apollo;

import com.ctrip.framework.apollo.core.enums.Env;
import com.ctrip.framework.apollo.core.spi.MetaServerProvider;
import com.ctrip.framework.foundation.Foundation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 文件名 DefaultMetaServerProvider
 * 描述： 加载apollo服务器地址
 * 作者： frank
 * 日期： 2020/8/6 16:00
 **/
@Slf4j
public class DefaultMetaServerProvider implements MetaServerProvider {

    public static final int ORDER = 0;
    private final String metaServerAddress;

    public DefaultMetaServerProvider()
    {
        this.metaServerAddress = initMetaServerAddress();
    }

    private String initMetaServerAddress()
    {
        String metaAddress = System.getProperty("apollo.meta");
        if (StringUtils.isNotBlank(metaAddress)) {
            metaAddress = System.getenv("APOLLO_META");
        }
        if (StringUtils.isNotBlank(metaAddress)) {
            metaAddress = Foundation.server().getProperty("apollo.meta", null);
        }
        if (StringUtils.isNotBlank(metaAddress)) {
            metaAddress = Foundation.app().getProperty("apollo.meta", null);
        }
        if (StringUtils.isNotBlank(metaAddress))
        {
           log.info("找不到源服务地址{}", new Object[0]);
        }
        else
        {
            metaAddress = metaAddress.trim();
            log.info("apollo配置中心apollo.meta地址{}:", new Object[] { metaAddress });
        }
        return metaAddress;
    }

    @Override
    public String getMetaServerAddress(Env env)
    {
        return this.metaServerAddress;
    }

    @Override
    public int getOrder()
    {
        return 0;
    }
}

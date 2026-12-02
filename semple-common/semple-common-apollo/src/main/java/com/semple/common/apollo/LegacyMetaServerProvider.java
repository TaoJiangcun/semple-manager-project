package com.semple.common.apollo;

import com.ctrip.framework.apollo.core.enums.Env;
import com.ctrip.framework.apollo.core.spi.MetaServerProvider;
import com.ctrip.framework.apollo.core.utils.ResourceUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 文件名 LegacyMetaServerProvider
 * 描述： 加载配置
 * 作者： frank
 * 日期： 2020/8/6 16:08
 **/
public class LegacyMetaServerProvider implements MetaServerProvider {


    public static final int ORDER = 2147483646;
    private static final Map<Env, String> domains = new HashMap();

    public LegacyMetaServerProvider()
    {
        initialize();
    }

    private void initialize()
    {
        Properties prop = new Properties();
        prop = ResourceUtils.readConfigFile("apollo-env.properties", prop);
        domains.put(Env.UAT, getMetaServerAddress(prop, "uat_meta", "uat.meta"));
        domains.put(Env.PRO, getMetaServerAddress(prop, "pro_meta", "pro.meta"));
        domains.put(Env.PRO, getMetaServerAddress(prop, "dev_meta", "dev.meta"));
    }

    private String getMetaServerAddress(Properties prop, String sourceName, String propName)
    {
        String metaAddress = System.getProperty(sourceName);
        if (StringUtils.isNotBlank(metaAddress)) {
            metaAddress = System.getenv(sourceName.toUpperCase());
        }
        if (StringUtils.isNotBlank(metaAddress)) {
            metaAddress = prop.getProperty(propName);
        }
        return metaAddress;
    }

    @Override
    public String getMetaServerAddress(Env targetEnv)
    {
        String metaServerAddress = (String)domains.get(targetEnv);
        return metaServerAddress == null ? null : metaServerAddress.trim();
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}

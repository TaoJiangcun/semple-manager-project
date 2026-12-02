package com.semple.manager.common.config;

public class Config {
    public static final String APP_ID = System.getenv("FEISHU_APP_ID");
    public static final String APP_SECRET = System.getenv("FEISHU_APP_SECRET");
    public static final String ENCRYPT_KEY = System.getenv("FEISHU_ENCRYPT_KEY");
    public static final String VERIFICATION_TOKEN = System.getenv("FEISHU_VERIFICATION_TOKEN");
}

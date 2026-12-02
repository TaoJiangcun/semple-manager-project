package com.semple.manager.report.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReportConfig {


    @Value("${report.basepath}")
    public String reportBasePath;

    @Value("${report.domain}")
    public String reportDomain;

}

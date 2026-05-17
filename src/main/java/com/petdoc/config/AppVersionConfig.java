package com.petdoc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppVersionConfig {

    @Value("${app.version}")
    private String version;

    public String getVersion() {
        return version;
    }
}

package com.hackpicktable.clientpicktable.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "customizedprops")
public record CustomizedProperties(boolean forceNewName) {
}

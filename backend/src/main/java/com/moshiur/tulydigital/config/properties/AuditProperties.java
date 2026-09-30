package com.moshiur.tulydigital.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "save.audit")
public class AuditProperties {

    private boolean log = true;
}
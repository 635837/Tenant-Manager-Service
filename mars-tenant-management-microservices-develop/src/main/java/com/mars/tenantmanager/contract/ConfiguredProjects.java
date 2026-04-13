package com.mars.tenantmanager.contract;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "mars")
public class ConfiguredProjects {

	private List<String> configuredTenants;

	private Map<String, Integer> maxInactiveDaysAllowed;

}

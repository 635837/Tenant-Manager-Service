package com.mars.tenantmanager.contract;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "user-report")
public class CPUserReportProjectIdList {

	List<Long> projectId;

}

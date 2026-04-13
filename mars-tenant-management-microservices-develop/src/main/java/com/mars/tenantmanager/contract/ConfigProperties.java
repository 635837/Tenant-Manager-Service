package com.mars.tenantmanager.contract;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class ConfigProperties {

	@Value("${mars.s3.region:}")
	private String region;

	@Value("${mars.s3.external-id:}")
	private String externalId;

	@Value("${mars.s3.assumed-role:}")
	private String assumeRole;

	@Value("${mars.s3.assumed-role-session-name:}")
	private String assumeRoleSessionName;

	@Value("${mars.s3.bucket-name:}")
	private String bucket;

	@Value("${mars.s3.s3-file-path:DEV}")
	private String environment;

	@Value("${mars.s3.assumed-role-session-duration:}")
	private int assumeRoleSessionDuration;

	@Value("${taskTemplateUrl:}")
	private String taskTemplateUrl;

}

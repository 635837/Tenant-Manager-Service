package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfigProperties;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class AwsS3ServiceTest {

	@InjectMocks
	AwsS3Service awsS3Service;

	@Mock
	ConfigProperties configProperties;

	@Mock
	AWSS3ManagerService awsS3ManagerService;

	@Mock
	S3Client s3;

	private void setupConfigProperties() {

		String region = "us-west-2";
		String externalId = "testExternalId";
		String assumeRole = "arn:aws:iam::640090792064:role/max-connection-point-config-drops-access-role";
		String assumeRoleSessionName = "pcf-session";
		String bucket = "max-connection-point-config-drops";
		String environment = "DEV/";
		int assumeRoleSessionDuration = 3600;

		configProperties.setRegion(region);
		configProperties.setExternalId(externalId);
		configProperties.setAssumeRole(assumeRole);
		configProperties.setAssumeRoleSessionName(assumeRoleSessionName);
		configProperties.setBucket(bucket);
		configProperties.setEnvironment(environment);
		configProperties.setAssumeRoleSessionDuration(assumeRoleSessionDuration);
	}

	@Test
	void publishDataInS3Test() throws Exception {

		setupConfigProperties();

		when(awsS3ManagerService.awsS3ClientWithAssumedRole(configProperties.getAssumeRole(),
				configProperties.getAssumeRoleSessionName(), configProperties.getAssumeRoleSessionDuration(),
				configProperties.getRegion(), configProperties.getExternalId())).thenReturn(s3);

		File tempFile = File.createTempFile("test-file", ".txt");
		tempFile.deleteOnExit();

		// Mock S3 putObject (returns null)
		when(s3.putObject(any(PutObjectRequest.class), any(RequestBody.class))).thenReturn(null);

		awsS3Service.publishDataInS3("File Name", tempFile);

		// Verify putObject was called
		verify(s3).putObject(any(PutObjectRequest.class), any(RequestBody.class));
	}

}

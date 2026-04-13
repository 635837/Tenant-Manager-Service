package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfigProperties;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;

@Slf4j
@Configuration
@Service
@Data
@RequiredArgsConstructor
public class AwsS3Service {

	private final ConfigProperties configProperties;

	private final AWSS3ManagerService awsS3ManagerService;

	public void publishDataInS3(String fileName, File file) {

		try (S3Client s3 = awsS3ManagerService.awsS3ClientWithAssumedRole(configProperties.getAssumeRole(),
				configProperties.getAssumeRoleSessionName(), configProperties.getAssumeRoleSessionDuration(),
				configProperties.getRegion(), configProperties.getExternalId())) {

			PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(configProperties.getBucket())
					.key(fileName).build();

			s3.putObject(putObjectRequest, RequestBody.fromFile(file));
			log.info("File uploaded in s3 {}", fileName);
		}
	}

}

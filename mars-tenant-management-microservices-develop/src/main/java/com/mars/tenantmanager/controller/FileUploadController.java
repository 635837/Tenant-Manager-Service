package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ConfigDeleteVO;
import com.mars.tenantmanager.contract.ProjectNewConfigurationRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.model.v2.ProjectEntityV2;
import com.mars.tenantmanager.repository.v2.ProjectRepositoryV2;
import com.mars.tenantmanager.services.ProjectConfigUploadService;
import com.mars.tenantmanager.services.ProjectServiceImpl;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Slf4j
@RequiredArgsConstructor
public class FileUploadController {

	private final ProjectRepositoryV2 projectRepositoryV2;

	private final ProjectConfigUploadService projectConfigUploadService;

	private final ProjectServiceImpl projectServiceImpl;

	private final ObjectMapper mapper;

	@Operation(method = "POST", summary = "Get transaction id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/transactionId", produces = "application/json")
	public TransactionsResponse getProjectConfiguration(@RequestBody TransactionsRequest transactionVO,
			@RequestHeader(value = "Project-Name") String projectName) {

		return projectServiceImpl.saveTransactionDetail(transactionVO, projectName);
	}

	@PostMapping(value = "/upload", consumes = "multipart/form-data")
	public ProjectSaveResponse uploadFileHandler(@RequestParam("transactionId") String transactionId,
			@RequestParam("file") MultipartFile file, @RequestParam("projectId") Long projectId) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();

		try {

			validateFile(file, projectSaveResponse, projectId, transactionId);

		} catch (JpaSystemException e) {

			log.error("message in controller catch block {}", projectSaveResponse.getMessage());
			setResponseFailStatus(projectSaveResponse, projectSaveResponse.getMessage());

			return projectSaveResponse;

		} catch (Exception e) {

			log.error("error -> ", e);
			setResponseFailStatus(projectSaveResponse, projectSaveResponse.getMessage());

			return projectSaveResponse;

		}

		return projectSaveResponse;
	}

	private void validateFile(MultipartFile file, ProjectSaveResponse projectSaveResponse, Long projectId,
			String csrfToken) {

		Pattern p = Pattern.compile("^[A-Za-z0-9]+\\.json$");
		String statement = Optional.ofNullable(file.getOriginalFilename()).orElse("");

		/* Validate the statement to prevent access to anything but JSON files */
		if (p.matcher(statement).matches()) {

			try {

				mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				ProjectNewConfigurationRequest projectRequest = mapper.readValue(file.getBytes(),
						ProjectNewConfigurationRequest.class);
				log.info("after json parsing");
				log.info("project id = {} id = {}", projectId, projectRequest.getProjectId());

				if (projectId.equals(projectRequest.getProjectId())) {

					Optional<ProjectEntityV2> projectResult = projectRepositoryV2.findById(projectId);

					if (projectResult.isPresent()) {

						String threadName = Thread.currentThread().getName();
						Thread.currentThread().setName(csrfToken);
						long start = System.currentTimeMillis();
						projectConfigUploadService.uploadProjectConfig(projectRequest, projectSaveResponse, csrfToken);
						Thread.currentThread().setName(threadName);
						log.info("Time taken for uploadConfig to complete is {}", System.currentTimeMillis() - start);
						projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);

					} else {

						setResponseFailStatus(projectSaveResponse, TenantManagerConstants.PROJECT_DOES_NOT_EXIST);
					}

				} else {

					setResponseFailStatus(projectSaveResponse,
							TenantManagerConstants.FILE_PROJECT_ID_CHECK.concat(projectId.toString()));
				}

			} catch (Exception jse) {

				log.info("You failed to upload => {}", String.valueOf(jse));
				projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
				projectSaveResponse.setMessage(TenantManagerConstants.NOT_A_VALID_JSON);
			}

		} else {

			log.info("Invalid file name or extension");
			setResponseFailStatus(projectSaveResponse, TenantManagerConstants.FILE_EXTENSION_CHECK);
			projectSaveResponse.setMessage(TenantManagerConstants.FILE_EXTENSION_CHECK);
		}
	}

	private void setResponseFailStatus(ProjectSaveResponse projectSaveResponse, String message) {

		projectSaveResponse.setMessage(message);
		projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
	}

	@Operation(method = "POST", summary = "delete config", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/delete/config")
	public BaseResponse deleteConfig(@RequestBody ConfigDeleteVO configDeleteVO) {

		return projectConfigUploadService.deleteConfig(configDeleteVO);
	}

	@DeleteMapping(value = "/cleardata/{projectId}", produces = "application/json")
	public BaseResponse deleteConfiguration(@PathVariable("projectId") Long projectId,
			@RequestHeader Map<String, String> headers) {

		return projectServiceImpl.deleteConfig(projectId, headers.get(TenantManagerConstants.X_B3_TRACEID));
	}

}

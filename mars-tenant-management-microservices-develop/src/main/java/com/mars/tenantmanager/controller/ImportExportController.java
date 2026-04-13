package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.LinkLibraryPayloadVo;
import com.mars.tenantmanager.contract.TaskTemplateConfig;
import com.mars.tenantmanager.contract.TransactionSearchResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.model.S3ObjectSummary;
import com.mars.tenantmanager.services.ExportConfigService;
import com.mars.tenantmanager.services.ImportConfigService;
import com.mars.tenantmanager.util.UpdateUtility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/mars/tm")
@Tag(name = "Import Export controller")
@Slf4j
@RequiredArgsConstructor
public class ImportExportController {

	private final ImportConfigService importConfigService;

	private final ExportConfigService exportConfigService;

	private final UpdateUtility utility;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	@Operation(method = "POST", summary = "Export", responses = {
			@ApiResponse(responseCode = "202", description = "ACCEPTED"),
			@ApiResponse(responseCode = "500", description = "INTERNAL_SERVER_ERROR"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/export", produces = "application/json")
	public ResponseEntity<String> createCPConfigurationPatch(@RequestBody ExportConfigVO config) {

		try {

			executor.submit(() -> {

				try {

					utility.resetMultiTenantRequestContext();
					String threadName = Thread.currentThread().getName();
					setThreadName(config.getTransactionId());
					exportConfigService.exportConfiguration(config);
					setThreadName(threadName);

				} catch (Exception e) {

					log.error("Exception occurred during export", e);
				}
			});

			return new ResponseEntity<>(HttpStatus.ACCEPTED);

		} catch (Exception ex) {

			log.error(ex.getLocalizedMessage());

			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(method = "POST", summary = "Import", responses = {
			@ApiResponse(responseCode = "202", description = "ACCEPTED"),
			@ApiResponse(responseCode = "500", description = "INTERNAL_SERVER_ERROR"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@CacheEvict(cacheNames = { "businessUnits", "teams", "holidays", "businessDays", "pagesByProjectId",
			"usersByProject", "rolesByProject", "allProjects", "tmUsers",
			"userDetailsByProjectId" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	@PostMapping(value = "/import", produces = "application/json")
	public ResponseEntity<String> importCPConfigurationPatch(@RequestBody ExportConfigVO config) {

		try {

			executor.submit(() -> {

				try {

					utility.resetMultiTenantRequestContext();
					String threadName = Thread.currentThread().getName();
					setThreadName(config.getTransactionId());
					importConfigService.importConfiguration(config);
					setThreadName(threadName);

				} catch (Exception e) {

					log.error("Exception occurred during import", e);
				}
			});

			return new ResponseEntity<>(HttpStatus.ACCEPTED);

		} catch (Exception ex) {

			log.error(ex.getLocalizedMessage());

			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(method = "POST", summary = "Publish config", responses = {
			@ApiResponse(responseCode = "202", description = "ACCEPTED"),
			@ApiResponse(responseCode = "500", description = "INTERNAL_SERVER_ERROR"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/config/publish", produces = "application/json")
	public ResponseEntity<String> publishTaskTemplateConfig(@RequestBody Map<String, Object> receivedConfig) {

		try {

			log.info("receivedConfig {}", receivedConfig);

			executor.submit(() -> {

				try {

					utility.resetMultiTenantRequestContext();
					exportConfigService.processTaskTemplateConfig(receivedConfig);

				} catch (Exception e) {

					log.error("Exception occurred during processTaskTemplateConfig", e);
				}
			});

			return new ResponseEntity<>(HttpStatus.ACCEPTED);

		} catch (Exception ex) {

			log.error(ex.getLocalizedMessage());

			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(method = "GET", summary = "Get files", responses = {
			@ApiResponse(responseCode = "202", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/files/{environment}", produces = "application/json")
	public List<S3ObjectSummary> getFiles(@PathVariable("environment") String environment) {

		return exportConfigService.getFiles(environment);
	}

	@Operation(method = "POST", summary = "validate Tenant", responses = {
			@ApiResponse(responseCode = "202", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/tenant/validate", produces = "application/json")
	public TaskTemplateConfig validateTenant(@RequestBody ExportConfigVO config) {

		return importConfigService.validateTenant(config);
	}

	@Operation(method = "POST", summary = "save links", responses = {
			@ApiResponse(responseCode = "202", description = "ACCEPTED"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/import/links", produces = "application/json")
	public ResponseEntity<String> saveLinks(@RequestBody LinkLibraryPayloadVo linkLibraryPayloadVo) {

		try {

			executor.submit(() -> {

				try {

					utility.resetMultiTenantRequestContext();
					importConfigService.saveLinks(linkLibraryPayloadVo);

				} catch (Exception e) {

					log.error("Exception occurred during saveLinks", e);
				}
			});

			return new ResponseEntity<>(HttpStatus.ACCEPTED);

		} catch (Exception ex) {

			log.error(ex.getLocalizedMessage());

			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(method = "GET", summary = "Get transaction", responses = {
			@ApiResponse(responseCode = "202", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/transaction/{transactionId}", produces = "application/json")
	public TransactionsResponse getTransaction(@PathVariable("transactionId") String transactionId) {

		return exportConfigService.getTransaction(transactionId);
	}

	@Operation(method = "POST", summary = "Get sorted transactions", responses = {
			@ApiResponse(responseCode = "202", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/transactions", produces = "application/json")
	public TransactionSearchResponse sortedTransactions(@RequestBody TransactionsRequest transactionVO,
			@RequestHeader(value = "Project-Name") String projectName, Pageable pageable) {

		return exportConfigService.sortedTransactions(transactionVO, projectName, pageable);
	}

	@Operation(method = "POST", summary = "Update transaction", responses = {
			@ApiResponse(responseCode = "202", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/transaction/update", produces = "application/json")
	public ResponseEntity<String> updateTransaction(@RequestBody ExportConfigVO config) {

		HttpStatus status = HttpStatus.OK;

		try {

			importConfigService.updateTransactionStatus(config, config.getStatus(), config.getMessage());

		} catch (Exception ex) {

			status = HttpStatus.INTERNAL_SERVER_ERROR;
		}

		return new ResponseEntity<>(status);
	}

	@Operation(method = "POST", summary = "View S3 FileContent", responses = {
			@ApiResponse(responseCode = "202", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/viewS3FileContent", produces = "application/json")
	public ResponseEntity<String> viewS3Content(@RequestBody ExportConfigVO config) {

		String data;

		if (config.getFileName() != null) {

			data = importConfigService.downloadFile(config.getFileName());

		} else {

			data = "File is name not passed";
		}

		return new ResponseEntity<>(data, HttpStatus.OK);
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

	private void setThreadName(String transactionId) {

		Thread.currentThread().setName(transactionId);
	}

}

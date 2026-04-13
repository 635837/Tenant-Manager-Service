package com.mars.tenantmanager.controller.v2;

import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.services.ExportConfigService;
import com.mars.tenantmanager.services.ImportConfigService;
import com.mars.tenantmanager.util.UpdateUtility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/mars/tm/v2")
@Tag(name = "UI config Export Import controller")
@Slf4j
@RequiredArgsConstructor
public class UIExportImportV2Controller {

	private final ExportConfigService uiConfigExportServiceV2;

	private final ImportConfigService importConfigServiceV2;

	private final UpdateUtility utility;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	@Operation(method = "POST", summary = "Export", responses = {
			@ApiResponse(responseCode = "202", description = "ACCEPTED"),
			@ApiResponse(responseCode = "500", description = "INTERNAL_SERVER_ERROR"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/export", produces = "application/json")
	public ResponseEntity<String> createCPUIConfigurationPatch(@RequestBody ExportConfigVO config) {

		try {

			executor.submit(() -> {

				utility.resetMultiTenantRequestContext();
				String threadName = Thread.currentThread().getName();
				setThreadName(config.getTransactionId());
				uiConfigExportServiceV2.exportUIConfigurationTemplates(config);
				setThreadName(threadName);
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
	@PostMapping(value = "/import", produces = "application/json")
	public ResponseEntity<String> importCPUIConfigurationPatch(@RequestBody ExportConfigVO config) {

		try {

			executor.submit(() -> {

				utility.resetMultiTenantRequestContext();
				String threadName = Thread.currentThread().getName();
				setThreadName(config.getTransactionId());
				importConfigServiceV2.importUIConfigurationV2(config);
				setThreadName(threadName);
			});

			return new ResponseEntity<>(HttpStatus.ACCEPTED);

		} catch (Exception ex) {

			log.error(ex.getLocalizedMessage());

			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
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

package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.LinkLibraryPayloadVo;
import com.mars.tenantmanager.contract.TaskTemplateConfig;
import com.mars.tenantmanager.contract.TransactionSearchResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.model.S3ObjectSummary;
import com.mars.tenantmanager.services.ExportConfigService;
import com.mars.tenantmanager.services.ImportConfigService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ImportExportControllerTest {

	@InjectMocks
	ImportExportController importExportController;

	@Mock
	private ImportConfigService importConfigService;

	@Mock
	private ExportConfigService exportConfigService;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	private final ObjectMapper objectMapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(importExportController).build();
	}

	@Test
	void createCPConfigurationPatchTest() throws Exception {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);

		mockMvc.perform(post("/mars/tm/export").content(objectMapper.writeValueAsString(config))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isAccepted()).andDo(print());
	}

	@Test
	void publishTaskTemplateConfigTest() throws Exception {

		Map<String, Object> receivedConfig = new HashMap<>();
		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_MODULE);
		receivedConfig.put("json", config);

		mockMvc.perform(post("/mars/tm/config/publish").content(objectMapper.writeValueAsString(receivedConfig))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isAccepted()).andDo(print());
	}

	@Test
	void saveLinksTest() throws Exception {

		LinkLibraryPayloadVo config = new LinkLibraryPayloadVo();

		mockMvc.perform(post("/mars/tm/import/links").content(objectMapper.writeValueAsString(config))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isAccepted()).andDo(print());
	}

	@Test
	void importCPConfigurationPatchTest() throws Exception {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);

		mockMvc.perform(post("/mars/tm/import").content(objectMapper.writeValueAsString(config))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isAccepted()).andDo(print());
	}

	@Test
	void getTransactionTest() throws Exception {

		TransactionsResponse response = new TransactionsResponse();
		when(exportConfigService.getTransaction("someId")).thenReturn(response);

		mockMvc.perform(get("/mars/tm//transaction/{transactionId}", "someId")).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void getFilesTest() throws Exception {

		List<S3ObjectSummary> summary = new ArrayList<>();
		when(exportConfigService.getFiles("DEV")).thenReturn(summary);

		mockMvc.perform(get("/mars/tm//files/{environment}", "DEV")).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void validateTenantTest() throws Exception {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_MODULE);
		TaskTemplateConfig taskTemplateConfig = new TaskTemplateConfig();

		when(importConfigService.validateTenant(config)).thenReturn(taskTemplateConfig);

		mockMvc.perform(post("/mars/tm/tenant/validate").content(objectMapper.writeValueAsString(config))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void sortedTransactionsTest() {

		TransactionsRequest transactionVO = new TransactionsRequest();
		Pageable pageable = PageRequest.of(0, 2);
		TransactionSearchResponse transactionSearchResponse = new TransactionSearchResponse();
		transactionSearchResponse.setTransactions(1);
		String projectName = "BLCRM";

		when(exportConfigService.sortedTransactions(any(TransactionsRequest.class), anyString(),
				any(Pageable.class))).thenReturn(transactionSearchResponse);

		TransactionSearchResponse response = importExportController.sortedTransactions(transactionVO, projectName,
				pageable);

		assertSame(transactionSearchResponse, response);
	}

	@Test
	void updateTransactionTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setStatus("Status");
		config.setMessage("Message");
		doNothing().when(importConfigService)
				.updateTransactionStatus(Mockito.any(), Mockito.anyString(), Mockito.anyString());

		ResponseEntity<String> response = importExportController.updateTransaction(config);

		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	@Test
	void viewS3ContentTest() {

		ExportConfigVO configVO = new ExportConfigVO();
		configVO.setFileName(EXPORT_IMPORT_UI_CONFIG);

		when(importConfigService.downloadFile(Mockito.anyString())).thenReturn(EXPORT_IMPORT_UI_CONFIG);

		ResponseEntity<String> response = importExportController.viewS3Content(configVO);

		assertNotNull(response);
	}

	@Test
	void viewS3Content_withNegativeScenario_test() {

		ExportConfigVO configVO = new ExportConfigVO();
		configVO.setFileName(null);

		ResponseEntity<String> response = importExportController.viewS3Content(configVO);

		assertNotNull(response);
	}

}

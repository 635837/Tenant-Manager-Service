package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.controller.v2.UIExportImportV2Controller;
import com.mars.tenantmanager.services.ExportConfigService;
import com.mars.tenantmanager.services.ImportConfigService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ImportExportControllerV2Test {

	@InjectMocks
	UIExportImportV2Controller uiExportImportV2Controller;

	@Mock
	@SuppressWarnings("unused")
	private ExportConfigService uiConfigExportServiceV2;

	@Mock
	@SuppressWarnings("unused")
	private ImportConfigService importConfigServiceV2;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	private final ObjectMapper objectMapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(uiExportImportV2Controller).build();
	}

	@Test
	void createCPUIConfigurationPatch() throws Exception {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES);

		mockMvc.perform(post("/mars/tm/v2/export").content(objectMapper.writeValueAsString(config))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isAccepted()).andDo(print());
	}

	@Test
	void importCPConfigurationPatchTest() throws Exception {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES);

		mockMvc.perform(post("/mars/tm/v2/import").content(objectMapper.writeValueAsString(config))
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isAccepted()).andDo(print());
	}

}

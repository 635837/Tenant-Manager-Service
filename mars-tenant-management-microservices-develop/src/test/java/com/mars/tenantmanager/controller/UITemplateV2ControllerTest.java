package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.v2.UITemplateListResponse;
import com.mars.tenantmanager.contract.v2.UITemplateReqVO;
import com.mars.tenantmanager.contract.v2.UITemplateResponse;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.controller.v2.UITemplateV2Controller;
import com.mars.tenantmanager.services.v2.UITemplateServiceV2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class UITemplateV2ControllerTest {

	@InjectMocks
	private UITemplateV2Controller uiTemplateV2Controller;

	@Mock
	private UITemplateServiceV2 uiTemplateServiceV2;

	private final ObjectMapper mapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(uiTemplateV2Controller).build();
	}

	@Test
	void saveTemplate() throws Exception {

		UITemplatesVO request = new UITemplatesVO();
		UITemplateResponse response = new UITemplateResponse();

		when(uiTemplateServiceV2.saveTemplate(request)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/v2/template").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTemplatesByPageId() throws Exception {

		UITemplateListResponse response = new UITemplateListResponse();

		when(uiTemplateServiceV2.getTemplatesByPageId(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/v2/templates/{pageId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTemplatesById() throws Exception {

		UITemplateResponse response = new UITemplateResponse();

		when(uiTemplateServiceV2.getTemplateById(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/v2/template/{templateId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTemplatesByKeys() throws Exception {

		UITemplateResponse response = new UITemplateResponse();
		UITemplateReqVO request = new UITemplateReqVO();
		request.setProjectName("TestProject");
		request.setTemplateKey("TestTemplate");
		request.setPageKey("TestPage");

		when(uiTemplateServiceV2.getTemplateByKeys(request)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/v2/templateDetails").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))).andExpect(status().isOk()).andDo(print());
	}

}

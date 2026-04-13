package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.v2.UIPermissionConfigurationRequestV2;
import com.mars.tenantmanager.controller.v2.UIPermissionV2Controller;
import com.mars.tenantmanager.services.v2.UIPermissionServiceV2;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class UIPermissionV2ControllerTest {

	@InjectMocks
	private UIPermissionV2Controller uiPermissionV2Controller;

	@Mock
	private UIPermissionServiceV2 permissionV2Service;

	private final ObjectMapper mapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(uiPermissionV2Controller).build();
	}

	@Test
	void savePermission() throws Exception {

		UIPermissionConfigurationRequestV2 request = new UIPermissionConfigurationRequestV2();
		ProjectSaveResponse response = new ProjectSaveResponse();

		when(permissionV2Service.updatePermissionsV2(request, response)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/v2/project/config").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))).andExpect(status().isOk()).andDo(print());
	}

}

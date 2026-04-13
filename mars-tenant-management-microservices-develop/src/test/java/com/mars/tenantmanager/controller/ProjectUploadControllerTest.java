package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.CRMConfiguration;
import com.mars.tenantmanager.contract.ProjectDetailResponse;
import com.mars.tenantmanager.services.ProjectConfigPermissionService;
import com.mars.tenantmanager.services.ProjectServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ProjectUploadControllerTest {

	@InjectMocks
	private ProjectUploadController projectUploadController;

	@Mock
	private ProjectServices projectServices;

	@Mock
	@SuppressWarnings("unused")
	private ProjectConfigPermissionService projectConfigPermissionService;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(projectUploadController).build();
	}

	@Test
	void getProjectConfiguration() throws Exception {

		CRMConfiguration crmConfiguration = new CRMConfiguration();

		when(projectServices.fetchProjectConfigurationDetails(ArgumentMatchers.anyLong(),
				ArgumentMatchers.anyLong())).thenReturn(crmConfiguration);

		mockMvc.perform(get("/mars/tm/projectdetail/{projectId}/{projectRoleId}", 1L, 1L)).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void getProjectDetail() throws Exception {

		ProjectDetailResponse response = new ProjectDetailResponse();

		when(projectServices.getProjectById(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/projects/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

}

package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.PaginatedResponse;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.services.TenantManagerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ProjectRestControllerTest {

	@InjectMocks
	private ProjectRestController projectRestController;

	@Mock
	private TenantManagerService tenantManagerService;

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(projectRestController)
				.setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).build();
	}

	@Test
	void saveTenant() throws Exception {

		ProjectRequest tenantRequest = new ProjectRequest();

		mockMvc.perform(put("/mars/tm/project").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(tenantRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTenantId() throws Exception {

		TenantBaseResponse response = new TenantBaseResponse();

		when(tenantManagerService.getTenant(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/project/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void searchTenant() throws Exception {

		TenantBaseResponse response = new TenantBaseResponse();
		ProjectRequest searchRequest = new ProjectRequest();

		when(tenantManagerService.searchTenant(searchRequest)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/projects").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(searchRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getProjectList() throws Exception {

		ProjectBaseResponse response = new ProjectBaseResponse();

		when(tenantManagerService.getAllProjects()).thenReturn(response);

		mockMvc.perform(get("/mars/tm/allProjects")).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void autocomplete() throws Exception {

		TenantBaseResponse response = new TenantBaseResponse();
		ProjectRequest tenantRequest = new ProjectRequest();

		when(tenantManagerService.wildcardSearch(tenantRequest)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/autocomplete").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(tenantRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getProjectApprovers() throws Exception {

		TenantBaseResponse response = new TenantBaseResponse();

		when(tenantManagerService.getProjectApprovers(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/project/approver/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getProjectIdByProjectName() throws Exception {

		Map<String, String> response = new HashMap<>();

		when(tenantManagerService.getProjectIdByProjectName("name")).thenReturn(response);

		mockMvc.perform(get("/mars/tm/projectname/{projectName}", "name")).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTenantList() throws Exception {

		PaginatedResponse response = new PaginatedResponse();
		when(tenantManagerService.getTenants(ArgumentMatchers.any(Pageable.class))).thenReturn(response);

		mockMvc.perform(get("/mars/tm/projects")).andExpect(status().isOk()).andDo(print());
	}

}

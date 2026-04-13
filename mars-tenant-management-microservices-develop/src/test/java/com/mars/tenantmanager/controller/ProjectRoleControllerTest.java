package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ProjectRoleCommonResponse;
import com.mars.tenantmanager.contract.RoleResponse;
import com.mars.tenantmanager.contract.RoleVO;
import com.mars.tenantmanager.contract.UserProjectRoleRequest;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.services.ProjectRoleService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ProjectRoleControllerTest {

	@InjectMocks
	ProjectRoleController projectRoleController;

	@Mock
	private ProjectRoleService projectRoleService;

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(projectRoleController).build();
	}

	@Test
	void getProjectRoles() throws Exception {

		RoleResponse response = new RoleResponse();

		when(projectRoleService.getRoleNames(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/project/rolename/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getPageConfig() throws Exception {

		ProjectRoleCommonResponse response = new ProjectRoleCommonResponse();

		when(projectRoleService.getRoles(1L)).thenReturn(response);

		mockMvc.perform(get("/mars/tm/project/role/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getRoleList() throws Exception {

		RoleResponse response = new RoleResponse();

		when(projectRoleService.getProjectRole(1L)).thenReturn(response);

		mockMvc.perform(get("/mars/tm/getRole/{roleId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getRoleDescription() throws Exception {

		RoleVO roleRequest = new RoleVO();

		mockMvc.perform(post("/mars/tm/getRoleDescription").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(roleRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void saveRoleAssigned() throws Exception {

		UserProjectRoleRequest userProjectRoleRequest = new UserProjectRoleRequest();

		mockMvc.perform(put("/mars/tm/assignRole").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(userProjectRoleRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void removeRoleAssigned() throws Exception {

		UserProjectRoleRequest response = new UserProjectRoleRequest();
		UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();

		when(projectRoleService.removeRoleAssigned(userProjectRoleVO)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/project/role/delete").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(userProjectRoleVO))).andExpect(status().isOk()).andDo(print());
	}

}

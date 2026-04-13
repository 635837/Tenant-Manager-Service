package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectInfoResponse;
import com.mars.tenantmanager.contract.RefreshResponse;
import com.mars.tenantmanager.contract.TimeWarpOffsetResponse;
import com.mars.tenantmanager.contract.TmAccessResponse;
import com.mars.tenantmanager.contract.UserProjectRoleResponse;
import com.mars.tenantmanager.services.ProjectConfigRefreshService;
import com.mars.tenantmanager.services.ProjectServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ProjectControllerTest {

	@InjectMocks
	ProjectController projectController;

	@Mock
	private ProjectServices projectServices;

	@Mock
	private ProjectConfigRefreshService projectConfigRefreshService;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(projectController).build();
	}

	@Test
	void getProjects() throws Exception {

		ProjectBaseResponse response = new ProjectBaseResponse();
		String emailId = "email@email.com";

		when(projectServices.getProjects(emailId)).thenReturn(response);

		mockMvc.perform(get("/mars/cp/projects/{email}", emailId)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getProject() throws Exception {

		ProjectInfoResponse response = new ProjectInfoResponse();

		when(projectServices.getProjectInfoById(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/cp/project/info/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getProject_byName_test() throws Exception {

		ProjectInfoResponse response = new ProjectInfoResponse();

		when(projectServices.getProjectInfoByName(ArgumentMatchers.anyString())).thenReturn(response);

		mockMvc.perform(get("/mars/cp/projectname/info/{projectName}", "BLCRM")).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void fetchUsers() throws Exception {

		UserProjectRoleResponse response = new UserProjectRoleResponse();

		when(projectServices.fetchUsers(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(
				response);

		mockMvc.perform(get("/mars/cp/userrole/{email}/{projectId}", "email@email.com", 1L)).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void validateTmUserAccess() throws Exception {

		TmAccessResponse response = new TmAccessResponse();

		when(projectServices.validateTmUserAccess("257878", null, null, false)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/access/{maxId}", "257878")).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void refreshProjectByRoleIdTest() throws Exception {

		Long projectId = 1L;
		RefreshResponse response = new RefreshResponse();
		response.setStatus("Ok");

		when(projectConfigRefreshService.getConfigDetails(projectId)).thenReturn(response);

		mockMvc.perform(get("/mars/cp/project/refresh/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void fetchFields() throws Exception {

		String projectName = "ProjectName";
		List<Map<String, Object>> list = new ArrayList<>();

		when(projectServices.fetchAllFields(projectName)).thenReturn(list);

		mockMvc.perform(get("/mars/tm/fields/{projectName}", projectName)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void fetchFieldInfoByFieldName() throws Exception {

		List<Map<String, Object>> list = new ArrayList<>();

		when(projectServices.fetchFieldInfoByFieldName("projectName", "fieldName")).thenReturn(list);

		mockMvc.perform(get("/mars/tm/fields/{projectName}/{fieldName}", "projectName", "fieldName"))
				.andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTimeWarpOffset_success_test() throws Exception {

		TimeWarpOffsetResponse response = new TimeWarpOffsetResponse();

		when(projectServices.getTimeWarpOffset(ArgumentMatchers.anyString())).thenReturn(response);

		mockMvc.perform(get("/mars/cp/timewarp/offset").header("Project-Name", "FHK")).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void getTimeWarpOffset_projectNameMissing_test() throws Exception {

		mockMvc.perform(get("/mars/cp/timewarp/offset")).andExpect(status().isBadRequest()).andDo(print());
	}

}

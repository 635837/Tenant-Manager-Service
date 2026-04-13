package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.PermissionDescriptionResponse;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.PermissionResponse;
import com.mars.tenantmanager.contract.PermissionRoleResponse;
import com.mars.tenantmanager.services.PermissionServices;
import com.mars.tenantmanager.services.UpdatePermissionsServiceImpl;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class PermissionControllerTest {

	@InjectMocks
	private PermissionController permissionController;

	@Mock
	@SuppressWarnings("unused")
	private UpdatePermissionsServiceImpl updatePermissionsService;

	@Mock
	private PermissionServices permissionServices;

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(permissionController).build();
	}

	@Test
	void getAllPermissionsTest() {

		PermissionResponse permissionResponse = getPermissionResponse();

		Pageable pageable = PageRequest.of(0, 8);
		when(permissionServices.getPermissions(Mockito.anyLong(), Mockito.any())).thenReturn(permissionResponse);

		PermissionResponse response = permissionController.getAllPermissions(1L, pageable);

		assertSame(permissionResponse, response);
	}

	@Test
	void viewPermissionsTest() throws Exception {

		PermissionRoleResponse permissionRoleResponse = getPermissionRoleResponse();

		when(permissionServices.viewPermissions(Mockito.any(), Mockito.any())).thenReturn(permissionRoleResponse);

		mockMvc.perform(
						put("/mars/tm/project/viewPermission/{permissionGroupId}", 1L).contentType(MediaType.APPLICATION_JSON)
								.content(mapper.writeValueAsString(permissionRoleResponse))).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void savePermissionTest() throws Exception {

		PermissionRoleResponse permissionRoleResponse = getPermissionRoleResponse();
		PermissionGroupVO permissionVO = getPermissionGroupVO();

		when(permissionServices.savePermissions(Mockito.any())).thenReturn(permissionRoleResponse);

		mockMvc.perform(post("/mars/tm/project/permission").content(mapper.writeValueAsString(permissionVO))
				.contentType(MediaType.APPLICATION_JSON)).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void getPermissionNameDropdownTest() throws Exception {

		PermissionRoleResponse permissionRoleResponse = getPermissionRoleResponse();
		Map<String, String> permissionMap = new HashMap<>();
		permissionMap.put("permissionGroupName", "edit");

		when(permissionServices.getPermissionName(Mockito.any(), Mockito.any())).thenReturn(permissionRoleResponse);

		mockMvc.perform(post("/mars/tm/project/permissiongroup/{projectId}", 1L).content(
						mapper.writeValueAsString(permissionMap)).contentType(MediaType.APPLICATION_JSON)).andDo(print())
				.andExpect(status().isOk());
	}

	@Test
	void getPermissionDescriptionTest() throws Exception {

		PermissionDescriptionResponse permissionDescriptionResponse = getPermissionDescriptionResponse();
		PermissionGroupVO permissionGroupVO = getPermissionGroupVO();

		when(permissionServices.getPermissionDescription(Mockito.any(), Mockito.any())).thenReturn(
				permissionDescriptionResponse);

		mockMvc.perform(post("/mars/tm/project/getPermissionDescription/{projectId}", 1L).content(
						mapper.writeValueAsString(permissionGroupVO)).contentType(MediaType.APPLICATION_JSON)).andDo(print())
				.andExpect(status().isOk());
	}

	private PermissionDescriptionResponse getPermissionDescriptionResponse() {

		PermissionDescriptionResponse permissionDescriptionResponse = new PermissionDescriptionResponse();

		permissionDescriptionResponse.setPermDescriptionList(Arrays.asList("view", "edit"));

		return permissionDescriptionResponse;
	}

	private PermissionGroupVO getPermissionGroupVO() {

		return new PermissionGroupVO();
	}

	private PermissionRoleResponse getPermissionRoleResponse() {

		return new PermissionRoleResponse();
	}

	private PermissionResponse getPermissionResponse() {

		return new PermissionResponse();
	}

}

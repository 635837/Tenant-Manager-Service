package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.EndpointPermissionsVO;
import com.mars.tenantmanager.contract.ProjectRoleEndpointRequest;
import com.mars.tenantmanager.contract.ProjectRoleEndpointResponse;
import com.mars.tenantmanager.contract.ProjectRoleEndpointsResponse;
import com.mars.tenantmanager.services.ProjectRoleEndpointService;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.BaseResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class ProjectEndPointControllerTest {

	@InjectMocks
	ProjectRoleEndpointController projectRoleEndpointController;

	@Mock
	private ProjectRoleEndpointService projectRoleEndpointService;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	@Test
	void saveEndpointsToProjectRolesMappingTest() {

		List<EndpointPermissionsVO> request = new ArrayList<>();
		EndpointPermissionsVO endpointPermissionsVO = new EndpointPermissionsVO();
		endpointPermissionsVO.setEndpoint("endpoint");
		request.add(endpointPermissionsVO);

		BaseResponse response = new BaseResponse();
		response.setStatus("Success");
		when(projectRoleEndpointService.saveEndpointsToProjectRolesMapping(request)).thenReturn(response);

		BaseResponse response1 = projectRoleEndpointController.saveEndpointsToProjectRolesMapping(request);

		assertNotNull(response1);
	}

	@Test
	void getEndpointsByMicroserviceNameTest() {

		ProjectRoleEndpointResponse projectRoleEndpointResponse = new ProjectRoleEndpointResponse();
		projectRoleEndpointResponse.setStatus("Success");

		when(projectRoleEndpointService.getAllEndpointsByProjectRoleId(Mockito.anyLong(),
				Mockito.anyBoolean())).thenReturn(projectRoleEndpointResponse);

		ProjectRoleEndpointResponse response = projectRoleEndpointController.getEndpointsByMicroserviceName(1L);

		assertNotNull(response);
	}

	@Test
	void getActiveEndpointsForAllProjectRolesTest() {

		ProjectRoleEndpointsResponse projectRoleEndpointResponse = new ProjectRoleEndpointsResponse();
		projectRoleEndpointResponse.setStatus("Success");

		when(projectRoleEndpointService.getActiveEndpointsForAllProjectRoles()).thenReturn(projectRoleEndpointResponse);

		ProjectRoleEndpointsResponse response1 = projectRoleEndpointController.getActiveEndpointsForAllProjectRoles();

		assertNotNull(response1);

	}

	@Test
	void getEndpointsByEmailAndProjectIdTest() {

		ProjectRoleEndpointResponse projectRoleEndpointResponse = new ProjectRoleEndpointResponse();
		projectRoleEndpointResponse.setStatus("Success");

		when(projectRoleEndpointService.getAllEndpointByProjectRoleId(Mockito.anyString(),
				Mockito.anyLong())).thenReturn(projectRoleEndpointResponse);

		ProjectRoleEndpointResponse response1 = projectRoleEndpointController.getEndpointsByEmailAndProjectId(
				"prem@gmail.com", 1L);

		assertNotNull(response1);
	}

	@Test
	void saveProjectRoleEndpointsTest() {

		ProjectRoleEndpointRequest projectRoleEndpointRequest = new ProjectRoleEndpointRequest();
		projectRoleEndpointRequest.setProjectRoleId(1L);
		ProjectRoleEndpointResponse projectRoleEndpointResponse = new ProjectRoleEndpointResponse();
		projectRoleEndpointResponse.setStatus("Success");

		when(projectRoleEndpointService.saveProjectRoleEndpoints(Mockito.any())).thenReturn(
				projectRoleEndpointResponse);

		ProjectRoleEndpointResponse response1 = projectRoleEndpointController.saveProjectRoleEndpoints(
				projectRoleEndpointRequest);

		assertNotNull(response1);
	}

}

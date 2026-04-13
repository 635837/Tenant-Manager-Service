package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.EndpointPermission;
import com.mars.tenantmanager.contract.EndpointPermissionVO;
import com.mars.tenantmanager.contract.EndpointPermissionsVO;
import com.mars.tenantmanager.contract.ErrorLogVO;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectEndpointsResponse;
import com.mars.tenantmanager.contract.ProjectList;
import com.mars.tenantmanager.contract.ProjectRoleEndpointRequest;
import com.mars.tenantmanager.contract.ProjectRoleEndpointResponse;
import com.mars.tenantmanager.contract.ProjectRoleEndpointVO;
import com.mars.tenantmanager.contract.ProjectRoleEndpointsResponse;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.model.MicroServiceEndpointEntity;
import com.mars.tenantmanager.model.ProjectRoleEndpointEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.v2.ApigeeErrorLog;
import com.mars.tenantmanager.repository.MicroserviceEndpointRepository;
import com.mars.tenantmanager.repository.ProjectRoleEndpointRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.v2.ApigeeErrorLogRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class ProjectRoleEndpointServiceTest {

	@InjectMocks
	ProjectRoleEndpointService projectRoleEndpointService;

	@Spy
	@SuppressWarnings("unused")
	TMDozerMapper mapper;

	@Mock
	@SuppressWarnings("unused")
	ProjectRoleEndpointResponse endpointsResponse;

	@Mock
	MicroserviceEndpointRepository endpointRepository;

	@Mock
	private ApigeeErrorLogRepository apigeeErrorLogRepository;

	@Mock
	private ProjectRoleEndpointRepository projectRoleEndpointRepository;

	@Mock
	private ProjectRoleRepository projectRoleRepository;

	@Mock
	private UserProjectRoleRepository userProjectRoleRepository;

	@InjectMocks
	private EndpointService endpointService;

	@Mock
	@SuppressWarnings("unused")
	private ProjectIdRoleIdHeaderUtil projectIdRoleIdHeaderUtil;

	@Mock
	@SuppressWarnings("unused")
	private RestTemplate restTemplate;

	MockedStatic<DateTimeProvider> mockedApp;

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(projectRoleEndpointService, "mapper", new TMDozerMapper());
	}

	@Test
	void testGetAllEndpointsByProjectRoleIdSuccess() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointsByProjectRoleId(1L)).thenReturn(
				getProjectRoleEndpointEntities());
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		ProjectRoleEndpointResponse response = projectRoleEndpointService.getAllEndpointsByProjectRoleId(1L, false);

		assertEquals("success", response.getStatus());
		assertEquals(1, response.getEndpointsMap().size());
		assertTrue(response.getEndpointsMap().containsKey("tenant-manager"));
		assertEquals(2, response.getEndpointsMap().get("tenant-manager").size());
		assertEquals("test/test", response.getEndpointsMap().get("tenant-manager").getFirst().getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").getFirst().getAccessAllowed());
		assertEquals("test2/test2", response.getEndpointsMap().get("tenant-manager").get(1).getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").get(1).getAccessAllowed());
	}

	@Test
	void testGetAllEndpointsByProjectRoleIdFailure() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.empty());

		ProjectRoleEndpointResponse response = projectRoleEndpointService.getAllEndpointsByProjectRoleId(1L, false);

		assertEquals("Failed", response.getStatus());
		assertEquals(1, response.getValidationList().size());
		assertEquals("projectRoleId", response.getValidationList().getFirst().getFieldName());
		assertEquals("ProjectRoleId is invalid!", response.getValidationList().getFirst().getValidationErrorCode());
		assertNull(response.getEndpointsMap());
	}

	@Test
	void testGetAllEndpointsByProjectRoleIdFailure2() {

		ProjectRoleEntity entity = getProjectRoleEntity();
		entity.setEndDate(LocalDate.of(2020, 10, 10));

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(entity));

		ProjectRoleEndpointResponse response = projectRoleEndpointService.getAllEndpointsByProjectRoleId(1L, false);

		assertEquals("Failed", response.getStatus());
		assertEquals(1, response.getValidationList().size());
		assertEquals("projectRoleId", response.getValidationList().getFirst().getFieldName());
		assertEquals("ProjectRoleId is invalid!", response.getValidationList().getFirst().getValidationErrorCode());
		assertNull(response.getEndpointsMap());
	}

	@Test
	void testGetActiveEndpointsForAllProjectRolesSuccess() {

		when(projectRoleRepository.getAllProjectRoles(LocalDate.parse("2025-03-03"))).thenReturn(
				getProjectRoleEntities());
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		ProjectRoleEndpointsResponse response = projectRoleEndpointService.getActiveEndpointsForAllProjectRoles();

		assertEquals("success", response.getStatus());
	}

	@Test
	void testGetAllEndpointByProjectRoleIdSuccess() {

		when(userProjectRoleRepository.findProjectRoleIdByEmailAndProjectId("a@b.com", 1L,
				ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"))).thenReturn(null);

		ProjectRoleEndpointResponse response = projectRoleEndpointService.getAllEndpointByProjectRoleId("a@b.com", 1L);

		assertEquals("Failed", response.getStatus());
	}

	@Test
	void testSaveEndpointsToProjectRolesMappingSuccess() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(1L, 1L)).thenReturn(Optional.empty());
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		BaseResponse response = projectRoleEndpointService.saveEndpointsToProjectRolesMapping(
				getEndpointPermissionsVO());

		assertEquals("success", response.getStatus());
	}

	@Test
	void testSaveEndpointsToProjectRolesMappingSuccess2() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(1L, 1L))
				.thenReturn(Optional.of(getProjectRoleEndpointEntity()));
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		BaseResponse response = projectRoleEndpointService.saveEndpointsToProjectRolesMapping(
				getEndpointPermissionsVO());

		assertEquals("success", response.getStatus());
	}

	@Test
	void testSaveEndpointsToProjectRolesMappingFailure() {

		when(endpointRepository.getAllEndpoints()).thenReturn(null);

		BaseResponse response = projectRoleEndpointService.saveEndpointsToProjectRolesMapping(
				getEndpointPermissionsVO());

		assertEquals("fail", response.getStatus());
	}

	@Test
	void testSaveEndpointsToProjectRolesMappingFailure2() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.empty());
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		BaseResponse response = projectRoleEndpointService.saveEndpointsToProjectRolesMapping(
				getEndpointPermissionsVO());

		assertEquals("fail", response.getStatus());
	}

	@Test
	void testSaveProjectRoleEndpointsSuccess() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointsByProjectRoleId(1L)).thenReturn(
				getProjectRoleEndpointEntities());
		when(projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(1L, 1L)).thenReturn(Optional.empty());
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		ProjectRoleEndpointResponse response = projectRoleEndpointService.saveProjectRoleEndpoints(
				getProjectRoleEndpointRequest());

		assertEquals("success", response.getStatus());
		assertEquals(1, response.getEndpointsMap().size());
		assertTrue(response.getEndpointsMap().containsKey("tenant-manager"));
		assertEquals(2, response.getEndpointsMap().get("tenant-manager").size());
		assertEquals("test/test", response.getEndpointsMap().get("tenant-manager").getFirst().getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").getFirst().getAccessAllowed());
		assertEquals("test2/test2", response.getEndpointsMap().get("tenant-manager").get(1).getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").get(1).getAccessAllowed());
	}

	@Test
	void testSaveProjectRoleEndpointsSuccess2() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointsByProjectRoleId(1L)).thenReturn(
				getProjectRoleEndpointEntities());
		when(projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(1L, 1L)).thenReturn(
				Optional.of(getProjectRoleEndpointEntity()));
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		ProjectRoleEndpointResponse response = projectRoleEndpointService.saveProjectRoleEndpoints(
				getProjectRoleEndpointRequest());

		assertEquals("success", response.getStatus());
		assertEquals(1, response.getEndpointsMap().size());
		assertTrue(response.getEndpointsMap().containsKey("tenant-manager"));
		assertEquals(2, response.getEndpointsMap().get("tenant-manager").size());
		assertEquals("test/test", response.getEndpointsMap().get("tenant-manager").getFirst().getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").getFirst().getAccessAllowed());
		assertEquals("test2/test2", response.getEndpointsMap().get("tenant-manager").get(1).getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").get(1).getAccessAllowed());
	}

	@Test
	void testSaveProjectRoleEndpointsSuccess3() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointsByProjectRoleId(1L)).thenReturn(
				getProjectRoleEndpointEntities());
		when(projectRoleEndpointRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEndpointEntity()));
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		ProjectRoleEndpointRequest request = getProjectRoleEndpointRequest();
		request.getEndpoints().getFirst().setProjectRoleEndpointId(1L);
		ProjectRoleEndpointResponse response = projectRoleEndpointService.saveProjectRoleEndpoints(request);

		assertEquals("success", response.getStatus());
		assertEquals(1, response.getEndpointsMap().size());
		assertTrue(response.getEndpointsMap().containsKey("tenant-manager"));
		assertEquals(2, response.getEndpointsMap().get("tenant-manager").size());
		assertEquals("test/test", response.getEndpointsMap().get("tenant-manager").getFirst().getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").getFirst().getAccessAllowed());
		assertEquals("test2/test2", response.getEndpointsMap().get("tenant-manager").get(1).getEndpoint());
		assertEquals(true, response.getEndpointsMap().get("tenant-manager").get(1).getAccessAllowed());
	}

	@Test
	void testSaveProjectRoleEndpointsFailure() {

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.empty());

		ProjectRoleEndpointResponse response = projectRoleEndpointService.saveProjectRoleEndpoints(
				getProjectRoleEndpointRequest());

		assertEquals("Failed", response.getStatus());
		assertEquals("projectRoleId", response.getValidationList().getFirst().getFieldName());
		assertEquals("ProjectRoleId is invalid!", response.getValidationList().getFirst().getValidationErrorCode());
		assertNull(response.getEndpointsMap());
	}

	@Test
	void testSaveProjectRoleEndpointsFailure2() {

		ProjectRoleEntity entity = getProjectRoleEntity();
		entity.setEndDate(LocalDate.of(2020, 10, 10));

		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(entity));

		ProjectRoleEndpointResponse response = projectRoleEndpointService.saveProjectRoleEndpoints(
				getProjectRoleEndpointRequest());

		assertEquals("Failed", response.getStatus());
		assertEquals(1, response.getValidationList().size());
		assertEquals("projectRoleId", response.getValidationList().getFirst().getFieldName());
		assertEquals("ProjectRoleId is invalid!", response.getValidationList().getFirst().getValidationErrorCode());
		assertNull(response.getEndpointsMap());
	}

	@Test
	void saveErrorLogTest() {

		ApigeeErrorLog apigeeErrorLog = new ApigeeErrorLog();
		apigeeErrorLog.setServiceName("Test");
		apigeeErrorLog.setEndPoint("/mars/tm/test");
		apigeeErrorLog.setUserName("Test user");
		apigeeErrorLog.setIsCacheFound(false);

		ErrorLogVO errorLog = new ErrorLogVO();
		errorLog.setServiceName("Test");
		errorLog.setEndPoint("/mars/tm/test");
		errorLog.setUserName("Test user");
		errorLog.setIsCacheFound(false);

		when(apigeeErrorLogRepository.save(apigeeErrorLog)).thenReturn(apigeeErrorLog);

		BaseResponse response = endpointService.saveErrorLog(errorLog);

		assertEquals("success", response.getStatus());
	}

	private List<EndpointPermissionsVO> getEndpointPermissionsVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		EndpointPermissionsVO endpointPermissionsVO = new EndpointPermissionsVO();
		endpointPermissionsVO.setCreatedBy("testUser");
		endpointPermissionsVO.setCreatedOn(zdtNow);
		endpointPermissionsVO.setEndpointType("GET");
		endpointPermissionsVO.setEndpoint("test/test");
		endpointPermissionsVO.setDescription("test description");
		endpointPermissionsVO.setMicroserviceName("tenant-manager");
		EndpointPermissionVO permissionVO = new EndpointPermissionVO();
		permissionVO.setAccessAllowed(true);
		permissionVO.setProjectRoleId(1L);

		endpointPermissionsVO.setProjectRolePermissions(List.of(permissionVO));

		return List.of(endpointPermissionsVO);
	}

	private ProjectRoleEndpointRequest getProjectRoleEndpointRequest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		ProjectRoleEndpointRequest request = new ProjectRoleEndpointRequest();
		request.setProjectRoleId(1L);
		ProjectRoleEndpointVO projectRoleEndpointVO = new ProjectRoleEndpointVO();
		projectRoleEndpointVO.setAccessAllowed(true);
		projectRoleEndpointVO.setCreatedBy("testUser");
		projectRoleEndpointVO.setCreatedOn(zdtNow);
		projectRoleEndpointVO.setEndpointId(1L);
		List<ProjectRoleEndpointVO> projectRoleEndpointVOS = new ArrayList<>();
		projectRoleEndpointVOS.add(projectRoleEndpointVO);
		request.setEndpoints(projectRoleEndpointVOS);

		return request;
	}

	private List<ProjectRoleEntity> getProjectRoleEntities() {

		List<ProjectRoleEntity> projectRoleEntities = new ArrayList<>();
		projectRoleEntities.add(getProjectRoleEntity());

		return projectRoleEntities;
	}

	private ProjectRoleEntity getProjectRoleEntity() {

		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setRoleName("admin");

		return projectRoleEntity;
	}

	private List<ProjectRoleEndpointEntity> getProjectRoleEndpointEntities() {

		List<ProjectRoleEndpointEntity> entities = new ArrayList<>();
		entities.add(getProjectRoleEndpointEntity());
		entities.add(getProjectRoleEndpointEntity2());

		return entities;
	}

	private ProjectRoleEndpointEntity getProjectRoleEndpointEntity() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ProjectRoleEndpointEntity entity = new ProjectRoleEndpointEntity();
		entity.setProjectRoleEndpointId(1L);
		entity.setProjectRoleId(1L);
		entity.setEndpointId(1L);
		entity.setAccessAllowed(true);
		entity.setCreatedBy("testUser");
		entity.setCreatedOn(now);

		return entity;
	}

	private ProjectRoleEndpointEntity getProjectRoleEndpointEntity2() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ProjectRoleEndpointEntity entity = new ProjectRoleEndpointEntity();
		entity.setProjectRoleEndpointId(2L);
		entity.setProjectRoleId(1L);
		entity.setEndpointId(2L);
		entity.setAccessAllowed(true);
		entity.setCreatedBy("testUser");
		entity.setCreatedOn(now);

		return entity;
	}

	private List<MicroServiceEndpointEntity> getEndpoints() {

		List<MicroServiceEndpointEntity> endpointEntities = new ArrayList<>();
		endpointEntities.add(getMicroServiceEndpointEntity());
		endpointEntities.add(getMicroServiceEndpointEntity2());

		return endpointEntities;
	}

	private MicroServiceEndpointEntity getMicroServiceEndpointEntity() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		MicroServiceEndpointEntity endpointEntity = new MicroServiceEndpointEntity();
		endpointEntity.setEndpointType("GET");
		endpointEntity.setEndpoint("test/test");
		endpointEntity.setDescription("test description");
		endpointEntity.setCreatedOn(now);
		endpointEntity.setCreatedBy("testUser");
		endpointEntity.setEndpointId(1L);
		endpointEntity.setMicroserviceName("tenant-manager");

		return endpointEntity;
	}

	private MicroServiceEndpointEntity getMicroServiceEndpointEntity2() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		MicroServiceEndpointEntity endpointEntity = new MicroServiceEndpointEntity();
		endpointEntity.setEndpointType("GET");
		endpointEntity.setEndpoint("test2/test2");
		endpointEntity.setDescription("test description2");
		endpointEntity.setCreatedOn(now);
		endpointEntity.setCreatedBy("testUser");
		endpointEntity.setEndpointId(2L);
		endpointEntity.setMicroserviceName("tenant-manager");

		return endpointEntity;
	}

	@Test
	void getActiveEndpointsForAllAccessibleProjectsTest() {

		ProjectBaseResponse projectBaseResponse = new ProjectBaseResponse();
		List<ProjectList> projectLists = new ArrayList<>();
		ProjectList projectList = new ProjectList();
		projectList.setProjectId(1L);
		projectList.setProjectName("ProjectName");
		UserInfo userInfo = new UserInfo();
		userInfo.setProjectId(1L);
		userInfo.setProjectName("ProjectName");
		projectList.setUserInfo(userInfo);
		projectLists.add(projectList);
		projectBaseResponse.setListProjects(projectLists);

		when(userProjectRoleRepository.findProjectRoleIdByEmailAndProjectId("soumyammetagudli@maximus.com", 1L,
				ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"))).thenReturn(1L);
		when(projectRoleRepository.findById(1L)).thenReturn(Optional.of(getProjectRoleEntity()));
		when(projectRoleEndpointRepository.getEndpointsByProjectRoleId(1L)).thenReturn(
				getProjectRoleEndpointEntities());
		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		ProjectEndpointsResponse response = projectRoleEndpointService.getActiveEndpointsForAllAccessibleProjects(
				projectBaseResponse, "soumyammetagudli@maximus.com");

		assertEquals("success", response.getStatus());
		assertEquals(1, response.getProjectEndpoints().size());
		assertEquals(1L, response.getProjectEndpoints().getFirst().getProjectId());
		assertEquals("ProjectName", response.getProjectEndpoints().getFirst().getProjectName());
		assertEquals(1L, response.getProjectEndpoints().getFirst().getProjectRoleId());
		assertEquals(1, response.getProjectEndpoints().getFirst().getEndpointsMap().size());
	}

	@Test
	void getActiveEndpointsForAllAccessibleProjectsElseTest() {

		ProjectBaseResponse projectBaseResponse = new ProjectBaseResponse();
		List<ProjectList> projectLists = new ArrayList<>();
		ProjectList projectList = new ProjectList();
		projectList.setProjectName("ProjectName");
		UserInfo userInfo = new UserInfo();
		userInfo.setProjectName("ProjectName");
		projectList.setUserInfo(userInfo);
		projectLists.add(projectList);
		projectBaseResponse.setListProjects(projectLists);

		when(userProjectRoleRepository.findProjectRoleIdByEmailAndProjectId("soumyammetagudli@maximus.com", null,
				ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"))).thenReturn(null);

		ProjectEndpointsResponse response = projectRoleEndpointService.getActiveEndpointsForAllAccessibleProjects(
				projectBaseResponse, "soumyammetagudli@maximus.com");

		assertEquals("success", response.getStatus());
		assertEquals(0, response.getProjectEndpoints().size());
	}

	@Test
	void hasAccessToEndpoint_shouldReturnSuccessAndNotSaveIfAlreadyAllowed() {

		EndpointPermission endpointPermission = new EndpointPermission();
		endpointPermission.setEndpoint("test/test");
		endpointPermission.setEndpointType("GET");
		endpointPermission.setRoleId(1L);
		endpointPermission.setMicroserviceName("tenant-manager");

		when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());
		ProjectRoleEndpointEntity entity = getProjectRoleEndpointEntity();
		entity.setAccessAllowed(true); // Simulate already allowed
		when(projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(1L, 1L)).thenReturn(Optional.of(entity));

		BaseResponse response = projectRoleEndpointService.hasAccessToEndpoint(endpointPermission);

		assertEquals("success", response.getStatus());
		Mockito.verify(projectRoleEndpointRepository, Mockito.never()).save(Mockito.any());
	}

}

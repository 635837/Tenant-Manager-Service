package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitConfigVO;
import com.mars.tenantmanager.contract.ConfigProperties;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.HolidayVO;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.ProjectResponse;
import com.mars.tenantmanager.contract.ProjectRoleVO;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.TaskTypeResponse;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.TransactionSearchResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.HolidaysEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.repository.BusinessDaysRepository;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.FieldRepository;
import com.mars.tenantmanager.repository.GridRepository;
import com.mars.tenantmanager.repository.PageRepository;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectHolidaysRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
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
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.paginators.ListObjectsV2Iterable;

import java.time.ZonedDateTime;
import java.util.*;

import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test2", "mars.s3.s3-file-path=DEV" })
class ExportConfigServiceTests {

	@Mock
	ConfigProperties configProperties;

	@Mock
	AWSS3ManagerService awsS3ManagerService;

	@Mock
	@SuppressWarnings("unused")
	PageRepository pageRepository;

	@Mock
	@SuppressWarnings("unused")
	SectionRepository sectionRepository;

	@Mock
	@SuppressWarnings("unused")
	FieldRepository fieldRepository;

	@Mock
	@SuppressWarnings("unused")
	GridRepository gridRepository;

	@Mock
	ProjectRoleRepository projectRoleRepository;

	@Mock
	PermissionRepository permissionRepository;

	@Mock
	@SuppressWarnings("unused")
	UiPermissionRepository uiPermissionRepository;

	@Mock
	BusinessUnitRepository businessUnitRepository;

	@Mock
	ProjectHolidaysRepository projectHolidaysRepository;

	@Mock
	BusinessDaysRepository businessDaysRepository;

	@Mock
	TenantManagerService tenantManagerService;

	@Mock
	TeamRepository teamRepository;

	@Mock
	ProjectRepository projectRepository;

	TMDozerMapper mapper;

	@Mock
	@SuppressWarnings("unused")
	RestTemplate restTemplate;

	@Mock
	TransactionsRepository transactionsRepository;

	// TM enhancement dependencies
	@Mock
	@SuppressWarnings("unused")
	PageRepositoryV2 pageRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	UITemplatesRepositoryV2 templatesRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	UIGridsRepositoryV2 uiGridsRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	MockedStatic<DateTimeProvider> mockedApp;

	@Spy
	@InjectMocks
	ExportConfigService exportConfigService;

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void setUp() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		mapper = new TMDozerMapper();
		ReflectionTestUtils.setField(exportConfigService, "mapper", mapper);

		ReflectionTestUtils.setField(configProperties, "environment", "DEV/");
		ReflectionTestUtils.setField(configProperties, "externalId", "testExternalIds");
		ReflectionTestUtils.setField(configProperties, "region", "us-west-2");
		ReflectionTestUtils.setField(configProperties, "assumeRole",
				"arn:aws:iam::640090792064:role/max-connection-point-config-drops-access-role");
		ReflectionTestUtils.setField(configProperties, "assumeRoleSessionName", "pcf-session");
		ReflectionTestUtils.setField(configProperties, "bucket", "max-connection-point-config-drops");
		ReflectionTestUtils.setField(configProperties, "assumeRoleSessionDuration", 3600);
		ReflectionTestUtils.setField(configProperties, "taskTemplateUrl",
				"https://max-nonprod-dev.apigee.pcf-maximus.com/mars-task-template-microservices/");
	}

	@Test
	void exportConfiguration_createCPProjectConfigurationPatch_successTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);

		Map<String, Object> generatedConfig = new HashMap<>();

		doReturn(generatedConfig).when(exportConfigService).createCPProjectConfigurationPatch(any());

		exportConfigService.exportConfiguration(config);

		verify(exportConfigService).publishConfig(any(), any());
	}

	@Test
	void exportConfiguration_createCPUIConfigurationPatch_successTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG);

		Map<String, Object> generatedConfig = new HashMap<>();

		doReturn(generatedConfig).when(exportConfigService).createCPUIConfigurationPatch(any());

		exportConfigService.exportConfiguration(config);

		verify(exportConfigService).publishConfig(any(), any());
	}

	@Test
	void createCPProjectConfigurationPatch_successTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);

		Map<String, Object> expectedProjectConfig = new HashMap<>();
		expectedProjectConfig.put("project", null);
		expectedProjectConfig.put("businessUnits", null);
		expectedProjectConfig.put("roles", null);
		expectedProjectConfig.put("permissions", null);
		expectedProjectConfig.put("holidays", null);
		expectedProjectConfig.put("businessDays", null);

		doReturn(null).when(exportConfigService).createProjectConfig(any());
		doReturn(null).when(exportConfigService).getBusinessUnitsAndTeamsConfigurationPatch(any());
		doReturn(new HashMap<>()).when(exportConfigService).getCPRolesAndPermissionsConfigurationPatch(any());
		doReturn(new HashMap<>()).when(exportConfigService).getCPHolidaysAndBusinessDaysConfigurationPatch(any());

		Map<String, Object> actualProjectConfig = exportConfigService.createCPProjectConfigurationPatch(config);

		assertEquals(expectedProjectConfig, actualProjectConfig);
	}

	@Test
	void createProjectConfig_exportImportUIConfigTemplates_successTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(EXPORT_IMPORT_UI_CONFIG_TEMPLATES);
		config.setProjectId(1L);

		ProjectStandaloneResponse expectedProject = new ProjectStandaloneResponse();
		expectedProject.setProjectName("test");

		when(tenantManagerService.getTenant(anyLong())).thenReturn(getTenantBaseResponse());

		ProjectStandaloneResponse actualResponse = exportConfigService.createProjectConfig(config);

		assertEquals(expectedProject, actualResponse);
	}

	@Test
	void getBusinessUnitsAndTeamsConfigurationPatch_successTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);
		config.setProjectId(1L);

		BusinessUnitConfigVO businessUnitConfigVO = getBusinessUnitConfigVO();

		when(businessUnitRepository.fetchByProject(anyLong())).thenReturn(getBusinessUnitEntities());
		doReturn(getTaskTypeResponse()).when(exportConfigService).getTaskTypes(anyLong());
		when(teamRepository.fetchByBusinessUnitId(anyLong())).thenReturn(getTeamEntities());

		List<BusinessUnitConfigVO> actualResponse = exportConfigService.getBusinessUnitsAndTeamsConfigurationPatch(
				config);

		assertEquals(List.of(businessUnitConfigVO), actualResponse);
	}

	private static BusinessUnitConfigVO getBusinessUnitConfigVO() {

		Map<String, String> taskType = new HashMap<>();
		taskType.put("taskTypeName", "name");
		taskType.put("taskTypeDesc", "desc");
		List<Map<String, String>> taskTypes = List.of(taskType);

		TeamVO teamVO = new TeamVO();
		teamVO.setTeamName("test");
		List<TeamVO> teams = List.of(teamVO);

		BusinessUnitConfigVO businessUnitConfigVO = new BusinessUnitConfigVO();
		businessUnitConfigVO.setTaskTypes(taskTypes);
		businessUnitConfigVO.setTeams(teams);
		businessUnitConfigVO.setBusinessUnitName("test");
		return businessUnitConfigVO;
	}

	@Test
	void getCPRolesAndPermissionsConfigurationPatch_successTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);
		config.setProjectId(1L);

		ProjectRoleVO projectRoleVO = new ProjectRoleVO();
		projectRoleVO.setRoleName("Role");

		PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
		permissionGroupVO.setPermissionGroupName("test");

		Map<String, Object> expectedResponse = new HashMap<>();
		expectedResponse.put("roles", List.of(projectRoleVO));
		expectedResponse.put("permissions", List.of(permissionGroupVO));

		when(projectRoleRepository.findByProjectIds(anyLong())).thenReturn(getProjectRoleEntities());
		when(permissionRepository.getPermissionsByProjectRoleId(anyLong())).thenReturn(getPermissionGroupEntities());

		Map<String, Object> actualResponse = exportConfigService.getCPRolesAndPermissionsConfigurationPatch(config);

		assertEquals(expectedResponse, actualResponse);
	}

	@Test
	void getCPHolidaysAndBusinessDaysConfigurationPatch_successTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);
		config.setProjectId(1L);

		HolidayVO holidayVO = new HolidayVO();
		holidayVO.setHolidayName("test");

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		businessDaysVO.setBusinessDayName("test");

		Map<String, Object> expectedResponse = new HashMap<>();
		expectedResponse.put("holidays", List.of(holidayVO));
		expectedResponse.put("businessDays", List.of(businessDaysVO));

		when(projectHolidaysRepository.fetchByProject(anyLong())).thenReturn(getHolidayEntities());
		when(businessDaysRepository.findByProjectId(anyLong())).thenReturn(getBusinessDaysEntities());

		Map<String, Object> actualResponse = exportConfigService.getCPHolidaysAndBusinessDaysConfigurationPatch(config);

		assertEquals(expectedResponse, actualResponse);
	}

	@Test
	void processTaskTemplateConfigScenario1Test() {

		Map<String, Object> receivedConfig = new HashMap<>();
		Map<String, Object> tempConfig = new HashMap<>();
		tempConfig.put("projectId", 1L);
		tempConfig.put("moduleName", "moduleName");
		tempConfig.put("transactionId", "tx2");
		tempConfig.put("userId", "u2");
		receivedConfig.put("config", tempConfig);
		receivedConfig.put("data", new HashMap<>());

		// Mock required dependencies
		TenantBaseResponse response = new TenantBaseResponse();
		ProjectResponse projectResponse = new ProjectResponse();
		ProjectStandaloneResponse project = new ProjectStandaloneResponse();
		project.setProjectName("test");
		project.setProvisioningStatus(new ArrayList<>());
		project.setProjectContacts(new ArrayList<>());
		projectResponse.setProjectRequest(project);
		response.setProjectResponse(projectResponse);

		when(tenantManagerService.getTenant(1L)).thenReturn(response);

		// Stub all configProperties methods used in awsS3ClientWithAssumedRole
		when(configProperties.getAssumeRole()).thenReturn("");
		when(configProperties.getAssumeRoleSessionName()).thenReturn("");
		when(configProperties.getAssumeRoleSessionDuration()).thenReturn(0);
		when(configProperties.getRegion()).thenReturn("");
		when(configProperties.getExternalId()).thenReturn("");
		when(configProperties.getBucket()).thenReturn("test-bucket");
		when(configProperties.getEnvironment()).thenReturn("DEV/");

		S3Client s3Client = mock(S3Client.class);
		when(awsS3ManagerService.awsS3ClientWithAssumedRole(anyString(), anyString(), anyInt(), anyString(),
				anyString())).thenReturn(s3Client);

		assertDoesNotThrow(() -> exportConfigService.processTaskTemplateConfig(receivedConfig));
	}

	@Test
	void getTransactionTest() {

		String id = "some-id";

		TransactionsEntity transactionEntity = new TransactionsEntity();

		Mockito.when(transactionsRepository.getTransactionDetailById(id)).thenReturn(Optional.of(transactionEntity));

		TransactionsResponse transactionsResponse = exportConfigService.getTransaction(id);

		assertEquals(TenantManagerConstants.SUCCESS, transactionsResponse.getStatus());

		when(transactionsRepository.getTransactionDetailById(id)).thenThrow(NullPointerException.class);

		TransactionsResponse transactionsResponse1 = exportConfigService.getTransaction(id);

		assertEquals(TenantManagerConstants.FAIL, transactionsResponse1.getStatus());
	}

	@Test
	void sortedTransactions_shouldReturnSuccessStatus() {
		// Arrange
		TransactionsRequest request = new TransactionsRequest();
		request.setModuleName("module");
		request.setTransactionType("type");
		String projectName = "BLCRM";
		Pageable pageable = PageRequest.of(0, 5);

		TransactionsEntity entity = new TransactionsEntity();
		List<TransactionsEntity> entityList = List.of(entity);

		when(projectRepository.fetchIdByProjectName(anyString())).thenReturn(100L);
		when(transactionsRepository.getDescendingTransactionsByModule(anyString(), anyString(), anyLong(),
				any(Pageable.class))).thenReturn(entityList);
		when(transactionsRepository.getAllTransactionsByModule(anyString(), anyString(), anyLong())).thenReturn(
				entityList);

		// Act
		TransactionSearchResponse response = exportConfigService.sortedTransactions(request, projectName, pageable);

		// Assert
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());

		// Scenario: moduleName is null
		request.setModuleName(null);
		when(transactionsRepository.getDescendingTransactions(anyString(), anyLong(), any(Pageable.class))).thenReturn(
				entityList);
		when(transactionsRepository.getAllTransactions(anyString(), anyLong())).thenReturn(entityList);

		TransactionSearchResponse responseNoModule = exportConfigService.sortedTransactions(request, projectName,
				pageable);
		assertEquals(TenantManagerConstants.SUCCESS, responseNoModule.getStatus());
	}

	@Test
	void processTaskTemplateConfigTest() {

		Map<String, Object> receivedConfig = new HashMap<>();
		Map<String, Object> tempConfig = new HashMap<>();
		tempConfig.put("projectId", 1L);
		tempConfig.put("moduleName", "moduleName");
		tempConfig.put("transactionId", "tx1");
		tempConfig.put("userId", "u1");
		receivedConfig.put("config", tempConfig);
		receivedConfig.put("error", "some error");

		// No exception should be thrown
		assertDoesNotThrow(() -> exportConfigService.processTaskTemplateConfig(receivedConfig));
	}

	@Test
	void processTaskTemplateConfigScenario2Test() {
		Map<String, Object> receivedConfig = new HashMap<>();
		Map<String, Object> tempConfig = new HashMap<>();
		tempConfig.put("projectId", 1L);
		tempConfig.put("moduleName", "moduleName");
		tempConfig.put("transactionId", "tx2");
		tempConfig.put("userId", "u2");
		receivedConfig.put("config", tempConfig);
		receivedConfig.put("data", new HashMap<>());

		// Mock required dependencies
		TenantBaseResponse response = new TenantBaseResponse();
		ProjectResponse projectResponse = new ProjectResponse();
		ProjectStandaloneResponse project = new ProjectStandaloneResponse();
		project.setProjectName("test");
		project.setProvisioningStatus(new ArrayList<>());
		project.setProjectContacts(new ArrayList<>());
		projectResponse.setProjectRequest(project);
		response.setProjectResponse(projectResponse);

		when(tenantManagerService.getTenant(1L)).thenReturn(response);

		// Stub configProperties to return exact values
		when(configProperties.getAssumeRole()).thenReturn("role");
		when(configProperties.getAssumeRoleSessionName()).thenReturn("session");
		when(configProperties.getAssumeRoleSessionDuration()).thenReturn(3600);
		when(configProperties.getRegion()).thenReturn("us-east-1");
		when(configProperties.getExternalId()).thenReturn("external");
		when(configProperties.getBucket()).thenReturn("bucket");
		when(configProperties.getEnvironment()).thenReturn("DEV/");

		S3Client s3Client = mock(S3Client.class);
		// Use exact values for stubbing
		when(awsS3ManagerService.awsS3ClientWithAssumedRole(
				"role", "session", 3600, "us-east-1", "external"
		)).thenReturn(s3Client);

		ListObjectsV2Iterable paginator = mock(ListObjectsV2Iterable.class);
		when(s3Client.listObjectsV2Paginator(any(ListObjectsV2Request.class))).thenReturn(paginator);

		assertDoesNotThrow(() -> exportConfigService.processTaskTemplateConfig(receivedConfig));
	}

	@Test
	void createCPConfigurationPatchRolePermissionPathTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_PROJECT);
		config.setProjectId(1L);
		config.setTransactionId("tx3");
		config.setUserId("u3");

		// Only mock what is actually used
		TenantBaseResponse response = new TenantBaseResponse();
		ProjectResponse projectResponse = new ProjectResponse();
		ProjectStandaloneResponse project = new ProjectStandaloneResponse();
		project.setProjectName("test");
		projectResponse.setProjectRequest(project);
		response.setProjectResponse(projectResponse);
		when(tenantManagerService.getTenant(anyLong())).thenReturn(response);

		assertDoesNotThrow(() -> exportConfigService.exportConfiguration(config));
	}

	@Test
	void preparePermissionTest() {

		Map<Long, String> permissionIDToNameMap = new HashMap<>();
		permissionIDToNameMap.put(1L, "testPermissionGroup");
		List<UiPermissionsVO> permissionsVOS = new ArrayList<>();

		exportConfigService.preparePermission(getUiPermissionsEntity(1L), permissionIDToNameMap, permissionsVOS);

		assertEquals(1, permissionsVOS.size());
	}

	@Test
	void preparePermissionIgnoreTest() {

		Map<Long, String> permissionIDToNameMap = new HashMap<>();
		permissionIDToNameMap.put(1L, "testPermissionGroup");
		List<UiPermissionsVO> permissionsVOS = new ArrayList<>();

		exportConfigService.preparePermission(getUiPermissionsEntity(2L), permissionIDToNameMap, permissionsVOS);

		assertEquals(0, permissionsVOS.size());
	}

	private UiPermissionsEntity getUiPermissionsEntity(Long permissionsGroupId) {

		UiPermissionsEntity uiPermissionsEntity = new UiPermissionsEntity();
		uiPermissionsEntity.setUiPermissionId(1L);
		uiPermissionsEntity.setRead(Boolean.TRUE);
		uiPermissionsEntity.setNoPermission(Boolean.FALSE);
		uiPermissionsEntity.setWrite(Boolean.FALSE);
		uiPermissionsEntity.setPermissionGroupId(permissionsGroupId);
		return uiPermissionsEntity;
	}

	private TenantBaseResponse getTenantBaseResponse() {

		ProjectStandaloneResponse project = new ProjectStandaloneResponse();
		project.setProjectName("test");
		project.setProjectId(1L);

		ProjectStatusEntity status = new ProjectStatusEntity();
		status.setProjectId(1L);
		status.setProjectStatusId(1L);
		project.setProvisioningStatus(List.of(status));

		ProjectContactEntity projectContactEntity = new ProjectContactEntity();
		projectContactEntity.setProjectContactId(1L);
		projectContactEntity.setProjectId(1L);
		project.setProjectContacts(List.of(projectContactEntity));

		ProjectResponse projectResponse = new ProjectResponse();
		projectResponse.setProjectRequest(project);

		TenantBaseResponse response = new TenantBaseResponse();
		response.setProjectResponse(projectResponse);

		return response;
	}

	private List<BusinessUnitEntity> getBusinessUnitEntities() {

		// Business units and teams
		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setProjectId(1L);
		businessUnitEntity.setBusinessUnitName("test");
		businessUnitEntity.setBusinessUnitId(1L);

		return List.of(businessUnitEntity);
	}

	private List<TeamEntity> getTeamEntities() {

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setProjectId(1L);
		teamEntity.setTeamId(1L);
		teamEntity.setBusinessUnitId(1L);
		teamEntity.setTeamName("test");

		return List.of(teamEntity);
	}

	private TaskTypeResponse getTaskTypeResponse() {

		Map<String, Object> taskType = new HashMap<>();
		taskType.put("taskTypeName", "name");
		taskType.put("taskTypeDesc", "desc");

		List<Map<String, Object>> taskTypeList = List.of(taskType);

		TaskTypeResponse taskTypeResponse = new TaskTypeResponse();
		taskTypeResponse.setTaskTypeList(taskTypeList);

		return taskTypeResponse;
	}

	private List<ProjectRoleEntity> getProjectRoleEntities() {

		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("Role");

		return List.of(projectRoleEntity);
	}

	private List<PermissionGroupEntity> getPermissionGroupEntities() {

		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupId(1L);
		permissionGroupEntity.setPermissionGroupName("test");
		permissionGroupEntity.setPermissions(null);

		return List.of(permissionGroupEntity);
	}

	private List<HolidaysEntity> getHolidayEntities() {

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setProjectId(1L);
		holidaysEntity.setHolidayId(1L);
		holidaysEntity.setHolidayName("test");
		holidaysEntity.setHolidayHistories(null);

		return List.of(holidaysEntity);
	}

	private List<BusinessDaysEntity> getBusinessDaysEntities() {

		BusinessDaysEntity businessDaysEntity = new BusinessDaysEntity();
		businessDaysEntity.setBusinessDayName("test");
		businessDaysEntity.setProjectId(1L);
		businessDaysEntity.setBusinessDaysId(1L);

		return List.of(businessDaysEntity);
	}

}

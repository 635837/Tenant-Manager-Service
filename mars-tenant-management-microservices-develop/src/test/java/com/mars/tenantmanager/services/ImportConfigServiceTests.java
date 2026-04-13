package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitConfigVO;
import com.mars.tenantmanager.contract.ConfigProperties;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.HolidayVO;
import com.mars.tenantmanager.contract.LinkLibraryPayloadVo;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.ProjectConfig;
import com.mars.tenantmanager.contract.ProjectRoleVO;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.TaskTemplateConfig;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.v2.ProjectConfigV2;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.HolidaysEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.repository.BusinessDaysRepository;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.ExternalLinksRepository;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectContactEntityRepository;
import com.mars.tenantmanager.repository.ProjectHolidaysRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.ProjectStatusRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import com.maximus.mars.link.management.model.ExternalLinksEntity;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test2", "mars.s3.s3-file-path=DEV" })
class ImportConfigServiceTests {

	@Mock
	ConfigProperties configProperties;

	@Mock
	AWSS3ManagerService awsS3ManagerService;

	@Spy
	@SuppressWarnings("unused")
	TMDozerMapper mapper;

	@Mock
	ProjectRepository projectRepository;

	@Mock
	ProjectStatusRepository projectStatusRepository;

	@Mock
	ProjectContactEntityRepository projectContactEntityRepository;

	@Mock
	ProjectRoleRepository projectRoleRepository;

	@Mock
	PermissionRepository permissionRepository;

	@Mock
	ProjectHolidaysRepository holidaysRepository;

	@Mock
	BusinessUnitRepository businessUnitRepository;

	@Mock
	TeamRepository teamRepository;

	@Mock
	ExternalLinksRepository externalLinksRepository;

	@Mock
	BusinessDaysRepository businessDaysRepository;

	@Mock
	TransactionsRepository transactionsRepository;

	@Mock
	ImportUIConfigService importUIConfigService;

	@Spy
	@InjectMocks
	ImportConfigService importConfigService;

	static final String IMPORT = "IMPORT";

	static final String TRANSACTION_ID = "TRANSACTION_ID";

	static final String CONFIG_FILE = "DEV/project178-1-project-dev-11252020-v1.json";

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void setUp() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(importConfigService, "mapper", new TMDozerMapper());
		ReflectionTestUtils.setField(configProperties, "environment", "DEV/");
		ReflectionTestUtils.setField(configProperties, "externalId", "randomId");
		ReflectionTestUtils.setField(configProperties, "region", "us-west-2");
		ReflectionTestUtils.setField(configProperties, "assumeRole",
				"arn:aws:iam::640090792064:role/max-connection-point-config-drops-access-role");
		ReflectionTestUtils.setField(configProperties, "assumeRoleSessionName", "pcf-session");
		ReflectionTestUtils.setField(configProperties, "bucket", "max-connection-point-config-drops");
		ReflectionTestUtils.setField(configProperties, "assumeRoleSessionDuration", 3600);
		ReflectionTestUtils.setField(configProperties, "taskTemplateUrl",
				"https://max-nonprod-dev.apigee.pcf-maximus.com/mars-task-template-microservices/");
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void importConfiguration_exportImportUIConfig_successTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG);

		ProjectConfig projectConfig = new ProjectConfig();
		ObjectMapper objectMapper = new ObjectMapper();
		String content = objectMapper.writeValueAsString(projectConfig);

		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();

		doReturn(content).when(importConfigService).downloadFile(anyString());
		doReturn(projectStandaloneResponse).when(importConfigService).validateProjectInformation(any(), any());

		importConfigService.importConfiguration(config);

		verify(importUIConfigService).importUIConfig(any(), eq(config));
		verify(importConfigService).updateTransactionStatus(eq(config), anyString(), anyString());
	}

	@Test
	void importConfiguration_initiateDateImport_successTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");

		ProjectConfig projectConfig = new ProjectConfig();
		projectConfig.setProject(new ProjectStandaloneResponse());
		ObjectMapper objectMapper = new ObjectMapper();
		String content = objectMapper.writeValueAsString(projectConfig);

		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();

		doReturn(content).when(importConfigService).downloadFile(anyString());
		doReturn(projectStandaloneResponse).when(importConfigService).validateProjectInformation(any(), any());
		doNothing().when(importConfigService).importRolesInformation(any(), any());
		doNothing().when(importConfigService).importPermissionsInformation(any(), any());
		doNothing().when(importConfigService).importHolidaysInformation(any(), any());
		doNothing().when(importConfigService).importBusinessDaysInformation(any(), any());
		doNothing().when(importConfigService).importBusinessUnitAndTeamsInformation(any(), any());

		importConfigService.importConfiguration(config);

		verify(importConfigService).initiateDataImport(any(), eq(config));
		verify(importUIConfigService, never()).importUIConfig(any(), any());
		verify(importConfigService).updateTransactionStatus(eq(config), anyString(), anyString());
	}

	@Test
	void importConfiguration_initiateDateImport_operationErrorExceptionTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");

		ProjectConfig projectConfig = new ProjectConfig();
		ObjectMapper objectMapper = new ObjectMapper();
		String content = objectMapper.writeValueAsString(projectConfig);

		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();

		doReturn(content).when(importConfigService).downloadFile(anyString());
		doReturn(projectStandaloneResponse).when(importConfigService).validateProjectInformation(any(), any());

		importConfigService.importConfiguration(config);

		verify(importConfigService).initiateDataImport(any(), eq(config));
		verify(importUIConfigService, never()).importUIConfig(any(), any());
		verify(importConfigService).updateTransactionStatus(eq(config), anyString(), anyString());
	}

	@Test
	void importConfiguration_genericExceptionTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");

		importConfigService.importConfiguration(config);

		verify(importConfigService).updateTransactionStatus(eq(config), anyString(), anyString());
	}

	@Test
	void validateTenant_validTenantTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");

		ProjectConfig projectConfig = new ProjectConfig();
		projectConfig.setProject(new ProjectStandaloneResponse());
		ObjectMapper objectMapper = new ObjectMapper();
		String content = objectMapper.writeValueAsString(projectConfig);

		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();

		doReturn(content).when(importConfigService).downloadFile(anyString());
		doReturn(projectStandaloneResponse).when(importConfigService).validateProjectInformation(any(), any());

		TaskTemplateConfig actualResponse = importConfigService.validateTenant(config);

		assertTrue(actualResponse.getStatus());
		assertEquals(content, actualResponse.getContent());
		assertNull(actualResponse.getErrorMessage());
	}

	@Test
	void validateTenant_invalidProjectTest() throws JsonProcessingException {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");

		ProjectConfig projectConfig = new ProjectConfig();
		projectConfig.setProject(new ProjectStandaloneResponse());
		ObjectMapper objectMapper = new ObjectMapper();
		String content = objectMapper.writeValueAsString(projectConfig);

		doReturn(content).when(importConfigService).downloadFile(anyString());
		doReturn(null).when(importConfigService).validateProjectInformation(any(), any());

		TaskTemplateConfig actualResponse = importConfigService.validateTenant(config);

		assertFalse(actualResponse.getStatus());
		assertEquals("Config not matched with your tenant", actualResponse.getErrorMessage());
	}

	@Test
	void validateTenant_exceptionTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setFileName("filename");

		TaskTemplateConfig actualResponse = importConfigService.validateTenant(config);

		assertFalse(actualResponse.getStatus());
		assertEquals("Config not matched with your tenant", actualResponse.getErrorMessage());
	}

	@Test
	void importHolidaysInformationTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);

		List<HolidayVO> holidays = new ArrayList<>();
		HolidayVO holidayVO = new HolidayVO();
		holidayVO.setHolidayName("holiday");
		holidayVO.setHolidayYear("2020");
		holidays.add(holidayVO);

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setHolidayName("holiday");
		holidaysEntity.setHolidayYear("2020");
		holidaysEntity.setHolidayId(1L);
		when(holidaysRepository.fetchByProjectIdNameYear(config.getProjectId(), holidayVO.getHolidayName(),
				holidayVO.getHolidayYear())).thenReturn(Optional.of(holidaysEntity));

		importConfigService.importHolidaysInformation(holidays, config);
		verify(holidaysRepository).saveAll(anyList());

		when(holidaysRepository.fetchByProjectIdNameYear(config.getProjectId(), holidayVO.getHolidayName(),
				holidayVO.getHolidayYear())).thenReturn(Optional.empty());

		importConfigService.importHolidaysInformation(holidays, config);
		verify(holidaysRepository, times(2)).saveAll(anyList());
	}

	@Test
	void importProjectSTest() {

		ProjectStandaloneResponse project = new ProjectStandaloneResponse();
		project.setProjectName("Project Name");
		project.setContractEndDate(LocalDate.now());
		project.setContractStartDate(LocalDate.now());
		project.setContractId("Contract");
		project.setGoLiveDate(LocalDate.now());
		project.setProgramName("Program");
		project.setTimeZone("Time zone");

		ProjectStatusEntity projectStatusEntity = new ProjectStatusEntity();
		projectStatusEntity.setProvisioningStatus("Active");
		projectStatusEntity.setEffectiveStartDate(ZonedDateTime.now());
		List<ProjectStatusEntity> status = new ArrayList<>();
		status.add(projectStatusEntity);
		project.setProvisioningStatus(status);

		ProjectContactEntity projectContactEntity = new ProjectContactEntity();
		projectContactEntity.setProjectRole("Manager");
		projectContactEntity.setContactFirstName("John");
		projectContactEntity.setContactLastName("Doe");
		projectContactEntity.setContactPhoneNumber("1234567890");
		projectContactEntity.setContactEmail("John@gmail.com");
		List<ProjectContactEntity> contacts = new ArrayList<>();
		contacts.add(projectContactEntity);
		project.setProjectContacts(contacts);

		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setProjectName("Project Name");
		projectEntity.setContractEndDate(LocalDate.now());
		projectEntity.setContractStartDate(LocalDate.now());
		projectEntity.setContractId("Contract");
		projectEntity.setGoLiveDate(LocalDate.now());
		projectEntity.setProgramName("Program");
		projectEntity.setTimeZone("Time zone");

		when(projectContactEntityRepository.findByProjectIdAndEmail(projectEntity.getProjectId(),
				projectContactEntity.getContactEmail())).thenReturn(Optional.of(projectContactEntity));
		when(projectStatusRepository.getByProjectId(projectEntity.getProjectId())).thenReturn(Optional.of(projectStatusEntity));
		when(projectRepository.findByProjectName(project.getProjectName())).thenReturn(Optional.of(projectEntity));

		importConfigService.importProjectInformation(project);
		verify(projectRepository).save(any(ProjectEntity.class));
	}

	@Test
	void importRolesInformationTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);

		ProjectRoleVO projectRoleVO = new ProjectRoleVO();
		projectRoleVO.setRoleName("abc");
		projectRoleVO.setRoleDesc("desc");
		List<ProjectRoleVO> roles = List.of(projectRoleVO);
		ProjectRoleEntity roleEntity = new ProjectRoleEntity();
		roleEntity.setRoleName("abc");
		roleEntity.setRoleDesc("desc");
		roleEntity.setProjectId(1L);
		roleEntity.setProjectRoleId(1L);

		when(projectRoleRepository.findActiveRoleByProjectIdAndRoleName(eq(config.getProjectId()),
				eq(projectRoleVO.getRoleName()), any(LocalDate.class))).thenReturn(Optional.of(roleEntity));

		importConfigService.importRolesInformation(roles, config);
		verify(projectRoleRepository).saveAll(anyList());

		when(projectRoleRepository.findActiveRoleByProjectIdAndRoleName(eq(config.getProjectId()),
				eq(projectRoleVO.getRoleName()), any(LocalDate.class))).thenReturn(Optional.empty());

		importConfigService.importRolesInformation(roles, config);
		verify(projectRoleRepository, times(2)).saveAll(anyList());
	}

	@Test
	void importPermissionsInformationTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);

		PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
		permissionGroupVO.setPermissionGroupName("abc");
		permissionGroupVO.setPermissionGroupDescription("abc");
		permissionGroupVO.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionGroupVO.setProjectId(1L);

		List<PermissionGroupVO> permissions = List.of(permissionGroupVO);

		importConfigService.importPermissionsInformation(permissions, config);
		verify(permissionRepository).saveAll(anyList());
	}

	@Test
	void importPermissionsInformationScenarioTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);

		PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
		permissionGroupVO.setPermissionGroupName("abc");
		permissionGroupVO.setPermissionGroupDescription("abc");
		permissionGroupVO.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionGroupVO.setProjectId(1L);

		List<PermissionGroupVO> permissions = List.of(permissionGroupVO);

		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupName("abc");
		permissionGroupEntity.setPermissionGroupDescription("abc");
		permissionGroupEntity.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));

		List<PermissionGroupEntity> permissionGroupEntities = List.of(permissionGroupEntity);

		when(permissionRepository.findByPermissionNameAndProjectId(eq(config.getProjectId()),
				eq(permissionGroupEntity.getPermissionGroupName()))).thenReturn(permissionGroupEntities);

		importConfigService.importPermissionsInformation(permissions, config);
		verify(permissionRepository).saveAll(anyList());
	}

	@Test
	void importBusinessDaysTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);
		String name = "Business Day";

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		businessDaysVO.setBusinessDayName(name);

		List<BusinessDaysVO> businessDays = List.of(businessDaysVO);

		BusinessDaysEntity businessDaysEntity = new BusinessDaysEntity();
		businessDaysEntity.setProjectId(1L);
		businessDaysEntity.setBusinessDayName(name);

		when(businessDaysRepository.findByProjectIdAndName(config.getProjectId(), name)).thenReturn(Optional.of(businessDaysEntity));

		importConfigService.importBusinessDaysInformation(businessDays, config);
		verify(businessDaysRepository).saveAll(anyList());

		when(businessDaysRepository.findByProjectIdAndName(config.getProjectId(), name)).thenReturn(Optional.empty());

		importConfigService.importBusinessDaysInformation(businessDays, config);
		verify(businessDaysRepository, times(2)).saveAll(anyList());
	}

	@Test
	void throwExceptionOnBusinessDays() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);
		String name = "Business Day";
		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		businessDaysVO.setBusinessDayName(name);

		List<BusinessDaysVO> businessDays = List.of(businessDaysVO);

		when(businessDaysRepository.findByProjectIdAndName(config.getProjectId(), name)).thenThrow(
				new NullPointerException());

		assertThrows(OperationErrorException.class,
				() -> importConfigService.importBusinessDaysInformation(businessDays, config));
	}

	@Test
	void importBusinessUnitInformationTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);

		BusinessUnitConfigVO businessUnitConfigVO = new BusinessUnitConfigVO();
		businessUnitConfigVO.setBusinessUnitName("abc");
		businessUnitConfigVO.setDescription("desc");
		TeamVO teamVo = new TeamVO();
		teamVo.setTeamName("abc");
		teamVo.setTeamStatus("ACTIVE");
		teamVo.setDescription("description");
		teamVo.setEffectiveStartDate(LocalDate.now());
		teamVo.setEffectiveEndDate(LocalDate.now().plusDays(11));
		businessUnitConfigVO.setTeams(List.of(teamVo));
		List<BusinessUnitConfigVO> units = List.of(businessUnitConfigVO);

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setBusinessUnitId(1L);
		businessUnitEntity.setProjectId(178L);
		businessUnitEntity.setBusinessUnitName("abc");

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setBusinessUnitId(1L);
		teamEntity.setProjectId(178L);
		teamEntity.setTeamName("abc");
		teamEntity.setTeamStatus("ACTIVE");

		when(businessUnitRepository.save(any(BusinessUnitEntity.class))).thenReturn(businessUnitEntity);
		when(businessUnitRepository.fetchByProjectAndName(config.getProjectId(),
				businessUnitConfigVO.getBusinessUnitName())).thenReturn(Optional.of(businessUnitEntity));
		when(teamRepository.fetchTeamByNameAndBusinessUnit(teamVo.getTeamName(),
				businessUnitEntity.getBusinessUnitId())).thenReturn(Optional.of(teamEntity));

		importConfigService.importBusinessUnitAndTeamsInformation(units, config);
		verify(businessUnitRepository).save(any(BusinessUnitEntity.class));
		verify(teamRepository).saveAll(anyList());
	}

	@Test
	void saveLinks() {

		ExternalLinksEntity externalLinksEntity = new ExternalLinksEntity();
		externalLinksEntity.setExternalId(1L);
		externalLinksEntity.setExternalLinkId(1L);

		when(externalLinksRepository.findExternalLink(any(), any(), any(), any())).thenReturn(Optional.of(externalLinksEntity));

		LinkLibraryPayloadVo linkLibraryPayloadVo = new LinkLibraryPayloadVo();

		importConfigService.saveLinks(linkLibraryPayloadVo);
		verify(externalLinksRepository).save(any(ExternalLinksEntity.class));
	}

	@Test
	void validateProjectInformationTest() {

		ProjectConfig projectConfig = new ProjectConfig();
		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();
		projectStandaloneResponse.setProjectName("BLCRM");
		projectConfig.setProject(projectStandaloneResponse);

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);
		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setProjectName("BLCRM");

		when(projectRepository.findById(anyLong())).thenReturn(Optional.of(projectEntity));

		ProjectStandaloneResponse actualResponse = importConfigService.validateProjectInformation(projectConfig,
				config);

		assertEquals(projectStandaloneResponse, actualResponse);
	}

	@Test
	void updateTransactionStatusTest() {

		ExportConfigVO config = new ExportConfigVO();
		config.setTransactionId("1L");
		config.setUserId("1L");
		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);

		when(transactionsRepository.getTransactionDetailById(config.getTransactionId())).thenReturn(Optional.of(transactionsEntity));
		when(transactionsRepository.save(transactionsEntity)).thenReturn(transactionsEntity);

		importConfigService.updateTransactionStatus(config, "ACTIVE", "message");
		verify(transactionsRepository).save(transactionsEntity);
		assertEquals("ACTIVE", transactionsEntity.getStatus());
		assertEquals("message", transactionsEntity.getMessage());
	}

	@Test
	void validateProjectInformationV2Test() {

		ProjectConfigV2 projectConfigV2 = new ProjectConfigV2();
		ProjectStandaloneResponse projectV2 = new ProjectStandaloneResponse();
		projectV2.setProjectName("TenantManager");
		projectConfigV2.setProject(projectV2);
		ProjectEntity projectEntityV2 = new ProjectEntity();
		projectEntityV2.setProjectName("TenantManager");
		projectEntityV2.setProjectId(1L);
		ExportConfigVO configV2 = new ExportConfigVO();

		when(projectRepository.findById(any())).thenReturn(Optional.of(projectEntityV2));

		ProjectStandaloneResponse projectStandaloneResponse = importConfigService.validateProjectInformationForV2(
				projectConfigV2, configV2);

		assertNotNull(projectStandaloneResponse.getProjectName());
	}

	@Test
	void importConfigurationV2Test() {

		S3Client s3Client = mock(S3Client.class);
		byte[] fileContentBytes = getBytes();
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(fileContentBytes);

		GetObjectResponse getObjectResponse = GetObjectResponse.builder().build();
		ResponseInputStream<GetObjectResponse> responseInputStream = new ResponseInputStream<>(getObjectResponse,
				byteArrayInputStream);

		when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseInputStream);
		when(awsS3ManagerService.awsS3ClientWithAssumedRole(any(), any(), anyInt(), any(), any())).thenReturn(s3Client);

		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setProjectId(1L);
		projectEntity.setProjectName("TestProject");
		when(projectRepository.findById(1L)).thenReturn(Optional.of(projectEntity));

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);
		config.setFileName(CONFIG_FILE);
		config.setTransactionType(IMPORT);
		config.setModuleName(TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES);
		config.setTransactionId(TRANSACTION_ID);

		doNothing().when(importUIConfigService).importUIConfigTemplates(any(), eq(config));

		importConfigService.importUIConfigurationV2(config);
		verify(importUIConfigService).importUIConfigTemplates(any(), eq(config));
		verify(importConfigService).updateTransactionStatus(eq(config), anyString(), anyString());
	}

	@Test
	void downloadFile_shouldReturnFileContent() {

		String fileContent = "test content";
		byte[] bytes = fileContent.getBytes(StandardCharsets.UTF_8);
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
		GetObjectResponse getObjectResponse = GetObjectResponse.builder().build();
		ResponseInputStream<GetObjectResponse> responseInputStream = new ResponseInputStream<>(getObjectResponse,
				byteArrayInputStream);

		S3Client s3Client = mock(S3Client.class);
		when(awsS3ManagerService.awsS3ClientWithAssumedRole(any(), any(), anyInt(), any(), any())).thenReturn(s3Client);
		when(configProperties.getBucket()).thenReturn("bucket");
		when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseInputStream);

		String result = importConfigService.downloadFile("filename");
		assertEquals(fileContent, result);
	}

	private static byte[] getBytes() {

		String fileContent = "{\"project\":{\"projectId\":null,\"projectName\":\"TestProject\"},\"pageV2\":[{\"pageId\":null,\"projectId\":null,\"key\":\"PageKey\",\"name\":null,\"createdOn\":null,\"createdBy\":null,\"updatedOn\":null,\"updatedBy\":null,\"templates\":[{\"templateId\":null,\"pageId\":null,\"key\":\"TemplateKey\",\"name\":null,\"templateType\":\"TemplateTypeTest\",\"config\":null,\"createdOn\":null,\"createdBy\":null,\"updatedOn\":null,\"updatedBy\":null,\"permissions\":null,\"fields\":[{\"fieldId\":null,\"name\":\"\",\"key\":\"FieldKey\",\"fieldType\":\"FieldTypeTest\",\"templateId\":null,\"config\":null,\"createdOn\":null,\"createdBy\":null,\"updatedOn\":null,\"updatedBy\":null,\"permissions\":null}]}],\"permissions\":null}]}";
		return fileContent.getBytes(StandardCharsets.UTF_8);
	}

}

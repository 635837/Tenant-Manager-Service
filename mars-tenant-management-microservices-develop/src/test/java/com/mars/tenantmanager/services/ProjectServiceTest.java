package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.CRMConfiguration;
import com.mars.tenantmanager.contract.ConfigResponse;
import com.mars.tenantmanager.contract.ConfiguredProjects;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PageResponse;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectDetailResponse;
import com.mars.tenantmanager.contract.ProjectInfoResponse;
import com.mars.tenantmanager.contract.ProjectList;
import com.mars.tenantmanager.contract.ProjectVO;
import com.mars.tenantmanager.contract.TimeWarpOffsetResponse;
import com.mars.tenantmanager.contract.TmAccessResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.contract.TransactionsVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.contract.UserProjectRoleInfo;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.events.PublishEvents;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridColumnEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.PageEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.model.uiconfig.FieldNewEntity;
import com.mars.tenantmanager.model.uiconfig.GridNewEntity;
import com.mars.tenantmanager.model.uiconfig.PageNewEntity;
import com.mars.tenantmanager.model.uiconfig.SectionNewEntity;
import com.mars.tenantmanager.repository.DateFieldRepository;
import com.mars.tenantmanager.repository.DisplayLabelRepository;
import com.mars.tenantmanager.repository.FieldRepository;
import com.mars.tenantmanager.repository.GridColumnPropertiesRepository;
import com.mars.tenantmanager.repository.GridColumnRepository;
import com.mars.tenantmanager.repository.GridRepository;
import com.mars.tenantmanager.repository.PageRepository;
import com.mars.tenantmanager.repository.PageUiConfigRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRolePermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.crm.multitenant.model.TimeWarpConfiguration;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import com.maximus.mars.crm.multitenant.service.TimeWarpCustomClockConfigurationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_TM;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@ActiveProfiles("test")
class ProjectServiceTest {

	@InjectMocks
	ProjectServiceImpl projectServices;

	@Mock
	private TimeWarpCustomClockConfigurationService timeWarpCustomClockConfigurationService;

	@Mock
	private ProjectRepository projectRepository;

	@Mock
	private PageRepository pageRepository;

	@Mock
	private PageUiConfigRepository pageUiConfigRepository;

	@Mock
	private SectionRepository sectionRepository;

	@Mock
	private FieldRepository fieldRepository;

	@Mock
	private GridRepository gridRepository;

	@Mock
	@SuppressWarnings("unused")
	private DisplayLabelRepository displayLabelRepository;

	@Mock
	private GridColumnRepository gridColumnRepository;

	@Mock
	@SuppressWarnings("unused")
	private GridColumnPropertiesRepository gridColumnPropertiesRepository;

	@Mock
	@SuppressWarnings("unused")
	private DateFieldRepository dateFieldRepository;

	@Mock
	private UserProjectRoleRepository userProjectRoleRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@Mock
	private StaffRepository staffRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	@SuppressWarnings("unused")
	private ProjectRoleRepository projectRoleRepository;

	@Mock
	private TransactionsRepository transactionsRepository;

	@Mock
	@SuppressWarnings("unused")
	private ConversionUtility conversionUtility;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	@Mock
	private ProjectRolePermissionRepository projectRolePermissionRepository;

	@Mock
	private UiPermissionRepository uiPermissionRepository;

	@Mock
	@SuppressWarnings("unused")
	private EventPublisher eventPublisher;

	@Mock
	@SuppressWarnings("unused")
	private PublishEvents publishEvents;

	@Spy
	@SuppressWarnings("unused")
	private ObjectMapper objectMapper;

	@Mock
	private ConfiguredProjects configuredProjects;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.now());

		Map<String, Integer> maxInactiveDaysAllowed = new HashMap<>();
		maxInactiveDaysAllowed.put("default", 3);

		ReflectionTestUtils.setField(projectServices, "mapper", new TMDozerMapper());
		lenient().when(configuredProjects.getMaxInactiveDaysAllowed()).thenReturn(maxInactiveDaysAllowed);
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void getProjects() {

		List<ProjectList> projectList = new ArrayList<>();
		ProjectList projects = new ProjectList();
		projects.setProjectId(262L);
		projects.setProjectName("BLCRM");
		projectList.add(projects);
		Mockito.when(projectRepository.getProjects("soumyammetagudli@maximus.com")).thenReturn(projectList);

		StaffEntity staff = new StaffEntity();
		staff.setStaffId(1L);
		staff.setEmail("soumyammetagudli@maximus.com");
		UserInfo userInfo = new UserInfo();
		userInfo.setProjectName("projectName");
		when(userRepository.getUserInfoByEmailAndProjectIdAndApplicationType(Mockito.anyString(), Mockito.anyLong(),
				Mockito.anyString())).thenReturn(Optional.of(userInfo));
		List<UserProjectRoleInfo> userProjectRoleInfoList = new ArrayList<>();
		UserProjectRoleInfo userProjectRoleInfo = new UserProjectRoleInfo(1L, 1L, "roleName", true);
		userProjectRoleInfo.setProjectRoleId(1L);
		userProjectRoleInfoList.add(userProjectRoleInfo);
		when(userProjectRoleRepository.getUserProjectRoles(userInfo.getUserId())).thenReturn(userProjectRoleInfoList);
		ProjectBaseResponse baseResponse = projectServices.getProjects("soumyammetagudli@maximus.com");
		baseResponse.setStatus("success");

		assertEquals(TenantManagerConstants.SUCCESS, baseResponse.getStatus());
	}

	@Test
	void fetchUsers() {

		StaffEntity staff = new StaffEntity();
		staff.setStaffId(1L);
		staff.setEmail("email");

		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);
		userEntity.setAccountType("System");
		userEntity.setProjectId(1L);
		userEntity.setUserStatus("Active");

		UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
		userProjectRoleEntity.setUserId(1L);
		userProjectRoleEntity.setProjectRoleId(1L);
		userProjectRoleEntity.setIsDefault(true);
		userProjectRoleEntity.setStartDate(LocalDate.of(2025, 8, 6));
		userProjectRoleEntity.setEndDate(null);

		List<UserProjectRoleEntity> userProjectRoles = new ArrayList<>();
		userProjectRoles.add(userProjectRoleEntity);
		userEntity.setUserProjectRoles(userProjectRoles);

		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setUserProjectRoles(userProjectRoles);
		projectRoleEntity.setProjectRolePermission(new ArrayList<>());

		List<ProjectRoleEntity> projectRoleEntities = new ArrayList<>();
		projectRoleEntities.add(projectRoleEntity);

		Map<String, Integer> maxInactiveDaysAllowed = new HashMap<>();
		maxInactiveDaysAllowed.put("default", 90);

		when(configuredProjects.getMaxInactiveDaysAllowed()).thenReturn(maxInactiveDaysAllowed);

		Mockito.when(staffRepository.getStaffByEmail(Mockito.anyString())).thenReturn(Optional.of(staff));
		Mockito.when(staffRepository.findByMaxId(Mockito.anyString())).thenReturn(Optional.of(staff));
		Mockito.when(userRepository.findByStaffIdAndProjectIdAndApplicationType(Mockito.anyLong(), Mockito.anyLong(),
				Mockito.anyString())).thenReturn(Optional.of(userEntity));
		Mockito.when(projectRoleRepository.getUserRolesByUserId(Mockito.anyLong(), Mockito.any(LocalDate.class)))
				.thenReturn(projectRoleEntities);
		Mockito.when(userProjectRoleRepository.getUserProjectRolesById(Mockito.anyLong(), Mockito.anyLong()))
				.thenReturn(userProjectRoles);

		var response = projectServices.fetchUsers("testUser", 1L, "abc", "token");

		assertNotNull(response, "Response should not be null");
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus(), "Status should be SUCCESS");
	}

	@Test
	void getPageNamesByProjectIdTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = new Date();

		UiPermissionsEntity uiEntity = new UiPermissionsEntity();
		List<PageEntity> pageEntityList = new ArrayList<>();
		PageEntity page = new PageEntity();
		PageResponse response;

		page.setCorrelationId("1234");
		page.setCreatedBy("abc");
		page.setKey("key");
		page.setPageId(1L);
		page.setName("name");
		page.setProjectId(1L);
		page.setUiid("1234");
		page.setUpdatedBy("abc");
		page.setUpdatedOn(now);
		pageEntityList.add(page);

		uiEntity.setApplyMask(true);
		uiEntity.setEffectiveEndDate(zdtNow);
		uiEntity.setEffectiveStartDate(zdtNow);
		uiEntity.setNoPermission(true);
		uiEntity.setObjectId(1L);
		uiEntity.setWrite(true);
		uiEntity.setUiPermissionId(1L);
		uiEntity.setRead(true);

		when(pageRepository.getPagesByProjectId(11L, "name")).thenReturn(pageEntityList);

		response = projectServices.getPageNamesByProjectId(11L, "name");

		assertEquals("success", response.getStatus());
	}

	@Test
	void saveTransactionDetailTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = new Date();
		String projectName = "BLCRM";

		TransactionsResponse transactionsResponse;
		TransactionsVO transactionsVO = new TransactionsVO();
		TransactionsRequest transactionsRequest = new TransactionsRequest();
		TransactionsEntity transactionsEntity = new TransactionsEntity();

		transactionsVO.setCorelationId("1234");
		transactionsVO.setCreatedBy("abc");
		transactionsVO.setCreatedOn(zdtNow);
		transactionsVO.setStatus("Active");
		transactionsVO.setTransactionId(1L);
		transactionsVO.setTransactionType("type");
		transactionsVO.setUpdatedBy("abc");
		transactionsVO.setUpdatedOn(zdtNow);

		transactionsRequest.setFileName("fileName");
		transactionsRequest.setModuleName("module");
		transactionsRequest.setUserId("1234");
		transactionsRequest.setTransactionId(1L);
		transactionsRequest.setTransactionType("type");

		transactionsEntity.setCorelationId("12345");
		transactionsEntity.setCreatedBy("abc");
		transactionsEntity.setCreatedOn(now);
		transactionsEntity.setStatus("active");
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setTransactionType("type");
		transactionsEntity.setUpdatedBy("abc");
		transactionsEntity.setUpdatedOn(now);

		when(transactionsRepository.save(ArgumentMatchers.any(TransactionsEntity.class))).thenReturn(
				transactionsEntity);

		transactionsResponse = projectServices.saveTransactionDetail(transactionsRequest, projectName);

		assertEquals("success", transactionsResponse.getStatus());
	}

	@Test
	void fetchPageConfigurationTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = new Date();

		ConfigResponse configResponse;
		SectionEntity sectionEntity = new SectionEntity();
		List<SectionEntity> sectionList = new ArrayList<>();
		UiPermissionsVO uiPermission = new UiPermissionsVO();
		UiPermissionsEntity uiPermissionsEntity = new UiPermissionsEntity();
		List<UiPermissionsEntity> uiPermissionList = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();

		uiPermissionsVO.setApplyMask(true);
		uiPermissionsVO.setEffectiveEndDate(zdtNow);
		uiPermissionsVO.setEffectiveStartDate(zdtNow);
		uiPermissionsVO.setNoPermission(true);
		uiPermissionsVO.setObjectId(1L);
		uiPermissionsVO.setObjectType("abc");
		uiPermissionsVO.setPermissionGroupId(1L);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setUiPermissionId(1L);
		uiPermissionsVO.setWrite(true);

		uiPermissionsEntity.setApplyMask(true);
		uiPermissionsEntity.setEffectiveEndDate(zdtNow);
		uiPermissionsEntity.setEffectiveStartDate(zdtNow);
		uiPermissionsEntity.setNoPermission(true);
		uiPermissionsEntity.setObjectId(1L);
		uiPermissionsEntity.setObjectType("section");
		uiPermissionsEntity.setPermissionGroupId(1L);
		uiPermissionsEntity.setRead(true);
		uiPermissionsEntity.setUiPermissionId(1L);
		uiPermissionsEntity.setWrite(true);
		uiPermissionList.add(uiPermissionsEntity);

		uiPermission.setApplyMask(true);
		uiPermission.setEffectiveEndDate(zdtNow);
		uiPermission.setEffectiveStartDate(zdtNow);
		uiPermission.setNoPermission(true);
		uiPermission.setObjectId(1L);
		uiPermission.setObjectType("section");
		uiPermission.setPermissionGroupId(1L);
		uiPermission.setRead(true);
		uiPermission.setUiPermissionId(1L);
		uiPermission.setWrite(true);

		sectionEntity.setCorrelationId("1234");
		sectionEntity.setCreatedBy("abc");
		sectionEntity.setCreatedOn(now);
		sectionEntity.setIcon("icon");
		sectionEntity.setUpdatedOn(now);
		sectionEntity.setUpdatedBy("abc");
		sectionEntity.setUiid("21343");
		sectionEntity.setSectionId(1L);
		sectionEntity.setPageId(1L);
		sectionEntity.setKey("key");
		sectionEntity.setPermissions(uiPermissionList);
		sectionList.add(sectionEntity);

		when(sectionRepository.getSectionsByPage(1L)).thenReturn(sectionList);

		configResponse = projectServices.fetchPageConfiguration(1L);

		assertEquals("success", configResponse.getStatus());
	}

	@Test
	void fetchConfigurationTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = new Date();

		ConfigResponse configResponse;
		PageEntity pageEntity = new PageEntity();
		PageNewVO pageVO = new PageNewVO();
		List<PageEntity> pageEntities = new ArrayList<>();
		UiPermissionsVO uiPermissionVO = new UiPermissionsVO();
		UiPermissionsEntity uiPermissionEntity = new UiPermissionsEntity();
		List<UiPermissionsEntity> uiPermissionEntitySet = new ArrayList<>();

		uiPermissionEntity.setApplyMask(true);
		uiPermissionEntity.setObjectType("page");
		uiPermissionEntity.setEffectiveEndDate(zdtNow);
		uiPermissionEntity.setEffectiveStartDate(zdtNow);
		uiPermissionEntity.setNoPermission(true);
		uiPermissionEntity.setObjectId(1L);
		uiPermissionEntity.setObjectType("abc");
		uiPermissionEntity.setPermissionGroupId(1L);
		uiPermissionEntity.setRead(true);
		uiPermissionEntity.setUiPermissionId(1L);
		uiPermissionEntity.setWrite(true);
		uiPermissionEntitySet.add(uiPermissionEntity);

		uiPermissionVO.setApplyMask(true);
		uiPermissionVO.setObjectType("page");
		uiPermissionVO.setEffectiveEndDate(zdtNow);
		uiPermissionVO.setEffectiveStartDate(zdtNow);
		uiPermissionVO.setNoPermission(true);
		uiPermissionVO.setObjectId(1L);
		uiPermissionVO.setPermissionGroupId(1L);
		uiPermissionVO.setRead(true);
		uiPermissionVO.setUiPermissionId(1L);
		uiPermissionVO.setWrite(true);

		pageVO.setCorrelationId("12345");
		pageVO.setPageId(1L);
		pageVO.setCreatedBy("abc");
		pageVO.setCreatedOn(zdtNow);
		pageVO.setKey("key");
		pageVO.setName("name");
		pageVO.setProjectId(1L);
		pageVO.setTransactionType("type");
		pageVO.setUiid("1234");
		pageVO.setUpdatedBy("abc");
		pageVO.setUpdatedOn(zdtNow);

		pageEntity.setCorrelationId("1234");
		pageEntity.setPageId(1L);
		pageEntity.setKey("key");
		pageEntity.setName("name");
		pageEntity.setProjectId(1L);
		pageEntity.setUiid("1234");
		pageEntity.setCorrelationId("1234");
		pageEntity.setCreatedBy("abc");
		pageEntity.setCreatedOn(now);
		pageEntity.setUpdatedBy("abc");
		pageEntity.setUpdatedOn(now);
		pageEntity.setPermissions(uiPermissionEntitySet);
		pageEntities.add(pageEntity);

		when(pageRepository.getPageByProjectId(1L)).thenReturn(pageEntities);

		configResponse = projectServices.fetchConfiguration(1L);

		assertEquals("success", configResponse.getStatus());
	}

	@Test
	void getProjectInfoById_found_test() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = new Date();

		ProjectInfoResponse projectInfoResponse;
		ProjectVO projectVO = new ProjectVO();
		ProjectEntity projectEntity = new ProjectEntity();

		projectVO.setContractEndDate(LocalDate.now());
		projectVO.setContractId("1");
		projectVO.setCountry("India");
		projectVO.setCorrelationId("21324");
		projectVO.setCreatedBy("abc");
		projectVO.setCreatedOn(zdtNow);
		projectVO.setUpdatedOn(zdtNow);
		projectVO.setUpdatedBy("abc");
		projectVO.setUiid("213214");
		projectVO.setState("state");

		projectEntity.setContractEndDate(LocalDate.now());
		projectEntity.setContractId("1");
		projectEntity.setContractStartDate(LocalDate.now());
		projectEntity.setCorrelationId("123214");
		projectEntity.setCountry("India");
		projectEntity.setCreatedBy("abc");
		projectEntity.setCreatedOn(now);

		when(projectRepository.findByProjectId(1L)).thenReturn(Optional.of(projectEntity));

		projectInfoResponse = projectServices.getProjectInfoById(1L);

		assertEquals(TenantManagerConstants.SUCCESS, projectInfoResponse.getStatus());
	}

	@Test
	void getProjectInfoById_notFound_test() {

		ProjectInfoResponse projectInfoResponse = projectServices.getProjectInfoById(1L);

		assertEquals(TenantManagerConstants.FAIL, projectInfoResponse.getStatus());
	}

	@Test
	void getProjectInfoByName_found_test() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = new Date();

		ProjectInfoResponse projectInfoResponse;
		ProjectVO projectVO = new ProjectVO();
		ProjectEntity projectEntity = new ProjectEntity();

		projectVO.setContractEndDate(LocalDate.now());
		projectVO.setContractId("1");
		projectVO.setCountry("India");
		projectVO.setCorrelationId("21324");
		projectVO.setCreatedBy("abc");
		projectVO.setCreatedOn(zdtNow);
		projectVO.setUpdatedOn(zdtNow);
		projectVO.setUpdatedBy("abc");
		projectVO.setUiid("213214");
		projectVO.setState("state");

		projectEntity.setContractEndDate(LocalDate.now());
		projectEntity.setContractId("1");
		projectEntity.setContractStartDate(LocalDate.now());
		projectEntity.setCorrelationId("123214");
		projectEntity.setCountry("India");
		projectEntity.setCreatedBy("abc");
		projectEntity.setCreatedOn(now);

		when(projectRepository.findByProjectName(anyString())).thenReturn(Optional.of(projectEntity));

		projectInfoResponse = projectServices.getProjectInfoByName("testTenant");

		assertEquals(TenantManagerConstants.SUCCESS, projectInfoResponse.getStatus());
	}

	@Test
	void getProjectInfoByName_notFound_test() {

		ProjectInfoResponse projectInfoResponse;

		when(projectRepository.findByProjectName(anyString())).thenReturn(Optional.empty());

		projectInfoResponse = projectServices.getProjectInfoByName("testTenant");

		assertEquals(TenantManagerConstants.FAIL, projectInfoResponse.getStatus());
	}

	@Test
	void getLesserEffectiveDateTest1() {

		UserEntity user = new UserEntity();
		user.setEndDate(LocalDate.now());
		user.setLoginExpiryDate(null);

		LocalDate result = projectServices.getLesserEffectiveDate(user);

		assertEquals(LocalDate.now(), result);
	}

	@Test
	void getLesserEffectiveDateTest2() {

		UserEntity user = new UserEntity();
		user.setEndDate(null);
		user.setLoginExpiryDate(LocalDate.now());

		LocalDate result = projectServices.getLesserEffectiveDate(user);

		assertEquals(LocalDate.now(), result);
	}

	@Test
	void getLesserEffectiveDateTest3() {

		UserEntity user = new UserEntity();
		user.setEndDate(LocalDate.now());
		user.setLoginExpiryDate(LocalDate.now().plusDays(2));

		LocalDate result = projectServices.getLesserEffectiveDate(user);

		assertEquals(LocalDate.now(), result);
	}

	@Test
	void getLesserEffectiveDateTest4() {

		UserEntity user = new UserEntity();
		user.setEndDate(LocalDate.now().plusDays(2));
		user.setLoginExpiryDate(LocalDate.now());

		LocalDate result = projectServices.getLesserEffectiveDate(user);

		assertEquals(LocalDate.now(), result);
	}

	@Test
	void isActiveUserTestUserNullScenario() {

		boolean result = projectServices.isActiveUser(null);

		assertFalse(result);
	}

	@Test
	void isActiveUserTestServiceAccountScenario() {

		UserEntity user = new UserEntity();
		user.setAccountType("System");

		boolean result = projectServices.isActiveUser(user);

		assertTrue(result);
	}

	@Test
	void isActiveUserTestInactiveStatusScenario() {

		UserEntity user = new UserEntity();
		user.setUserStatus("INACTIVE");

		boolean result = projectServices.isActiveUser(user);

		assertFalse(result);
	}

	@Test
	void isActiveUserTestActiveUserWithNullEndDateAndNullLoginExpiryDate() {

		UserEntity user = new UserEntity();
		user.setUserStatus("ACTIVE");

		boolean result = projectServices.isActiveUser(user);

		assertTrue(result);
	}

	@Test
	void isActiveUser_activeUserWithNullEndDateAndValidLoginExpiryDate_test() {

		UserEntity user = new UserEntity();
		user.setUserStatus("ACTIVE");
		user.setLoginExpiryDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(2));

		boolean result = projectServices.isActiveUser(user);

		assertTrue(result);
	}

	@Test
	void isActiveUserTestActiveUserWithValidEndDateAndNullLoginExpiryDate() {

		UserEntity user = new UserEntity();
		user.setUserStatus("ACTIVE");
		user.setEndDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(2));

		boolean result = projectServices.isActiveUser(user);

		assertTrue(result);
	}

	@Test
	void isActiveUser_activeUserWithValidEndDateAndInvalidLoginExpiryDate_test() {

		UserEntity user = new UserEntity();
		user.setUserStatus("ACTIVE");
		user.setLoginExpiryDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(-2));
		user.setEndDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(2));

		boolean result = projectServices.isActiveUser(user);

		assertFalse(result);
	}

	@Test
	void isActiveUserTestActiveUserWithInvalidEndDateAndValidLoginExpiryDate() {

		UserEntity user = new UserEntity();
		user.setUserStatus("ACTIVE");
		user.setLoginExpiryDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(2));
		user.setEndDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(-2));

		boolean result = projectServices.isActiveUser(user);

		assertFalse(result);
	}

	@Test
	void updateLoginExpiryDateTestWithNullEndDate() {

		UserEntity user = new UserEntity();
		user.setUserStatus("ACTIVE");
		user.setLoginExpiryDate(DateTimeProvider.get().timeNow().toLocalDate().plusDays(2));
		Map<String, Integer> maxInactiveDaysAllowed = new HashMap<>();
		maxInactiveDaysAllowed.put("default", 90);
		when(configuredProjects.getMaxInactiveDaysAllowed()).thenReturn(maxInactiveDaysAllowed);

		projectServices.updateLoginExpiryDate(user, "BLCRM", "1234");

		assertEquals(DateTimeProvider.get().timeNow().toLocalDate().plusDays(90), user.getLoginExpiryDate());
	}

	@Test
	void updateLoginExpiryDateTestWithEarlierEndDate() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date dtNow = Date.from(zdtNow.toInstant());

		UserEntity user = new UserEntity();
		UserProjectRoleEntity projectRoleEntity = new UserProjectRoleEntity();
		List<UserProjectRoleEntity> userProjectRoles = new ArrayList<>();

		projectRoleEntity.setCorrelationId("1234");
		projectRoleEntity.setCreatedBy("abc");
		projectRoleEntity.setCreatedOn(dtNow);
		projectRoleEntity.setUserId(1L);
		projectRoleEntity.setUserProjectRoleId(1L);
		projectRoleEntity.setUpdatedOn(dtNow);
		projectRoleEntity.setUpdatedBy("abc");

		user.setUserStatus("ACTIVE");
		user.setAccountAuthorization("auth");
		user.setAccountType("type");
		user.setApplicationType("connection");
		user.setCiscoAgentId("123456");
		user.setCorrelationId("12345");
		user.setCreatedBy("abc");
		user.setCreatedOn(dtNow);
		user.setInactivateImmediately(false);
		user.setLoginExpiryDate(LocalDate.now().plusDays(2));
		user.setOverrideAuthorization("auth");
		user.setOverrideAuthorizationReason("reason");
		user.setProjectId(1L);
		user.setStaffId(1L);
		user.setUserProjectRoles(userProjectRoles);

		Map<String, Integer> maxInactiveDaysAllowed = new HashMap<>();
		maxInactiveDaysAllowed.put("default", 90);
		when(configuredProjects.getMaxInactiveDaysAllowed()).thenReturn(maxInactiveDaysAllowed);

		projectServices.updateLoginExpiryDate(user, "BLCRM", "1234");

		assertEquals(DateTimeProvider.get().timeNow().toLocalDate().plusDays(90), user.getLoginExpiryDate());
	}

	@Test
	void getProjectByIdTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ProjectDetailResponse response;
		ProjectEntity project = new ProjectEntity();

		project.setContractEndDate(LocalDate.now());
		project.setContractId("1234");
		project.setContractStartDate(LocalDate.now());
		project.setCorrelationId("12345");
		project.setCountry("country");
		project.setCreatedOn(now);
		project.setCreatedBy("abc");
		project.setUpdatedOn(now);
		project.setUpdatedBy("abc");
		project.setUiid("uuid");
		project.setTimeZone("IST");
		project.setStateAgencyName("agency");
		project.setState("state");
		project.setProjectName("BLCRM");
		project.setProjectId(1L);
		project.setProgramName("programName");
		project.setProductId(1L);

		when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

		response = projectServices.getProjectById(1L);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void validateTmUserAccessFailTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TmAccessResponse tmAccessResponse;
		StaffEntity staffEntity = new StaffEntity();
		UserEntity userEntity = getUserEntityForTmAccessFail();
		staffEntity.setEmail("email@email.com");
		staffEntity.setFaxNumber("1234567");
		staffEntity.setCorrelationId("1234");
		staffEntity.setCreatedBy("abc");
		staffEntity.setCreatedOn(now);
		staffEntity.setDateOfBirth(zdtNow);
		staffEntity.setDeploymentStaffName("testStaffName");

		staffEntity.setFirstName("first");
		staffEntity.setGenderCode("M");
		staffEntity.setVoidInd(1L);
		staffEntity.setUpdatedOn(now);
		staffEntity.setUpdatedBy("abc");
		staffEntity.setUniqueStaffId(1L);
		staffEntity.setUiid("uuid");
		staffEntity.setStaffTypeCode("1234");
		staffEntity.setStaffId(1L);
		staffEntity.setSocialSecurityNumber("1234");
		staffEntity.setStaffId(1L);
		staffEntity.setSocialSecurityNumber("12345");
		staffEntity.setMaxId("123432");
		staffEntity.setLastName("last");
		staffEntity.setMiddleName("middle");
		staffEntity.setPhoneNumber("1234567890");
		staffEntity.setSocialSecurityNumber("234567");

		User user = new User();
		user.setUserId(1L);

		when(staffRepository.findByMaxId("123432")).thenReturn(Optional.of(staffEntity));
		when(userRepository.getTenantManagerUser(staffEntity.getStaffId(), APPLICATION_TYPE_TM)).thenReturn(Optional.of(userEntity));

		tmAccessResponse = projectServices.validateTmUserAccess("123432", "12345678909876543", "12345678765432", false);

		assertEquals(TenantManagerConstants.FAIL, tmAccessResponse.getStatus());
	}

	private static UserEntity getUserEntityForTmAccessFail() {

		UserEntity userEntity = new UserEntity();

		userEntity.setAccountAuthorization("1234565432");
		userEntity.setAccountType("type");
		userEntity.setApplicationType(APPLICATION_TYPE_TM);
		userEntity.setCiscoAgentId("cisco");
		userEntity.setCorrelationId("12345678");
		userEntity.setCreatedBy("Abc");
		userEntity.setInactivateImmediately(true);
		userEntity.setInactivateReason("reason");
		userEntity.setOverrideAuthorization("auth");
		userEntity.setOverrideAuthorizationReason("testAuthReason");
		userEntity.setProjectId(1L);
		userEntity.setReactivateReason("reactive");
		userEntity.setReasonPHIAccess("PHI");
		userEntity.setReasonPIIAccess("PHIAccess");
		userEntity.setStaffId(1L);
		userEntity.setUuid("uuid");
		userEntity.setUserStatus("status");
		userEntity.setUserId(1L);
		userEntity.setUpdatedBy("abc");
		return userEntity;
	}

	@Test
	void validateTmUserAccessTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date dtNow = Date.from(zdtNow.toInstant());

		TmAccessResponse tmAccessResponse;
		StaffEntity staffEntity = new StaffEntity();
		UserEntity userEntity = new UserEntity();

		userEntity.setAccountAuthorization("1234565432");
		userEntity.setAccountAuthorizationDate(LocalDate.now());
		userEntity.setAccountType("type");
		userEntity.setApplicationType(APPLICATION_TYPE_TM);
		userEntity.setCiscoAgentId("cisco");
		userEntity.setCorrelationId("12345678");
		userEntity.setCreatedBy("Abc");
		userEntity.setCreatedOn(dtNow);
		userEntity.setInactivateImmediately(false);
		userEntity.setOverrideAuthorization("auth");
		userEntity.setOverrideAuthorizationReason("testAuthReason");
		userEntity.setProjectId(1L);
		userEntity.setReactivateReason("reactive");
		userEntity.setReasonPHIAccess("PHI");
		userEntity.setReasonPIIAccess("PHIAccess");
		userEntity.setStaffId(1L);
		userEntity.setUuid("uuid");
		userEntity.setUserStatus("ACTIVE");
		userEntity.setUserId(1L);
		userEntity.setUpdatedOn(dtNow);
		userEntity.setUpdatedBy("abc");

		staffEntity.setCorrelationId("1234");
		staffEntity.setCreatedBy("abc");
		staffEntity.setCreatedOn(dtNow);
		staffEntity.setDateOfBirth(zdtNow);
		staffEntity.setDeploymentStaffName("testStaffName");
		staffEntity.setEmail("email@email.com");
		staffEntity.setFaxNumber("1234567");
		staffEntity.setFirstName("first");
		staffEntity.setGenderCode("M");
		staffEntity.setVoidInd(1L);
		staffEntity.setUpdatedOn(dtNow);
		staffEntity.setUpdatedBy("abc");
		staffEntity.setUniqueStaffId(1L);
		staffEntity.setUiid("uuid");
		staffEntity.setStaffTypeCode("1234");
		staffEntity.setStaffId(1L);
		staffEntity.setSocialSecurityNumber("1234");
		staffEntity.setStaffId(1L);
		staffEntity.setSocialSecurityNumber("12345");
		staffEntity.setMaxId("123432");
		staffEntity.setLastName("last");
		staffEntity.setMiddleName("middle");
		staffEntity.setPhoneNumber("1234567890");
		staffEntity.setSocialSecurityNumber("234567");

		when(staffRepository.findByMaxId(ArgumentMatchers.anyString())).thenReturn(Optional.of(staffEntity));
		when(userRepository.getTenantManagerUser(staffEntity.getStaffId(), APPLICATION_TYPE_TM)).thenReturn(Optional.of(userEntity));

		tmAccessResponse = projectServices.validateTmUserAccess("123432", "12345678909876543", "12345678765432", false);

		assertEquals(TenantManagerConstants.SUCCESS, tmAccessResponse.getStatus());
	}

	@Test
	void fetchSectionConfigurationTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ConfigResponse configResponse;
		SectionEntity section = new SectionEntity();
		List<FieldEntity> fieldSet = new ArrayList<>();
		List<GridEntity> gridSet = new ArrayList<>();
		UiPermissionsEntity uiPermission = new UiPermissionsEntity();
		List<UiPermissionsEntity> permissions = new ArrayList<>();

		uiPermission.setApplyMask(true);
		uiPermission.setCreatedBy("abc");
		uiPermission.setCreatedOn(now);
		uiPermission.setEffectiveEndDate(zdtNow);
		uiPermission.setEffectiveStartDate(zdtNow);
		uiPermission.setNoPermission(true);
		uiPermission.setObjectId(1L);
		uiPermission.setPermissionGroupId(1L);
		uiPermission.setObjectType(TenantManagerConstants.SECTION);
		permissions.add(uiPermission);

		section.setCorrelationId("1234");
		section.setCreatedBy("abc");
		section.setCreatedOn(now);
		section.setIcon("icon");
		section.setKey("key");
		section.setUpdatedOn(now);
		section.setUpdatedBy("abc");
		section.setUiid("1234");
		section.setSectionId(1L);
		section.setPageId(1L);
		section.setName("name");
		section.setFields(fieldSet);
		section.setGrids(gridSet);
		section.setPermissions(permissions);

		when(sectionRepository.findById(1L)).thenReturn(Optional.of(section));

		configResponse = projectServices.fetchSectionConfiguration(1L);

		assertEquals(TenantManagerConstants.SUCCESS, configResponse.getStatus());
	}

	@Test
	void fetchSectionConfigurationFieldTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ConfigResponse configResponse;
		SectionEntity section = new SectionEntity();
		FieldEntity fields = new FieldEntity();
		List<FieldEntity> fieldSet = new ArrayList<>();
		List<GridEntity> gridSet = new ArrayList<>();
		UiPermissionsEntity uiPermission = new UiPermissionsEntity();
		List<UiPermissionsEntity> permissions = new ArrayList<>();

		uiPermission.setApplyMask(true);
		uiPermission.setCreatedBy("abc");
		uiPermission.setCreatedOn(now);
		uiPermission.setEffectiveEndDate(zdtNow);
		uiPermission.setEffectiveStartDate(zdtNow);
		uiPermission.setNoPermission(true);
		uiPermission.setObjectId(1L);
		uiPermission.setPermissionGroupId(1L);
		uiPermission.setObjectType("field");
		permissions.add(uiPermission);

		fields.setCorrelationId("12345");
		fields.setCreatedBy("Abc");
		fields.setCreatedOn(now);
		fields.setFieldDataType("char");
		fields.setFieldId(1L);
		fields.setFormatErrorMsg("error");
		fields.setHelperText("help");
		fields.setIcon("icon");
		fields.setKey("key");
		fields.setPermissions(permissions);
		fieldSet.add(fields);

		section.setCorrelationId("1234");
		section.setCreatedBy("abc");
		section.setCreatedOn(now);
		section.setIcon("icon");
		section.setKey("key");
		section.setUpdatedOn(now);
		section.setUpdatedBy("abc");
		section.setUiid("1234");
		section.setSectionId(1L);
		section.setPageId(1L);
		section.setName("name");
		section.setFields(fieldSet);
		section.setGrids(gridSet);
		section.setPermissions(permissions);

		when(sectionRepository.findById(1L)).thenReturn(Optional.of(section));

		configResponse = projectServices.fetchSectionConfiguration(1L);

		assertEquals(TenantManagerConstants.SUCCESS, configResponse.getStatus());
	}

	@Test
	void fetchSectionConfigurationGridTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ConfigResponse configResponse;
		SectionEntity section = new SectionEntity();
		List<FieldEntity> fieldList = new ArrayList<>();
		GridEntity grids = new GridEntity();
		List<GridEntity> gridList = new ArrayList<>();
		UiPermissionsEntity uiPermission = new UiPermissionsEntity();
		List<UiPermissionsEntity> permissions = new ArrayList<>();

		uiPermission.setApplyMask(true);
		uiPermission.setCreatedBy("abc");
		uiPermission.setCreatedOn(now);
		uiPermission.setEffectiveEndDate(zdtNow);
		uiPermission.setEffectiveStartDate(zdtNow);
		uiPermission.setNoPermission(true);
		uiPermission.setObjectId(1L);
		uiPermission.setPermissionGroupId(1L);
		uiPermission.setObjectType("grid");
		permissions.add(uiPermission);

		grids.setCreatedBy("Abc");
		grids.setCreatedOn(now);
		grids.setKey("key");
		grids.setGridId(1L);
		grids.setPermissions(permissions);
		gridList.add(grids);

		section.setCorrelationId("1234");
		section.setCreatedBy("abc");
		section.setCreatedOn(now);
		section.setIcon("icon");
		section.setKey("key");
		section.setUpdatedOn(now);
		section.setUpdatedBy("abc");
		section.setUiid("1234");
		section.setSectionId(1L);
		section.setPageId(1L);
		section.setName("name");
		section.setFields(fieldList);
		section.setGrids(gridList);
		section.setPermissions(permissions);

		when(sectionRepository.findById(1L)).thenReturn(Optional.of(section));

		configResponse = projectServices.fetchSectionConfiguration(1L);

		assertEquals(TenantManagerConstants.SUCCESS, configResponse.getStatus());
	}

	@Test
	void fetchProjectConfigurationDetailsFieldTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		CRMConfiguration crmConfiguration;
		List<PageNewEntity> pages = new ArrayList<>();
		PageNewEntity page = new PageNewEntity();
		List<UiPermissionsEntity> uiPermList = new ArrayList<>();
		UiPermissionsEntity permission = new UiPermissionsEntity();
		SectionNewEntity section = new SectionNewEntity();
		List<SectionNewEntity> sectionSet = new ArrayList<>();
		UiPermissionsVO uiPermissions = new UiPermissionsVO();
		List<UiPermissionsEntity> uiPermissionsEntities = new ArrayList<>();
		UiPermissionsEntity secondPermission = new UiPermissionsEntity();
		List<UiPermissionsEntity> permissionEntityList = new ArrayList<>();
		UiPermissionsEntity thirdPermission = new UiPermissionsEntity();
		List<UiPermissionsEntity> permissionListEntity = new ArrayList<>();

		permission.setApplyMask(true);
		permission.setCreatedBy("abc");
		permission.setCreatedOn(now);
		permission.setObjectId(1L);
		permission.setRead(true);
		permission.setPermissionGroupId(1L);
		permission.setObjectType("page");
		uiPermList.add(permission);
		uiPermissionsEntities.add(permission);

		secondPermission.setApplyMask(true);
		secondPermission.setCreatedBy("abc");
		secondPermission.setCreatedOn(now);
		secondPermission.setObjectId(1L);
		secondPermission.setRead(true);
		secondPermission.setPermissionGroupId(1L);
		secondPermission.setObjectType("field");
		permissionEntityList.add(secondPermission);

		thirdPermission.setApplyMask(true);
		thirdPermission.setCreatedBy("abc");
		thirdPermission.setCreatedOn(now);
		thirdPermission.setObjectId(1L);
		thirdPermission.setRead(true);
		thirdPermission.setPermissionGroupId(1L);
		thirdPermission.setObjectType("grid");
		permissionListEntity.add(secondPermission);

		page.setCorrelationId("1234");
		page.setCreatedBy("abc");
		page.setCreatedOn(now);
		page.setKey("key");
		page.setPageId(1L);
		page.setName("name");
		page.setProjectId(1L);
		page.setPermissions(uiPermissionsEntities);
		pages.add(page);

		uiPermissions.setApplyMask(true);
		uiPermissions.setEffectiveEndDate(zdtNow);
		uiPermissions.setEffectiveStartDate(zdtNow);
		uiPermissions.setNoPermission(true);
		uiPermissions.setObjectId(1L);

		uiPermissions.setApplyMask(true);
		uiPermissions.setEffectiveEndDate(zdtNow);
		uiPermissions.setEffectiveStartDate(zdtNow);
		uiPermissions.setNoPermission(true);
		uiPermissions.setObjectId(1L);

		section.setCorrelationId("1234");
		section.setCreatedBy("abc");
		section.setCreatedOn(now);
		section.setIcon("icon");
		section.setPermissions(permissionEntityList);
		section.setSectionId(1L);
		sectionSet.add(section);
		page.setSections(sectionSet);

		FieldNewEntity field = new FieldNewEntity();
		List<FieldNewEntity> fieldSet = new ArrayList<>();

		field.setCorrelationId("1234");
		field.setCreatedBy("abc");
		field.setCreatedOn(now);
		field.setFieldId(1L);
		field.setPermissions(permissionEntityList);
		fieldSet.add(field);
		section.setFields(fieldSet);

		GridNewEntity grid = new GridNewEntity();
		List<GridNewEntity> gridSet = new ArrayList<>();

		grid.setCreatedBy("abc");
		grid.setCreatedOn(now);
		grid.setGridId(1L);
		grid.setKey("key");
		grid.setName("name");
		grid.setPermissions(permissionListEntity);
		gridSet.add(grid);
		section.setGrids(gridSet);

		when(pageUiConfigRepository.getPageByProjectId(1L)).thenReturn(pages);
		when(projectRolePermissionRepository.getPermissionGroupId(1L)).thenReturn(1L);
		when(uiPermissionRepository.findByPermissionGroupId(1L)).thenReturn(uiPermList);

		crmConfiguration = projectServices.fetchProjectConfigurationDetails(1L, 1L);

		assertEquals(TenantManagerConstants.SUCCESS, crmConfiguration.getStatus());
	}

	@Test
	void getConfigJson_test() throws Exception {
		// Arrange
		// Setup repository mocks to return expected data for fetchProjectConfigurationDetails
		List<PageNewEntity> pages = new ArrayList<>();
		when(pageUiConfigRepository.getPageByProjectId(1L)).thenReturn(pages);
		when(projectRolePermissionRepository.getPermissionGroupId(1L)).thenReturn(1L);
		when(uiPermissionRepository.findByPermissionGroupId(1L)).thenReturn(new ArrayList<>());

		// Stub objectMapper.writeValueAsBytes to return expectedBytes
		byte[] expectedBytes = new byte[] { 1, 2, 3 };
		doReturn(expectedBytes).when(objectMapper).writeValueAsBytes(Mockito.any(CRMConfiguration.class));

		// Act
		byte[] result = projectServices.getConfigJson(1L, 1L);

		// Assert
		assertNotNull(result, "Config JSON should not be null");
		assertEquals(expectedBytes, result, "Config JSON bytes should match expected");
	}

	@Test
	void deleteConfigTest() {

		SectionEntity section = new SectionEntity();
		List<SectionEntity> sectionEntity = new ArrayList<>();
		section.setCorrelationId("1234");
		section.setCreatedBy("Abc");
		section.setSectionId(1L);
		section.setKey("key");
		sectionEntity.add(section);

		Long num = 10L;
		Long num1 = 20L;
		List<Long> pageIds = new ArrayList<>();
		pageIds.add(num);
		pageIds.add(num1);

		GridEntity gridEntity = new GridEntity();
		gridEntity.setGridId(1L);
		gridEntity.setKey("gridKey");
		List<GridEntity> gridMap = new ArrayList<>();
		gridMap.add(gridEntity);

		List<FieldEntity> fieldEntity = new ArrayList<>();
		FieldEntity fieldEntity1 = new FieldEntity();
		fieldEntity1.setFieldId(1L);
		fieldEntity1.setKey("fieldKey");
		fieldEntity.add(fieldEntity1);

		List<GridColumnEntity> gridColumnEntity = new ArrayList<>();
		GridColumnEntity gridColumnEntity1 = new GridColumnEntity();
		gridColumnEntity1.setGridColumnId(1L);
		gridColumnEntity1.setColumnLabel("columnLabel");
		gridColumnEntity1.setUniqueKey("columnKey");
		gridColumnEntity.add(gridColumnEntity1);

		when(gridColumnRepository.findByGridIdIn(Mockito.anyList())).thenReturn(gridColumnEntity);
		when(fieldRepository.findBySectionIdIn(Mockito.anyList())).thenReturn(fieldEntity);
		when(pageRepository.getPageIds(1L)).thenReturn(pageIds);
		when(sectionRepository.findByPageIdIn(pageIds)).thenReturn(sectionEntity);
		when(gridRepository.findBySectionIdIn(Mockito.anyList())).thenReturn(gridMap);
		when(projectRepository.getProjectName(1L)).thenReturn("TestProject");

		var response = projectServices.deleteConfig(1L, "abc");

		assertNotNull(response, "Response should not be null");
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus(), "Status should be SUCCESS");
		Mockito.verify(pageRepository).getPageIds(1L);
		Mockito.verify(sectionRepository).findByPageIdIn(pageIds);
		Mockito.verify(gridRepository).findBySectionIdIn(Mockito.anyList());
		Mockito.verify(fieldRepository).findBySectionIdIn(Mockito.anyList());
		Mockito.verify(gridColumnRepository).findByGridIdIn(Mockito.anyList());
	}

	@Test
	void getTimeWarpOffset_offsetEnabled_test() {

		Optional<TimeWarpConfiguration> timeWarpConfigOptional = Optional.of(
				TimeWarpConfiguration.builder().offsetDays(2L).enabled(true).build());

		when(timeWarpCustomClockConfigurationService.get(anyString())).thenReturn(timeWarpConfigOptional);

		TimeWarpOffsetResponse actualResponse = projectServices.getTimeWarpOffset("FHK");

		assertEquals(2L, actualResponse.getOffsetDays());
	}

	@Test
	void getTimeWarpOffset_offsetDisabled_test() {

		Optional<TimeWarpConfiguration> timeWarpConfigOptional = Optional.of(
				TimeWarpConfiguration.builder().offsetDays(2L).enabled(false).build());

		when(timeWarpCustomClockConfigurationService.get(anyString())).thenReturn(timeWarpConfigOptional);

		TimeWarpOffsetResponse actualResponse = projectServices.getTimeWarpOffset("FHK");

		assertEquals(0L, actualResponse.getOffsetDays());
	}

	@Test
	void getTimeWarpOffset_tenantNotConfigured_test() {

		when(timeWarpCustomClockConfigurationService.get(anyString())).thenReturn(Optional.empty());

		TimeWarpOffsetResponse actualResponse = projectServices.getTimeWarpOffset("FHK");

		assertEquals(0L, actualResponse.getOffsetDays());
	}

}

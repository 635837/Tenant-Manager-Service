package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ProjectRoleCommonResponse;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectRoleResponse;
import com.mars.tenantmanager.contract.ProjectRolesAutoCompleteCommonResponse;
import com.mars.tenantmanager.contract.RoleResponse;
import com.mars.tenantmanager.contract.RoleSearchResponse;
import com.mars.tenantmanager.contract.RoleVO;
import com.mars.tenantmanager.contract.UserProjectRoleRequest;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectRolePermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.ProjectRoleSpecification;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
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
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test4" })
class ProjectRoleServiceTest {

	@InjectMocks
	ProjectRoleService projectRoleService;

	@Mock
	private ProjectRoleRepository projectRoleRepository;

	@Mock
	private UserProjectRoleRepository userProjectRoleRepository;

	@Mock
	private PermissionRepository permissionRepository;

	@Mock
	private ProjectRolePermissionRepository projectRolePermissionRepository;

	@Mock
	@SuppressWarnings("unused")
	private ConversionUtility cUtility;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@Mock
	private StaffRepository staffRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	@Mock
	@SuppressWarnings("unused")
	private TMAuditService auditService;

	@Spy
	@SuppressWarnings("unused")
	private ObjectMapper objectMapper;

	@Mock
	@SuppressWarnings("unused")
	private RestTemplate restTemplate;

	@Mock
	private EventPublisher eventPublisher;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(projectRoleService, "mapper", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void saveProjectRoles() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_YEAR, -1);
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		cal.add(Calendar.DAY_OF_YEAR, 3);
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setProjectRoleId(1L);
		PermissionGroupEntity permissionGroup = new PermissionGroupEntity();
		permissionGroup.setPermissionGroupName("CSR");
		permissionGroup.setPermissionGroupId(1L);

		Mockito.when(projectRoleRepository.findRoleByProjectId(1L, "CSR")).thenReturn(Optional.of(projectRoleEntity));

		Mockito.when(permissionRepository.save(ArgumentMatchers.any(PermissionGroupEntity.class)))
				.thenReturn(permissionGroup);
		Mockito.when(projectRoleRepository.save(ArgumentMatchers.any(ProjectRoleEntity.class)))
				.thenReturn(projectRoleEntity);
		doNothing().when(eventPublisher).roleSaveUpdateEvent(Mockito.any(), Mockito.any(), Mockito.any());

		ProjectRoleCommonResponse expectedResponse = projectRoleService.saveProjectRoles(projectRoleRequest, "1234");

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void saveProjectRolesElseTest() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_YEAR, -1);

		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		cal.add(Calendar.DAY_OF_YEAR, 3);
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);
		PermissionGroupEntity permissionGroup = new PermissionGroupEntity();
		permissionGroup.setPermissionGroupName("CSR");
		permissionGroup.setPermissionGroupId(1L);

		when(projectRoleRepository.findRoleByProjectId(1L, "CSR")).thenReturn(Optional.empty());
		when(permissionRepository.save(ArgumentMatchers.any(PermissionGroupEntity.class))).thenReturn(permissionGroup);
		when(projectRoleRepository.save(ArgumentMatchers.any(ProjectRoleEntity.class))).thenReturn(projectRoleEntity);

		ProjectRoleCommonResponse expectedResponse = projectRoleService.saveProjectRoles(projectRoleRequest, "1234");

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void saveProjectRolesAndPermissionsElseTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_YEAR, -1);

		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		cal.add(Calendar.DAY_OF_YEAR, 3);
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setProjectRoleId(1L);
		PermissionGroupEntity permissionGroup = new PermissionGroupEntity();
		permissionGroup.setPermissionGroupName("CSR");
		permissionGroup.setPermissionGroupId(1L);

		ProjectRolePermissionEntity projectRolePermissionEntity = new ProjectRolePermissionEntity();
		List<ProjectRolePermissionEntity> projectRolePermissionEntityList = new ArrayList<>();
		projectRolePermissionEntity.setCorrelationId("1234");
		projectRolePermissionEntity.setCreatedBy("abc");
		projectRolePermissionEntity.setCreatedOn(now);
		projectRolePermissionEntity.setProjectRoleId(1L);
		projectRolePermissionEntity.setPermissionGroupId(1L);
		projectRolePermissionEntityList.add(projectRolePermissionEntity);
		Mockito.when(projectRoleRepository.findRoleByProjectId(1L, "CSR")).thenReturn(Optional.empty());

		Mockito.when(projectRoleRepository.save(ArgumentMatchers.any(ProjectRoleEntity.class)))
				.thenReturn(projectRoleEntity);

		when(projectRolePermissionRepository.findByProjectRoleId(1L)).thenReturn(projectRolePermissionEntityList);
		when(permissionRepository.findById(1L)).thenReturn(Optional.of(permissionGroup));

		ProjectRoleCommonResponse expectedResponse = projectRoleService.saveProjectRoles(projectRoleRequest, "1234");

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void updateProjectRoles() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		projectRoleEntity.setStartDate(LocalDate.now());
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		projectRoleRequest.setStartDate(LocalDate.now());
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);

		when(projectRoleRepository.findRoleByProjectId(1L, "CSR")).thenReturn(Optional.of(projectRoleEntity));

		ProjectRoleCommonResponse expectedResponse = projectRoleService.saveProjectRoles(projectRoleRequest, "1234");

		assertEquals("fail", expectedResponse.getStatus());
	}

	@Test
	void updateProjectRolesFailed() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_YEAR, -1);
		projectRoleEntity.setStartDate(LocalDate.now());
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		cal.add(Calendar.DAY_OF_YEAR, 3);
		projectRoleRequest.setStartDate(LocalDate.now());
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);

		when(projectRoleRepository.findRoleByProjectId(1L, "CSR")).thenReturn(Optional.of(projectRoleEntity));

		ProjectRoleCommonResponse expectedResponse = projectRoleService.saveProjectRoles(projectRoleRequest, "1234");

		assertEquals("fail", expectedResponse.getStatus());
	}

	@Test
	void saveRoleAssigned() {

		UserProjectRoleRequest userProjectRoleRequest = new UserProjectRoleRequest();
		List<UserProjectRoleVO> userProjectRoleVOList = new ArrayList<>();
		UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();
		ProjectRoleResponse projectRole = new ProjectRoleResponse();
		userProjectRoleVO.setIsDefault(true);
		userProjectRoleVO.setUserId(1L);
		userProjectRoleVO.setStartDate(LocalDate.now());
		userProjectRoleVO.setEndDate(LocalDate.now());
		userProjectRoleVO.setProjectRoleId(1L);
		projectRole.setRoleName("CSR");
		projectRole.setRoleDesc("CSR Desc");
		projectRole.setProjectRoleId(1L);
		projectRole.setIsDefault(true);
		projectRole.setStartDate(LocalDate.now());
		projectRole.setEndDate(LocalDate.now());
		userProjectRoleVOList.add(userProjectRoleVO);
		userProjectRoleRequest.setUserProjectRoleVOList(userProjectRoleVOList);

		when(userProjectRoleRepository.save(Mockito.any())).thenReturn(new UserProjectRoleEntity());

		UserProjectRoleRequest expectedResponse = projectRoleService.saveRoleAssigned(userProjectRoleRequest);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void saveRoleAssignedUserDataElseTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		UserProjectRoleRequest userProjectRoleRequest = new UserProjectRoleRequest();
		UserProjectRoleEntity userProjectRole = new UserProjectRoleEntity();
		List<UserProjectRoleVO> userProjectRoleVOList = new ArrayList<>();
		UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();
		ProjectRoleResponse projectRole = new ProjectRoleResponse();
		userProjectRoleVO.setIsDefault(true);
		userProjectRoleVO.setUserId(1L);
		userProjectRoleVO.setUserProjectRoleId(1L);
		userProjectRoleVO.setProjectRoleId(1L);

		userProjectRole.setCorrelationId("12345");
		userProjectRole.setCreatedBy("abc");
		userProjectRole.setCreatedOn(now);
		userProjectRole.setUserId(1L);
		userProjectRole.setUserProjectRoleId(1L);

		projectRole.setRoleName("CSR");
		projectRole.setRoleDesc("CSR Desc");
		projectRole.setProjectRoleId(1L);
		projectRole.setIsDefault(true);
		userProjectRoleVOList.add(userProjectRoleVO);
		userProjectRoleRequest.setUserProjectRoleVOList(userProjectRoleVOList);

		when(userProjectRoleRepository.findById(1L)).thenReturn(Optional.of(userProjectRole));
		when(userProjectRoleRepository.save(userProjectRole)).thenReturn(new UserProjectRoleEntity());

		UserProjectRoleRequest expectedResponse = projectRoleService.saveRoleAssigned(userProjectRoleRequest);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void updateRoleAssigned() {

		UserProjectRoleRequest userProjectRoleRequest = new UserProjectRoleRequest();
		UserProjectRoleEntity userProjectRole = new UserProjectRoleEntity();
		List<UserProjectRoleVO> userProjectRoleVOList = new ArrayList<>();
		UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();
		ProjectRoleResponse projectRole = new ProjectRoleResponse();

		userProjectRole.setUserId(1L);
		userProjectRole.setStartDate(LocalDate.now());
		userProjectRole.setProjectRoleId(1L);

		userProjectRoleVO.setIsDefault(true);
		userProjectRoleVO.setUserId(1L);
		userProjectRoleVO.setStartDate(LocalDate.now());
		userProjectRoleVO.setEndDate(null);
		projectRole.setRoleName("CSR");
		projectRole.setStartDate(LocalDate.now());
		projectRole.setEndDate(LocalDate.now());
		projectRole.setRoleDesc("CSR Desc");
		projectRole.setProjectRoleId(1L);
		projectRole.setUserProjectRoleId(1L);
		userProjectRoleVOList.add(userProjectRoleVO);
		userProjectRoleRequest.setUserProjectRoleVOList(userProjectRoleVOList);

		UserProjectRoleRequest expectedResponse = projectRoleService.saveRoleAssigned(userProjectRoleRequest);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void removeRoleAssigned() {

		UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();
		UserProjectRoleEntity userProjectRole = new UserProjectRoleEntity();
		ProjectRoleResponse projectRole = new ProjectRoleResponse();
		userProjectRoleVO.setUserProjectRoleId(1L);
		userProjectRoleVO.setUserId(1L);
		userProjectRoleVO.setIsDefault(true);
		projectRole.setProjectRoleId(1L);
		userProjectRole.setProjectRoleId(1L);
		userProjectRole.setUserId(1L);
		userProjectRole.setIsDefault(true);
		when(userProjectRoleRepository.findById(1L)).thenReturn(Optional.of(userProjectRole));

		UserProjectRoleRequest expectedResponse = projectRoleService.removeRoleAssigned(userProjectRoleVO);

		assertEquals("success", expectedResponse.getStatus());
	}

	@Test
	void removeRoleAssignedFailTest() {

		UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();

		when(userProjectRoleRepository.findById(1L)).thenReturn(Optional.empty());

		UserProjectRoleRequest expectedResponse = projectRoleService.removeRoleAssigned(userProjectRoleVO);

		assertEquals("fail", expectedResponse.getStatus());
	}

	@Test
	void getRolesDropDownListForUserId() {

		Long projectId;
		Long userId;
		List<ProjectRoleEntity> rolesList = new ArrayList<>();
		ProjectRoleEntity projectRole = new ProjectRoleEntity();
		projectId = 1L;
		userId = 1L;
		projectRole.setProjectId(projectId);
		projectRole.setProjectRoleId(1L);
		projectRole.setRoleName("CSR");
		projectRole.setRoleDesc("CSR Desc");
		rolesList.add(projectRole);

		when(projectRoleRepository.getAllRolesByUserId(projectId, userId, LocalDate.parse("2025-03-03"))).thenReturn(
				rolesList);

		RoleResponse expectedResponse = projectRoleService.getRolesDropDownList(projectId, userId);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void getRolesDropDownListForUserIdElse() {

		Long projectId;
		Long userId;
		List<ProjectRoleEntity> rolesList = new ArrayList<>();
		projectId = 1L;
		userId = 1L;

		when(projectRoleRepository.getAllRolesByUserId(projectId, userId, LocalDate.parse("2025-03-03"))).thenReturn(
				rolesList);

		RoleResponse expectedResponse = projectRoleService.getRolesDropDownList(projectId, userId);

		assertEquals(TenantManagerConstants.FAIL, expectedResponse.getStatus());
	}

	@Test
	void getRolesDropDownList() {

		Long projectId;
		List<ProjectRoleEntity> rolesList = new ArrayList<>();
		ProjectRoleEntity projectRole = new ProjectRoleEntity();
		projectId = 1L;
		projectRole.setProjectId(projectId);
		projectRole.setProjectRoleId(1L);
		projectRole.setRoleName("CSR");
		projectRole.setRoleDesc("CSR Desc");
		rolesList.add(projectRole);

		when(projectRoleRepository.getAllRoles(projectId,
				ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]").toLocalDate())).thenReturn(rolesList);

		RoleResponse expectedResponse = projectRoleService.getRolesDropDownList(projectId, null);

		assertEquals("success", expectedResponse.getStatus());
	}

	@Test
	void getRolesTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ProjectRoleCommonResponse commonResponse;

		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		List<ProjectRoleEntity> projectRoleEntityList = new ArrayList<>();
		List<ProjectRolePermissionEntity> projectRolePermissionEntitySet = new ArrayList<>();
		ProjectRolePermissionEntity projectRolePermissionEntity = new ProjectRolePermissionEntity();
		projectRolePermissionEntity.setPermissionGroupId(1L);
		projectRolePermissionEntity.setProjectRoleId(1L);
		projectRolePermissionEntity.setPermissionType("testPermissionType");
		projectRolePermissionEntitySet.add(projectRolePermissionEntity);
		projectRoleEntity.setActiveInd(true);
		projectRoleEntity.setCorrelationId("1234");
		projectRoleEntity.setCreatedBy("abc");
		projectRoleEntity.setCreatedOn(now);
		projectRoleEntity.setUpdatedOn(now);
		projectRoleEntity.setUpdatedBy("'abc");
		projectRoleEntity.setProjectRolePermission(projectRolePermissionEntitySet);
		projectRoleEntityList.add(projectRoleEntity);

		when(projectRoleRepository.findByProjectIds(1L)).thenReturn(projectRoleEntityList);

		commonResponse = projectRoleService.getRoles(1L);

		assertEquals(TenantManagerConstants.SUCCESS, commonResponse.getStatus());
	}

	@Test
	void getProjectRoleTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		RoleResponse roleresponse;
		ProjectRoleEntity roleEntity = new ProjectRoleEntity();
		roleEntity.setActiveInd(true);
		roleEntity.setCorrelationId("1234");
		roleEntity.setCreatedBy("abc");
		roleEntity.setCreatedOn(now);
		roleEntity.setProjectId(1L);
		roleEntity.setProjectRoleId(1L);

		when(projectRoleRepository.findById(roleEntity.getProjectRoleId())).thenReturn(Optional.of(roleEntity));

		roleresponse = projectRoleService.getProjectRole(1L);

		assertEquals(TenantManagerConstants.SUCCESS, roleresponse.getStatus());

	}

	@Test
	void getRoleDescriptionTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		RoleResponse roleResponse;
		RoleVO roleRequest = new RoleVO();
		roleRequest.setProjectId(1L);
		roleRequest.setActiveInd(1L);
		roleRequest.setProjectRoleId(1L);
		roleRequest.setRoleStatus("status");
		roleRequest.setRoleName("roleName");
		roleRequest.setRoleDesc("desc");
		roleRequest.setCorrelationId("1234");
		roleRequest.setCreatedBy("abc");
		roleRequest.setCreatedOn(zdtNow);

		roleRequest.setEndDate(zdtNow);

		when(projectRoleRepository.getRoleDescription(roleRequest.getProjectId(), roleRequest.getRoleName(),
				roleRequest.getProjectRoleId())).thenReturn(roleRequest.getRoleDesc());

		roleResponse = projectRoleService.getRoleDescription(roleRequest);

		assertEquals(TenantManagerConstants.SUCCESS, roleResponse.getStatus());
	}

	@Test
	void getUserIdTest() {

		Long user = 22L;

		when(staffRepository.getStaffIdByMaxId("257877")).thenReturn(351L);
		when(userRepository.getUserId(351L, 44L, APPLICATION_TYPE_CP)).thenReturn(user);

		Long userId = projectRoleService.getUserId(44L, "257877");

		assertEquals(user, userId);
	}

	@Test
	void viewAllTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		RoleSearchResponse response;
		ProjectRoleEntity roleEntity = new ProjectRoleEntity();
		List<ProjectRoleEntity> projectRoleList = new ArrayList<>();

		Pageable pageable = PageRequest.of(0, 8);
		ProjectRoleRequest projectRoleRequest = getProjectRoleRequest();

		roleEntity.setActiveInd(true);
		roleEntity.setCorrelationId("12345");
		roleEntity.setCreatedBy("abc");
		roleEntity.setCreatedOn(now);
		roleEntity.setUpdatedBy("abc");
		roleEntity.setUpdatedOn(now);
		roleEntity.setUiid("12345");
		roleEntity.setProjectRoleId(1L);
		roleEntity.setRoleDesc("desc");
		roleEntity.setRoleStatus(TenantManagerConstants.ROLE_STATUS_ACTIVE);
		roleEntity.setProjectId(1L);
		projectRoleList.add(roleEntity);

		Page<ProjectRoleEntity> pagedResponse = new PageImpl<>(projectRoleList);

		when(this.projectRoleRepository.findAll(Mockito.any(ProjectRoleSpecification.class),
				Mockito.any(Pageable.class))).thenReturn(pagedResponse);

		response = projectRoleService.viewAll(projectRoleRequest, pageable);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	private static ProjectRoleRequest getProjectRoleRequest() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		projectRoleRequest.setActiveInd(true);
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setCorrelationId("1234");
		projectRoleRequest.setProjectRoleId(1L);
		projectRoleRequest.setUiid("1234");
		projectRoleRequest.setPermissionDescription("permission");
		projectRoleRequest.setCreation_date(TenantManagerConstants.ENUM_DATES_DROPDOWN_LAST_MONTH);
		projectRoleRequest.setModified_date(TenantManagerConstants.ENUM_DATES_DROPDOWN_THIS_MONTH);
		return projectRoleRequest;
	}

	@Test
	void getRoleNamesTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		RoleResponse roleResponse;
		List<ProjectRoleEntity> roles = new ArrayList<>();
		ProjectRoleEntity projectRole = new ProjectRoleEntity();

		projectRole.setActiveInd(true);
		projectRole.setCorrelationId("1234");
		projectRole.setCreatedBy("abc");
		projectRole.setCreatedOn(now);
		roles.add(projectRole);

		when(projectRoleRepository.findByProjectId(1L, LocalDate.parse("2025-03-03"))).thenReturn(roles);

		roleResponse = projectRoleService.getRoleNames(1L);

		assertEquals(TenantManagerConstants.SUCCESS, roleResponse.getStatus());
	}

	@Test
	void autoSearchTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		ProjectRolesAutoCompleteCommonResponse commonResponse;
		ProjectRoleRequest roleRequest = new ProjectRoleRequest();
		roleRequest.setActiveInd(true);
		roleRequest.setCorrelationId("1234");
		roleRequest.setCreatedBy("abc");
		roleRequest.setCreatedOn(zdtNow);
		roleRequest.setRoleName("name");

		commonResponse = projectRoleService.autoSearch(roleRequest, 1L);

		assertEquals(TenantManagerConstants.SUCCESS, commonResponse.getStatus());
	}

	@Test
	void autoSearchElseTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		ProjectRolesAutoCompleteCommonResponse commonResponse;
		ProjectRoleRequest roleRequest = new ProjectRoleRequest();
		roleRequest.setActiveInd(true);
		roleRequest.setCorrelationId("1234");
		roleRequest.setCreatedBy("abc");
		roleRequest.setCreatedOn(zdtNow);
		roleRequest.setRoleDesc("desc");

		commonResponse = projectRoleService.autoSearch(roleRequest, 1L);

		assertEquals(TenantManagerConstants.SUCCESS, commonResponse.getStatus());
	}

	@Test
	void validateRoleRequestTest_Success1() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		ProjectRoleCommonResponse response = new ProjectRoleCommonResponse();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setProjectRoleId(1L);

		boolean valid = projectRoleService.validateRoleRequest(projectRoleRequest, projectRoleEntity, response);

		assertTrue(valid);
	}

	@Test
	void validateRoleRequestTest_Success2() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		ProjectRoleCommonResponse response = new ProjectRoleCommonResponse();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		projectRoleEntity.setStartDate(LocalDate.of(2022, 10, 1));
		projectRoleEntity.setEndDate(LocalDate.of(2023, 10, 1));
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);

		boolean valid = projectRoleService.validateRoleRequest(projectRoleRequest, projectRoleEntity, response);

		assertTrue(valid);
	}

	@Test
	void validateRoleRequestTest_Success3() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		ProjectRoleCommonResponse response = new ProjectRoleCommonResponse();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		projectRoleRequest.setStartDate(LocalDate.now());
		projectRoleRequest.setEndDate(LocalDate.now());
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setProjectRoleId(1L);

		boolean valid = projectRoleService.validateRoleRequest(projectRoleRequest, projectRoleEntity, response);

		assertTrue(valid);
	}

	@Test
	void validateRoleRequestTest_Failure1() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		ProjectRoleCommonResponse response = new ProjectRoleCommonResponse();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		projectRoleRequest.setEndDate(null);
		projectRoleRequest.setProjectId(1L);

		boolean valid = projectRoleService.validateRoleRequest(projectRoleRequest, projectRoleEntity, response);

		assertFalse(valid);
		assertEquals("Role Name already exists CSR", response.getErrorResponse().getErrorMessage());
	}

	@Test
	void validateRoleRequestTest_Failure2() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		ProjectRoleCommonResponse response = new ProjectRoleCommonResponse();
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setRoleName("CSR");
		projectRoleEntity.setEndDate(null);
		projectRoleEntity.setProjectRoleId(1L);

		projectRoleRequest.setRoleName("CSR");
		projectRoleRequest.setRoleDesc("CSR Desc");
		projectRoleRequest.setStartDate(LocalDate.of(2022, 10, 1));
		projectRoleRequest.setEndDate(LocalDate.of(2023, 10, 1));
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setProjectRoleId(1L);

		boolean valid = projectRoleService.validateRoleRequest(projectRoleRequest, projectRoleEntity, response);

		assertFalse(valid);
		assertEquals("End date can not be before start date", response.getErrorResponse().getErrorMessage());
	}

}

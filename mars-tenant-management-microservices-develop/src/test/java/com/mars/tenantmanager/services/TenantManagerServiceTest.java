package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.AutoCompleteResponse;
import com.mars.tenantmanager.contract.CommonResponse;
import com.mars.tenantmanager.contract.PaginatedResponse;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectContact;
import com.mars.tenantmanager.contract.ProjectList;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.ProjectStatus;
import com.mars.tenantmanager.contract.StaffResponse;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.contract.StaffSearchResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TMUserResponse;
import com.mars.tenantmanager.contract.TeamUserAutoCompleteRequest;
import com.mars.tenantmanager.contract.TeamUserSaveRequest;
import com.mars.tenantmanager.contract.TeamUserSaveResponse;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserActivityDetailsVO;
import com.mars.tenantmanager.contract.UserAutoCompleteRequest;
import com.mars.tenantmanager.contract.UserDetails;
import com.mars.tenantmanager.contract.UserDetailsResponse;
import com.mars.tenantmanager.contract.UserDisplayNameResponse;
import com.mars.tenantmanager.contract.UserIdList;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.contract.UserInfoRequest;
import com.mars.tenantmanager.contract.UserInfoResponse;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TeamUserEntity;
import com.mars.tenantmanager.model.UserActivityDetailsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserHistory;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.ProjectContactEntityRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.ProjectSpecification;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.StaffSpecification;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TeamUserRepository;
import com.mars.tenantmanager.repository.UserActivityDetailsRepository;
import com.mars.tenantmanager.repository.UserHistoryRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.MarsContext;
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

import javax.sql.DataSource;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test" })
class TenantManagerServiceTest {

	@InjectMocks
	private TenantManagerService tenantManagerService;

	@Mock
	private TeamRepository teamRepository;

	@Mock
	@SuppressWarnings("unused")
	private DataSource dataSource;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper dozerMapperJava8;

	@Mock
	private ProjectRepository projectRepository;

	@Mock
	private StaffRepository staffRepository;

	@Mock
	@SuppressWarnings("unused")
	private UserServicesImpl userServices;

	@Mock
	private UserRepository userRepository;

	@Mock
	private UserProjectRoleRepository userProjectRoleRepository;

	@Mock
	private ProjectRoleRepository projectRoleRepository;

	@Mock
	private TeamUserRepository teamUserRepository;

	@Mock
	private UserActivityDetailsRepository userActivityDetailsRepository;

	@Mock
	@SuppressWarnings("unused")
	private EventPublisher eventPublisher;

	@Mock
	@SuppressWarnings("unused")
	private TenantBaseResponse tenantBaseResponse;

	@Mock
	private UserHistoryRepository userHistoryRepository;

	@Mock
	private BusinessUnitRepository businessUnitRepository;

	@Mock
	private ProjectContactEntityRepository projectContactRepository;

	@Mock
	@SuppressWarnings("unused")
	private ConversionUtility cUtility;

	private static final String BLCRM = "BLCRM";

	private static final String ACTIVE = "Active";

	private static final String MAX_ID = "202235";

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(tenantManagerService, "dozerMapperJava8", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void saveTenant() {
		// Arrange
		String contractId = "00001";
		String testProject = "TestProject";
		String testFirstName = "John";
		String testLastName = "Doe";
		String testEmail = "john.doe@example.com";
		String testStatus = "ACTIVE";

		ProjectRequest projectRequest = new ProjectRequest();
		List<ProjectEntity> existingProjectList = new ArrayList<>();
		projectRequest.setProjectName(testProject);
		projectRequest.setContractId(contractId);
		projectRequest.setContractEndDate(null);
		projectRequest.setState("AZ");
		projectRequest.setTimeZone("Alaska");
		projectRequest.setProgramName("programName");

		ProjectStatus projectStatus = new ProjectStatus();
		projectStatus.setProvisioningStatus(testStatus);
		projectRequest.setProjectStatus(projectStatus);

		List<ProjectContact> projectContactList = new ArrayList<>();
		ProjectContact projectContact = new ProjectContact();
		projectContact.setContactFirstName(testFirstName);
		projectContact.setContactLastName(testLastName);
		projectContact.setContactEmail(testEmail);
		projectContactList.add(projectContact);
		projectRequest.setProjectContact(projectContactList);

		// Mock: No duplicate project
		when(projectRepository.findByProjectNameAndProgramNameAndState(testProject, projectRequest.getProgramName(),
				projectRequest.getState())).thenReturn(existingProjectList);

		// Mock: Save and flush project
		ProjectEntity savedProjectEntity = new ProjectEntity();
		savedProjectEntity.setProjectId(1L);
		savedProjectEntity.setProjectName(testProject);
		savedProjectEntity.setProvisioningStatus(new ArrayList<>());
		savedProjectEntity.setProjectContacts(new ArrayList<>());
		when(projectRepository.saveAndFlush(any(ProjectEntity.class))).thenReturn(savedProjectEntity);

		// Act
		TenantBaseResponse response = tenantManagerService.saveTenant(projectRequest, "test");

		// Assert
		assertNotNull(response);
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void saveTenantDuplicates() {

		String contractId = "00001";
		ProjectRequest projectRequest = new ProjectRequest();
		List<ProjectEntity> existingProjectList = new ArrayList<>();
		projectRequest.setProjectId(1L);
		projectRequest.setProjectName(BLCRM);
		projectRequest.setContractId(contractId);
		projectRequest.setContractEndDate(null);
		projectRequest.setState("AZ");
		projectRequest.setTimeZone("Alaska");
		projectRequest.setProgramName("programName");
		ProjectStatus projectStatus = new ProjectStatus();
		projectStatus.setProvisioningStatus(ACTIVE);
		projectRequest.setProjectStatus(projectStatus);
		List<ProjectContact> projectContactList = new ArrayList<>();
		ProjectContact projectContact = new ProjectContact();
		String firstName = "Heather";
		projectContact.setContactFirstName(firstName);
		String lastName = "Chambers";
		projectContact.setContactLastName(lastName);
		String email = "heather@maximus.com";
		projectContact.setContactEmail(email);
		projectContactList.add(projectContact);
		projectRequest.setProjectContact(projectContactList);
		ProjectEntity project = createProjectEntity(contractId, null, "country", null, 1L);
		List<ProjectStatusEntity> projectStatusSet = new ArrayList<>();
		ProjectStatusEntity projectStatusEntity = new ProjectStatusEntity();
		projectStatusEntity.setProvisioningStatus(ACTIVE);
		projectStatusSet.add(projectStatusEntity);
		project.setProvisioningStatus(projectStatusSet);
		List<ProjectContactEntity> projectContactSet = new ArrayList<>();
		ProjectContactEntity projectContactEntity = new ProjectContactEntity();
		projectContactEntity.setContactEmail(email);
		projectContactEntity.setContactFirstName(firstName);
		projectContactEntity.setContactLastName(lastName);
		projectContactSet.add(projectContactEntity);
		project.setProjectContacts(projectContactSet);
		List<ProjectContactEntity> contactList = new ArrayList<>();
		contactList.add(projectContactEntity);

		when(projectRepository.findByProjectNameAndProgramNameAndState(projectRequest.getProjectName(),
				projectRequest.getProgramName(), projectRequest.getState())).thenReturn(existingProjectList);
		when(projectContactRepository.findProjectContactEntitiesByProjectId(1L)).thenReturn(contactList);

		TenantBaseResponse expectedResponse = tenantManagerService.saveTenant(projectRequest, "test");

		assertEquals(TenantManagerConstants.FAIL, expectedResponse.getStatus());
	}

	@Test
	void saveTenantNegative() {

		ProjectRequest projectRequest = new ProjectRequest();

		TenantBaseResponse expectedResponse = tenantManagerService.saveTenant(projectRequest, "test");

		assertNotNull(expectedResponse);
		assertEquals(TenantManagerConstants.FAIL, expectedResponse.getStatus());
		assertNotNull(expectedResponse.getErrorResponse());
	}

	@Test
	void viewStaff() {

		Long staffId = 1L;
		Long projectId = 1L;
		StaffEntity staff = new StaffEntity();
		staff.setStaffId(1L);
		staff.setMaxId(MAX_ID);
		staff.setFirstName("testFirstName");
		staff.setEmail("dhanekulalachowdary@maximus.com");
		staff.setLastName("testLastName");
		UserEntity userEntity = new UserEntity();
		List<UserEntity> userEntityList = new ArrayList<>();
		userEntity.setUserId(1L);
		userEntity.setStaffId(1L);
		userEntity.setProjectId(1L);
		userEntityList.add(userEntity);
		staff.setUsersList(userEntityList);
		Mockito.when(staffRepository.findById(staffId)).thenReturn(Optional.of(staff));
		Mockito.when(userRepository.getUserId(staffId, projectId, APPLICATION_TYPE_CP)).thenReturn(1L);
		List<UserProjectRoleEntity> userProjectRoleList = new ArrayList<>();
		UserProjectRoleEntity userProjectRole = new UserProjectRoleEntity();
		userProjectRole.setUserProjectRoleId(1L);
		userProjectRole.setUserId(1L);
		userProjectRole.setProjectRoleId(1L);
		userProjectRoleList.add(userProjectRole);
		Mockito.when(userProjectRoleRepository.findByUserId(1L)).thenReturn(userProjectRoleList);
		ProjectRoleEntity projectRole = new ProjectRoleEntity();
		projectRole.setRoleName("CSR");
		projectRole.setRoleDesc("CSR Desc");
		projectRole.setProjectRoleId(1L);

		StaffVO expectedResponse = tenantManagerService.viewStaff(staffId, projectId);

		boolean res = expectedResponse != null;

		assertTrue(res);
	}

	@Test
	void wildcardSearchByState() {

		ProjectRequest request = new ProjectRequest();
		request.setProjectName("BLC");

		TenantBaseResponse expectedResponse = tenantManagerService.wildcardSearch(request);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void wildcardSearchByProgramName() {

		ProjectRequest request = new ProjectRequest();
		request.setState("N");

		TenantBaseResponse expectedResponse = tenantManagerService.wildcardSearch(request);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void wildcardSearchByProjectName() {

		ProjectRequest request = new ProjectRequest();
		request.setProgramName("Medi");

		TenantBaseResponse expectedResponse = tenantManagerService.wildcardSearch(request);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void wildcardSearchByStateAgencyName() {

		ProjectRequest request = new ProjectRequest();
		request.setStateAgencyName("Agen");
		List<String> autocompleteList = new ArrayList<>();
		autocompleteList.add("Agency");

		Mockito.when(projectRepository.findByStateAgencyName(request.getStateAgencyName()))
				.thenReturn(autocompleteList);

		TenantBaseResponse expectedResponse = tenantManagerService.wildcardSearch(request);

		assertEquals(TenantManagerConstants.SUCCESS, expectedResponse.getStatus());
	}

	@Test
	void saveTeamUser() {

		TeamUserSaveRequest teamUserSaveRequest = new TeamUserSaveRequest();
		String traceId = "testTraceId";
		TeamUserVO teamUserVO = new TeamUserVO();
		teamUserVO.setTeamId(1L);
		teamUserVO.setTeamUserId(1L);
		teamUserVO.setSupervisorFlag(true);
		teamUserVO.setUserId(1L);
		List<TeamUserVO> teamUserVOList = new ArrayList<>();
		teamUserVOList.add(teamUserVO);
		teamUserSaveRequest.setTeamUserVO(teamUserVOList);
		TeamUserEntity teamUserEntity = new TeamUserEntity();
		teamUserEntity.setTeamId(1L);
		teamUserEntity.setTeamUserId(1L);
		teamUserEntity.setUserId(1L);
		teamUserEntity.setSupervisorFlag(true);

		Mockito.when(teamUserRepository.getReferenceById(1L)).thenReturn(teamUserEntity);
		Mockito.when(teamUserRepository.save(teamUserEntity)).thenReturn(null);

		TeamUserSaveResponse expectedResponse = tenantManagerService.saveTeamUser(teamUserSaveRequest, traceId);

		boolean res = expectedResponse != null;

		assertTrue(res);
	}

	@Test
	void isUserExistsTest() {

		boolean projectFound;
		StaffEntity staffEntity = new StaffEntity();
		List<StaffEntity> staffs = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		List<UserEntity> userEntitySet = new ArrayList<>();
		userEntity.setUserId(12L);
		userEntity.setProjectId(44L);
		userEntity.setApplicationType("ConnectionPoint");
		userEntitySet.add(userEntity);
		staffEntity.setUsersList(userEntitySet);
		staffs.add(staffEntity);

		projectFound = tenantManagerService.isUserExists(staffs, 44L);

		assertTrue(projectFound);
	}

	@Test
	void getStaffListTest() {

		List<StaffEntity> staff = new ArrayList<>();
		List<StaffEntity> staffResponse;
		StaffEntity staffEnt = new StaffEntity();
		staffEnt.setFirstName("abc");
		staff.add(staffEnt);

		when(staffRepository.findListByMaxId(MAX_ID)).thenReturn(staff);

		staffResponse = tenantManagerService.getStaffList(MAX_ID);

		assertEquals(staff, staffResponse);
	}

	@Test
	void getStaffTest() {

		StaffEntity staffResponse;
		StaffEntity staffEnt = new StaffEntity();
		staffEnt.setFirstName("abc");

		when(staffRepository.findByMaxId(MAX_ID)).thenReturn(Optional.of(staffEnt));

		staffResponse = tenantManagerService.getStaff(MAX_ID);

		assertEquals(staffEnt, staffResponse);
	}

	@Test
	void matchesTest() {

		StaffEntity staff = new StaffEntity();
		List<UserEntity> userEntitySet = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setProjectId(12L);
		userEntity.setUserId(12L);
		userEntitySet.add(userEntity);
		staff.setUsersList(userEntitySet);

		boolean matches = tenantManagerService.matches(staff, 12L);

		assertTrue(matches);
	}

	@Test
	void getProjectIdByProjectNameTest() {

		Map<String, String> projectIdNameData;
		ProjectEntity projectEntity = createProjectEntity(null, null, null, null, 44L);
		projectEntity.setTimeZone("CST");

		when(projectRepository.findByProjectName("abc")).thenReturn(Optional.of(projectEntity));

		projectIdNameData = tenantManagerService.getProjectIdByProjectName("abc");

		assertEquals("44", projectIdNameData.get(TenantManagerConstants.PROJECT_ID_HEADER));
		assertEquals("CST", projectIdNameData.get(TenantManagerConstants.TIMEZONE));
	}

	@Test
	void getTenantManagerUserTest() {

		User user = new User();
		UserEntity userEntity = new UserEntity();
		StaffEntity staffEntity = new StaffEntity();
		user.setUserId(12L);
		user.setProjectId(12L);
		staffEntity.setStaffId(12L);
		userEntity.setUserId(12L);
		userEntity.setProjectId(12L);

		when(staffRepository.findByMaxId(MAX_ID)).thenReturn(Optional.of(staffEntity));
		when(userRepository.getTenantManagerUser(12L, TenantManagerConstants.APPLICATION_TYPE_TM))
				.thenReturn(Optional.of(userEntity));

		tenantManagerService.getTenantManagerUser(MAX_ID);

		assertEquals(userEntity.getProjectId(), user.getProjectId());
	}

	@Test
	void getActiveUsersTest() {

		List<Long> permissionGroupIds = new ArrayList<>();
		ActiveUserResponse response;
		List<CommonResponse> activeUsers = new ArrayList<>();
		CommonResponse commonResponse = new CommonResponse();
		commonResponse.setId(1L);
		commonResponse.setValue("abc");
		activeUsers.add(commonResponse);

		Long permId = 1L;
		Long permIdd = 2L;
		permissionGroupIds.add(permId);
		permissionGroupIds.add(permIdd);

		when(staffRepository.fetchActiveUsers(permissionGroupIds)).thenReturn(activeUsers);

		response = tenantManagerService.getActiveUsers(permissionGroupIds);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void getUserByInfoTest() {

		UserInfoResponse userInfoResponse;
		UserInfoRequest userInfoRequest = new UserInfoRequest();
		UserInfo userInfo1 = new UserInfo();
		List<UserInfo> userInfo = new ArrayList<>();

		userInfoRequest.setFirstName("abc");
		userInfoRequest.setProjectName(BLCRM);

		userInfo1.setFirstName("abc");
		userInfo1.setProjectId(44L);
		userInfo1.setProjectName(BLCRM);
		userInfo1.setStaffId(44L);
		userInfo1.setUserId(44L);
		userInfo.add(userInfo1);

		when(projectRepository.getProjectUserInfo(userInfoRequest.getProjectName(),
				userInfoRequest.getFirstName())).thenReturn(userInfo);

		userInfoResponse = tenantManagerService.getUserByInfo(userInfoRequest);

		assertEquals(TenantManagerConstants.SUCCESS, userInfoResponse.getStatus());
	}

	@Test
	void getTenantManagerUserByUserIdFailTest() {

		UserIdList userIdList = new UserIdList();
		List<Long> userList = new ArrayList<>();
		userList.add(44L);
		TMUserResponse tmUserResponse;
		UserStaffCombinedVO userStaff = new UserStaffCombinedVO(44L, 44L, 44L, null, null, null, null, null, null,
				MAX_ID);
		StaffEntity staffEntity = new StaffEntity();
		userIdList.setUiid("21321");
		userIdList.setUserList(userList);
		staffEntity.setFirstName("abc");
		staffEntity.setStaffId(44L);

		when(userRepository.fetchUserAndStaffByApplicationType(44L,
				TenantManagerConstants.APPLICATION_TYPE_TM)).thenReturn(Optional.of(userStaff));
		when(staffRepository.findByMaxId(userStaff.getMaxId())).thenReturn(Optional.of(staffEntity));

		tmUserResponse = tenantManagerService.getTenantManagerUserByUserId(userIdList);

		assertEquals("success", tmUserResponse.getStatus());
	}

	@Test
	void getTenantManagerUserByUserIdNegativeTest() {

		UserIdList userIdList = new UserIdList();

		TMUserResponse tmUserResponse = tenantManagerService.getTenantManagerUserByUserId(userIdList);

		assertEquals(TenantManagerConstants.FAIL, tmUserResponse.getStatus());
	}

	@Test
	void getTenantManagerUserByUserIdSuccessTest() {

		UserIdList userIdList = new UserIdList();
		TMUserResponse tmUserResponse;
		UserStaffCombinedVO userStaff = new UserStaffCombinedVO(44L, 44L, 44L, null, ACTIVE, "abc", "cba", "b", null,
				MAX_ID);
		StaffEntity staffEntity = new StaffEntity();
		List<Long> userList = new ArrayList<>();
		userStaff.setMaxId("257877");
		userStaff.setStaffId(44L);
		userStaff.setProjectId(44L);
		Long user4 = 4L;
		Long user5 = 5L;
		userIdList.setUiid("21321");
		userList.add(user4);
		userList.add(user5);
		userIdList.setUserList(userList);

		staffEntity.setFirstName("abc");
		staffEntity.setStaffId(44L);
		staffEntity.setMaxId("257877");

		when(userRepository.fetchUserAndStaffByApplicationType(any(), any())).thenReturn(Optional.of(userStaff));
		when(staffRepository.findByMaxId(userStaff.getMaxId())).thenReturn(Optional.of(staffEntity));

		tmUserResponse = tenantManagerService.getTenantManagerUserByUserId(userIdList);

		assertEquals(TenantManagerConstants.SUCCESS, tmUserResponse.getStatus());
	}

	@Test
	void getActiveTeamsTest() {

		UserPermissionGroupRequest request = new UserPermissionGroupRequest();
		UserListResponse userListResponse;
		List<String> teamNames = new ArrayList<>();
		String team1 = "abc";
		String team2 = "bcd";
		teamNames.add(team2);
		teamNames.add(team1);

		request.setProjectId(44L);

		when(teamRepository.getActiveTeamNames(request.getProjectId())).thenReturn(teamNames);

		userListResponse = tenantManagerService.getActiveTeams(request);

		assertEquals(TenantManagerConstants.SUCCESS, userListResponse.getStatus());
	}

	@Test
	void getActiveTeamsExceptionTest() {

		UserListResponse userListResponse;

		userListResponse = tenantManagerService.getActiveTeams(null);

		assertEquals(TenantManagerConstants.FAIL, userListResponse.getStatus());
	}

	@Test
	void saveUserActivityTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date dtNow = Date.from(zdtNow.toInstant());

		UserActivityDetailsVO userActivityVO = new UserActivityDetailsVO();
		userActivityVO.setActivityId(1L);
		userActivityVO.setApplicationType("ConnectionPoint");
		userActivityVO.setReferenceobjectId("1");
		userActivityVO.setActionId("1");
		userActivityVO.setSessionTime(zdtNow);
		userActivityVO.setUserId(133L);
		userActivityVO.setCreatedOn(zdtNow);
		userActivityVO.setUpdatedOn(zdtNow);
		userActivityVO.setCreatedBy("12");
		userActivityVO.setUpdatedBy("12");

		UserActivityDetailsEntity userActivityDetailsEntity = createUserActivityDetailsEntity(zdtNow, dtNow, dtNow);

		when(userActivityDetailsRepository.save(any(UserActivityDetailsEntity.class))).thenReturn(
				userActivityDetailsEntity);

		BaseResponse baseResponse = tenantManagerService.storeUserActivity(userActivityVO);

		assertEquals(TenantManagerConstants.SUCCESS, baseResponse.getStatus());
	}

	private UserActivityDetailsEntity createUserActivityDetailsEntity(ZonedDateTime sessionTime, Date createdOn,
			Date updatedOn) {

		UserActivityDetailsEntity userActivityDetailsEntity = new UserActivityDetailsEntity();
		userActivityDetailsEntity.setActivityId(1L);
		userActivityDetailsEntity.setActionId("1");
		userActivityDetailsEntity.setApplicationType("ConnectionPoint");
		userActivityDetailsEntity.setReferenceobjectId("1");
		userActivityDetailsEntity.setSessionTime(sessionTime);
		userActivityDetailsEntity.setUserId(133L);
		userActivityDetailsEntity.setCreatedOn(createdOn);
		userActivityDetailsEntity.setUpdatedOn(updatedOn);
		userActivityDetailsEntity.setCreatedBy("12");
		userActivityDetailsEntity.setUpdatedBy("12");

		return userActivityDetailsEntity;
	}

	@Test
	void saveUserActivityExceptionTest() {

		BaseResponse baseResponse = tenantManagerService.storeUserActivity(null);

		assertEquals(TenantManagerConstants.FAIL, baseResponse.getStatus());
	}

	@Test
	void deleteUserTest() {

		UserIdList userList = new UserIdList();
		StaffSaveResponse deleteResponse;
		List<Long> list = new ArrayList<>();
		UserEntity user = new UserEntity();

		Long num = 10L;
		Long num1 = 20L;

		list.add(num);
		list.add(num1);

		userList.setCorrelationId("21636521653");
		userList.setUiid("8251635");
		userList.setUserList(list);

		user.setAccountAuthorization("authorize");
		user.setUserId(1L);
		user.setProjectId(1L);
		user.setUserStatus(TenantManagerConstants.STAFF_INACTIVE_STATUS);

		when(businessUnitRepository.findByManagerId(Mockito.anyLong())).thenReturn(null);
		when(userRepository.findById(10L)).thenReturn(Optional.of(user));

		deleteResponse = tenantManagerService.deleteUser(userList);

		assertEquals(TenantManagerConstants.SUCCESS, deleteResponse.getStatus());
	}

	@Test
	void deleteUserTest2() {

		UserIdList userList = new UserIdList();
		StaffSaveResponse deleteResponse;
		List<Long> list = new ArrayList<>();
		UserEntity user = new UserEntity();

		Long num = 10L;
		Long num1 = 20L;

		list.add(num);
		list.add(num1);

		userList.setCorrelationId("21636521653");
		userList.setUiid("8251635");
		userList.setUserList(list);

		user.setAccountAuthorization("authorize");
		user.setUserId(1L);
		user.setProjectId(1L);
		user.setStartDate(LocalDate.now().plusDays(21));
		user.setEndDate(LocalDate.now().plusDays(25));
		user.setUserStatus(TenantManagerConstants.STAFF_ACTIVE_STATUS);

		when(businessUnitRepository.findByManagerId(Mockito.anyLong())).thenReturn(null);
		when(userRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(user));

		deleteResponse = tenantManagerService.deleteUser(userList);

		assertEquals(TenantManagerConstants.SUCCESS, deleteResponse.getStatus());
	}

	@Test
	void deleteUser_failureTest() {

		UserIdList userList = new UserIdList();
		StaffSaveResponse deleteResponse;
		List<Long> list = new ArrayList<>();
		UserEntity user = new UserEntity();

		Long num = 10L;

		list.add(num);

		userList.setCorrelationId("21636521653");
		userList.setUiid("8251635");
		userList.setUserList(list);

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setBusinessUnitName("unit1");
		List<BusinessUnitEntity> businessUnitEntities = new ArrayList<>();
		businessUnitEntities.add(businessUnitEntity);

		user.setAccountAuthorization("authorize");
		user.setUserId(1L);
		user.setProjectId(1L);
		user.setStartDate(LocalDate.now().plusDays(21));
		user.setEndDate(LocalDate.now().plusDays(25));
		user.setUserStatus(TenantManagerConstants.STAFF_ACTIVE_STATUS);

		when(businessUnitRepository.findByManagerId(Mockito.anyLong())).thenReturn(businessUnitEntities);

		deleteResponse = tenantManagerService.deleteUser(userList);

		assertEquals(TenantManagerConstants.FAIL, deleteResponse.getStatus());
	}

	@Test
	void executeJob_test() {

		tenantManagerService.executeJob();

		verify(userRepository, times(1)).inactivate();
	}

	@Test
	void deleteStaffTest() {

		StaffEntity staff = new StaffEntity();
		staff.setStaffId(1L);

		doNothing().when(staffRepository).delete(staff);

		tenantManagerService.deleteStaff(staff);

		verify(staffRepository, times(1)).delete(staff);
	}

	@Test
	void getAllProjectsTest() {

		ProjectBaseResponse projectBaseResponse;
		List<ProjectList> projectList = new ArrayList<>();
		ProjectList project = new ProjectList();

		project.setProjectId(262L);
		project.setProjectName(BLCRM);

		projectList.add(project);

		when(projectRepository.fetchProjects()).thenReturn(projectList);

		projectBaseResponse = tenantManagerService.getAllProjects();

		assertEquals(TenantManagerConstants.SUCCESS, projectBaseResponse.getStatus());
	}

	@Test
	void getStaffDetailsTest() {

		StaffResponse staffResponse;
		StaffEntity staffEntity = new StaffEntity();
		UserEntity userEntity = new UserEntity();

		staffEntity.setCorrelationId("21736765");
		staffEntity.setCreatedBy("abs");
		staffEntity.setStaffId(1L);

		userEntity.setAccountAuthorization("auth");
		userEntity.setUserId(1L);
		userEntity.setProjectId(1L);

		when(staffRepository.findStaffByUserId(1L)).thenReturn(Optional.of(staffEntity));
		when(userRepository.findById(1L)).thenReturn(Optional.of(userEntity));

		staffResponse = tenantManagerService.getStaffDetails(1L);

		assertEquals(TenantManagerConstants.SUCCESS, staffResponse.getStatus());
	}

	@Test
	void getUsersDetailsByListOfUserIdsTEst() {

		UserDetailsResponse userDetailsResponse;

		List<Long> userIds = new ArrayList<>();
		Long projectId = 262L;
		List<StaffEntity> staffEntityList = new ArrayList<>();
		Long id1 = 2L;
		Long id2 = 3L;

		userIds.add(id2);
		userIds.add(id1);

		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setCorrelationId("21736765");
		staffEntity.setCreatedBy("abs");
		staffEntity.setStaffId(1L);
		staffEntityList.add(staffEntity);

		when(staffRepository.findByUserIdIn(userIds, projectId)).thenReturn(staffEntityList);
		when(userRepository.getUserId(staffEntity.getStaffId(), projectId, APPLICATION_TYPE_CP)).thenReturn(1L);

		userDetailsResponse = tenantManagerService.getUsersDetailsByListOfUserIds(userIds, projectId);

		assertEquals(TenantManagerConstants.SUCCESS, userDetailsResponse.getStatus());
	}

	@Test
	void getUsersByActiveRolesFailTest() {

		UserListResponse userListResponse;
		UserPermissionGroupRequest request = new UserPermissionGroupRequest();
		request.setPermissionGroupId(List.of(1L));

		userListResponse = tenantManagerService.getUsersByActiveRoles(request);

		assertEquals(TenantManagerConstants.SUCCESS, userListResponse.getStatus());
	}

	@Test
	void getUsersByActiveRolesTest() {

		UserListResponse userListResponse;
		UserPermissionGroupRequest request = new UserPermissionGroupRequest();
		List<UserEntity> users = new ArrayList<>();
		UserEntity user = new UserEntity();
		List<Long> permissionGroupId = new ArrayList<>();
		ProjectRoleEntity projectRole = new ProjectRoleEntity();

		Long l = 1L;
		Long l2 = 2L;

		permissionGroupId.add(l2);
		permissionGroupId.add(l);

		projectRole.setProjectId(1L);

		request.setPermissionGroupId(permissionGroupId);
		request.setProjectId(1L);
		user.setUserId(1L);
		user.setProjectId(1L);
		users.add(user);

		when(userRepository.getUsersByActiveProjectRoles(ArgumentMatchers.nullable(Long.class),
				ArgumentMatchers.anyLong())).thenReturn(users);
		when(projectRoleRepository.getProjectRoles(ArgumentMatchers.anyLong())).thenReturn(Optional.of(projectRole));

		userListResponse = tenantManagerService.getUsersByActiveRoles(request);

		assertEquals(TenantManagerConstants.SUCCESS, userListResponse.getStatus());
	}

	@Test
	void getTenantTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		TenantBaseResponse gettenantBaseResponse;
		ProjectEntity projectCreated = new ProjectEntity();
		ProjectContactEntity projectContacts = new ProjectContactEntity();
		List<ProjectContactEntity> projectContactsSet = new ArrayList<>();
		ProjectStatusEntity projectStatus = new ProjectStatusEntity();
		List<ProjectStatusEntity> projectStatusSet = new ArrayList<>();

		projectContacts.setContactEmail("vskahd@as.com");
		projectContacts.setContactFirstName("first");
		projectContacts.setContactLastName("last");
		projectContacts.setContactMiddleName("middle");
		projectContacts.setContactPhoneNumber("1234567890");
		projectContacts.setCorrelationId("1234567890");
		projectContacts.setCreatedBy("abc");
		projectContacts.setProjectContactId(1L);
		projectContacts.setProjectId(1L);
		projectContacts.setProjectRole("role");
		projectContacts.setUpdatedBy("abc");
		projectContacts.setUiid("uuid");

		projectContactsSet.add(projectContacts);

		projectStatus.setCorrelationId("123456");
		projectStatus.setCreatedBy("abc");
		projectStatus.setGenericFieldDate1(zdtNow);
		projectStatus.setGenericFieldDate2(zdtNow);
		projectStatus.setGenericFieldDate3(zdtNow);
		projectStatus.setGenericFieldDate4(zdtNow);
		projectStatus.setGenericFieldNumber1(1L);
		projectStatus.setGenericFieldNumber2(1L);
		projectStatus.setGenericFieldNumber3(1L);
		projectStatus.setGenericFieldNumber4(1L);
		projectStatus.setGenericFieldText1("1");
		projectStatus.setGenericFieldText2("2");
		projectStatus.setGenericFieldText3("3");
		projectStatus.setGenericFieldText4("4");
		projectStatus.setProjectId(1L);
		projectStatus.setProjectStatusId(1L);
		projectStatus.setProvisioningStatus("success");
		projectStatus.setUiid("uuid");
		projectStatus.setUpdatedBy("abc");
		projectContactsSet.add(projectContacts);

		projectCreated.setContractId("1234");
		projectCreated.setCorrelationId("123456");
		projectCreated.setUpdatedBy("abc");
		projectCreated.setProjectId(1L);
		projectCreated.setProjectContacts(projectContactsSet);
		projectCreated.setProvisioningStatus(projectStatusSet);

		when(projectRepository.findById(1L)).thenReturn(Optional.of(projectCreated));

		gettenantBaseResponse = tenantManagerService.getTenant(1L);

		assertEquals(TenantManagerConstants.SUCCESS, gettenantBaseResponse.getStatus());
	}

	@Test
	void getTenantsTest() {

		Pageable pageable = PageRequest.of(0, 8);

		PaginatedResponse getAllTenantBaseResponse;

		ProjectStatusEntity projectStatus = new ProjectStatusEntity();
		List<ProjectStatusEntity> projectStatusEntities = new ArrayList<>();

		projectStatus.setCorrelationId("1234");
		projectStatus.setCreatedBy("1234");
		projectStatusEntities.add(projectStatus);

		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setContractId("123");
		projectEntity.setCorrelationId("123456");
		projectEntity.setCountry("country");
		projectEntity.setProjectId(1L);
		ProjectContactEntity projectContact = new ProjectContactEntity();
		projectContact.setProjectId(null);
		List<ProjectContactEntity> projectContactEntities = new ArrayList<>();
		projectContactEntities.add(projectContact);
		projectEntity.setProjectContacts(projectContactEntities);
		projectEntity.setProvisioningStatus(projectStatusEntities);
		List<ProjectEntity> projectList = new ArrayList<>();

		projectList.add(projectEntity);
		Page<ProjectEntity> paginatedProjects = new PageImpl<>(projectList);

		Mockito.when(projectRepository.findAll(any(Pageable.class))).thenReturn(paginatedProjects);

		getAllTenantBaseResponse = tenantManagerService.getTenants(pageable);

		assertEquals(TenantManagerConstants.SUCCESS, getAllTenantBaseResponse.getStatus());
	}

	@Test
	void getTenants_blackListedUserTest() {

		Pageable pageable = PageRequest.of(0, 8);

		PaginatedResponse getAllTenantBaseResponse;

		ProjectStatusEntity projectStatus = new ProjectStatusEntity();
		List<ProjectStatusEntity> projectStatusEntities = new ArrayList<>();

		MarsContext.setUserId("1234");
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1234L);
		userEntity.setProjectId(1L);
		projectStatus.setCorrelationId("1234");
		projectStatus.setCreatedBy("1234");
		projectStatusEntities.add(projectStatus);

		String contractId = "123";
		String correlationId = "123456";
		String country = "country";
		String createdBy = "abc";
		Long projectId = 1L;

		ProjectEntity projectEntity = createProjectEntity(contractId, correlationId, country, createdBy, projectId);
		ProjectContactEntity projectContact = new ProjectContactEntity();
		projectContact.setProjectId(null);
		List<ProjectContactEntity> projectContactEntities = new ArrayList<>();
		projectContactEntities.add(projectContact);
		projectEntity.setProjectContacts(projectContactEntities);
		projectEntity.setProvisioningStatus(projectStatusEntities);

		Mockito.when(userRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(userEntity));
		Mockito.when(projectRepository.findByProjectId(Mockito.anyLong())).thenReturn(Optional.of(projectEntity));

		getAllTenantBaseResponse = tenantManagerService.getTenants(pageable);

		MarsContext.setUserId(null);
		assertEquals(TenantManagerConstants.SUCCESS, getAllTenantBaseResponse.getStatus());
	}

	@Test
	void searchTenantTest() {

		TenantBaseResponse getAllTenantBaseResponse;
		ProjectRequest projectRequest = new ProjectRequest();
		List<ProjectEntity> projectList = new ArrayList<>();

		projectRequest.setContractId("1234");
		projectRequest.setCorrelationId("12345");
		projectRequest.setCountry("country");
		projectRequest.setCreatedBy("abc");
		String contractId = "1234";
		String correlationId = "12345";
		String country = "country";
		String createdBy = "abc";
		Long projectId = 1L;

		ProjectEntity projectEntity = createProjectEntity(contractId, correlationId, country, createdBy, projectId);

		projectList.add(projectEntity);
		MarsContext.initializeContext(null, null, null, null, null, null, null);

		when(projectRepository.findAll(any(ProjectSpecification.class))).thenReturn(projectList);

		getAllTenantBaseResponse = tenantManagerService.searchTenant(projectRequest);

		assertEquals(TenantManagerConstants.SUCCESS, getAllTenantBaseResponse.getStatus());
	}

	private ProjectEntity createProjectEntity(String contractId, String correlationId, String country, String createdBy,
			Long projectId) {

		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setContractId(contractId);
		projectEntity.setCorrelationId(correlationId);
		projectEntity.setCountry(country);
		projectEntity.setCreatedBy(createdBy);
		projectEntity.setProjectId(projectId);

		ProjectContactEntity projectContact = new ProjectContactEntity();
		projectContact.setProjectId(projectId);
		List<ProjectContactEntity> projectContactEntities = new ArrayList<>();
		projectContactEntities.add(projectContact);
		projectEntity.setProjectContacts(projectContactEntities);

		List<ProjectStatusEntity> projectStatusSet = new ArrayList<>();
		ProjectStatusEntity projectStatus = new ProjectStatusEntity();
		projectStatus.setProjectId(projectId);
		projectStatusSet.add(projectStatus);
		projectEntity.setProvisioningStatus(projectStatusSet);

		return projectEntity;
	}

	@Test
	void autoSearchForTeamUserTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		AutoCompleteResponse autoCompleteResponse;
		StaffEntity staffEntity = new StaffEntity();
		List<StaffEntity> staffEntities = new ArrayList<>();
		TeamUserAutoCompleteRequest teamUserAutoCompleteRequest = new TeamUserAutoCompleteRequest();

		teamUserAutoCompleteRequest.setEmail("mail@mail.com");
		teamUserAutoCompleteRequest.setFirstName("name");
		teamUserAutoCompleteRequest.setLastName("lastName");
		teamUserAutoCompleteRequest.setMiddleName("middleName");
		teamUserAutoCompleteRequest.setProjectId(1L);

		staffEntity.setCorrelationId("1234");
		staffEntity.setCreatedBy("abc");
		staffEntity.setCreatedOn(now);
		staffEntity.setDateOfBirth(zdtNow);
		staffEntities.add(staffEntity);

		when(staffRepository.findByFirstName("name")).thenReturn(staffEntities);

		autoCompleteResponse = tenantManagerService.autoSearchForTeamUser(teamUserAutoCompleteRequest);

		assertEquals(TenantManagerConstants.SUCCESS, autoCompleteResponse.getStatus());
	}

	@Test
	void autoSearchForTeamUserScenario1Test() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		AutoCompleteResponse autoCompleteResponse;
		StaffEntity staffEntity = new StaffEntity();
		TeamUserAutoCompleteRequest teamUserAutoCompleteRequest = new TeamUserAutoCompleteRequest();

		teamUserAutoCompleteRequest.setEmail("mail@mail.com");
		teamUserAutoCompleteRequest.setProjectId(1L);

		staffEntity.setCorrelationId("1234");
		staffEntity.setCreatedBy("abc");
		staffEntity.setCreatedOn(now);
		staffEntity.setDateOfBirth(zdtNow);

		when(staffRepository.findByEmail(Mockito.anyString())).thenReturn(Optional.of(staffEntity));

		autoCompleteResponse = tenantManagerService.autoSearchForTeamUser(teamUserAutoCompleteRequest);

		assertEquals(TenantManagerConstants.SUCCESS, autoCompleteResponse.getStatus());
	}

	@Test
	void autoSearchForTeamUserScenario2Test() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		AutoCompleteResponse autoCompleteResponse;
		StaffEntity staffEntity = new StaffEntity();
		TeamUserAutoCompleteRequest teamUserAutoCompleteRequest = new TeamUserAutoCompleteRequest();

		teamUserAutoCompleteRequest.setMaxId("414578");
		teamUserAutoCompleteRequest.setProjectId(1L);

		staffEntity.setCorrelationId("1234");
		staffEntity.setCreatedBy("abc");
		staffEntity.setCreatedOn(now);
		staffEntity.setDateOfBirth(zdtNow);

		when(staffRepository.findByMaxId(Mockito.anyString())).thenReturn(Optional.of(staffEntity));

		autoCompleteResponse = tenantManagerService.autoSearchForTeamUser(teamUserAutoCompleteRequest);

		assertEquals(TenantManagerConstants.SUCCESS, autoCompleteResponse.getStatus());
	}

	@Test
	void getTMUsersDetailsTest() {

		List<UserDetails> userDetailsList = new ArrayList<>();
		when(userRepository.getAllTMUsers()).thenReturn(userDetailsList);

		UserDetailsResponse response = tenantManagerService.getTMUsersDetails();

		assertNotNull(response);
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertEquals(userDetailsList, response.getUserDetails());
	}

	@Test
	void getTMUsersDetailsNegativeTest() {

		when(userRepository.getAllTMUsers()).thenReturn(null);

		UserDetailsResponse response = tenantManagerService.getTMUsersDetails();

		assertNotNull(response);
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getUserDetails());
	}

	@Test
	void autoSearchForTeamUserTestNegative() {

		TeamUserAutoCompleteRequest teamUserAutoCompleteRequest = new TeamUserAutoCompleteRequest();
		AutoCompleteResponse autoCompleteResponse;

		autoCompleteResponse = tenantManagerService.autoSearchForTeamUser(teamUserAutoCompleteRequest);

		assertEquals(TenantManagerConstants.SUCCESS, autoCompleteResponse.getStatus());
	}

	@Test
	void getUsersDetailsByProjectIdTest() {

		Long projectId = 1L;
		UserDetails userDetails = new UserDetails();
		userDetails.setFirstName("firstname");
		userDetails.setLastName("lastName");
		userDetails.setMaxId("414578");
		userDetails.setProjectId(projectId);
		userDetails.setUserId(1L);
		userDetails.setAccountType("accountType");
		List<UserDetails> userDetailsList = new ArrayList<>();
		userDetailsList.add(userDetails);

		when(userRepository.getUsersByProjectId(projectId, "ACTIVE")).thenReturn(userDetailsList);

		UserDetailsResponse userDetailsResponse = tenantManagerService.getUsersDetailsByProjectId(projectId,
				"ACTIVE");

		assertEquals(TenantManagerConstants.SUCCESS, userDetailsResponse.getStatus());
	}

	@Test
	void getUsersDetailsByProjectIdScenario1Test() {

		Long projectId = 1L;
		UserDetails userDetails = new UserDetails();
		userDetails.setFirstName("firstname");
		userDetails.setLastName("lastName");
		userDetails.setMaxId("414578");
		userDetails.setProjectId(projectId);
		userDetails.setUserId(1L);
		userDetails.setAccountType("accountType");
		List<UserDetails> userDetailsList = new ArrayList<>();
		userDetailsList.add(userDetails);

		when(userRepository.getAllUsersByProjectId(projectId)).thenReturn(userDetailsList);

		UserDetailsResponse userDetailsResponse = tenantManagerService.getUsersDetailsByProjectId(projectId, null);

		assertEquals(TenantManagerConstants.SUCCESS, userDetailsResponse.getStatus());
	}

	@Test
	void userWildcardSearchTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TenantBaseResponse baseResponse;
		UserAutoCompleteRequest staff = new UserAutoCompleteRequest();
		StaffEntity staffEnt = new StaffEntity();
		List<StaffEntity> staffEntity = new ArrayList<>();

		staffEnt.setCorrelationId("1234");
		staffEnt.setCreatedBy("abc");
		staffEnt.setCreatedOn(now);
		staffEnt.setDateOfBirth(zdtNow);
		staffEnt.setEmail("mail@mail.com");
		staffEnt.setUpdatedBy("abc");
		staffEnt.setUpdatedOn(now);
		staffEnt.setLastName("lastName");
		staffEnt.setStaffId(1L);
		staffEntity.add(staffEnt);

		staff.setCreatedBy("'abc");
		staff.setMaximusId("257877");
		staff.setProjectId(1L);
		staff.setUserStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE);

		when(staffRepository.findByFirstName(staff.getCreatedBy(), staff.getProjectId())).thenReturn(staffEntity);

		baseResponse = tenantManagerService.userWildcardSearch(staff);

		assertEquals(TenantManagerConstants.SUCCESS, baseResponse.getStatus());
	}

	@Test
	void userWildcardSearchElseTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TenantBaseResponse baseResponse;
		UserAutoCompleteRequest staff = new UserAutoCompleteRequest();
		StaffEntity staffEnt = new StaffEntity();
		List<StaffEntity> staffEntity = new ArrayList<>();

		staffEnt.setCorrelationId("1234");
		staffEnt.setCreatedOn(now);
		staffEnt.setDateOfBirth(zdtNow);
		staffEnt.setEmail("mail@mail.com");
		staffEnt.setUpdatedBy("abc");
		staffEnt.setStaffId(1L);
		staffEnt.setUpdatedOn(now);

		staffEntity.add(staffEnt);

		staff.setMaximusId("257877");
		staff.setProjectId(1L);
		staff.setUserStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE);

		when(staffRepository.findListByMaxIdAndProject(staff.getMaximusId(), staff.getProjectId())).thenReturn(
				staffEntity);

		baseResponse = tenantManagerService.userWildcardSearch(staff);

		assertEquals(TenantManagerConstants.SUCCESS, baseResponse.getStatus());
	}

	@Test
	void getStaffIdTest() {

		Long respId = 12L;

		when(staffRepository.getStaffIdByMaxId("257877")).thenReturn(12L);

		Long id = tenantManagerService.getStaffId("257877");

		assertEquals(respId, id);
	}

	@Test
	void getUserIdTest() {

		Long respId = 12L;
		Long staffId = 1L;
		Long projectId = 2L;

		when(userRepository.getUserId(staffId, projectId, APPLICATION_TYPE_CP)).thenReturn(12L);

		Long id = tenantManagerService.getUserId(staffId, projectId);

		assertEquals(respId, id);
	}

	@Test
	void moveUserToHistoryTable() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		UserEntity user = new UserEntity();
		String id = "257878";

		UserHistory userHistory = new UserHistory();
		StaffEntity staff = new StaffEntity();

		user.setAccountAuthorization("auth");
		user.setAccountType("type");
		user.setCiscoAgentId("1234");
		user.setApplicationType(APPLICATION_TYPE_CP);

		userHistory.setAccountAuthorization("auth");
		userHistory.setAccountType("type");
		userHistory.setApplicationType(APPLICATION_TYPE_CP);

		staff.setCorrelationId("1234");
		staff.setCreatedBy("abc");
		staff.setCreatedOn(now);
		staff.setDateOfBirth(zdtNow);
		staff.setMaxId("257878");
		staff.setEmail("mail@mail.com");

		when(staffRepository.findByMaxId(id)).thenReturn(Optional.of(staff));
		when(userHistoryRepository.save(any(UserHistory.class))).thenReturn(userHistory);

		tenantManagerService.moveUserToHistoryTable(user, id);

		assertEquals(id, staff.getMaxId());
	}

	@Test
	void viewAllTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		StaffSearchResponse response;
		StaffVO staffRequest = new StaffVO();
		staffRequest.setUser(new User());
		Pageable pageable = PageRequest.of(0, 8);

		StaffEntity staff = new StaffEntity();

		staff.setCorrelationId("1234");
		staff.setCreatedBy("abc");
		staff.setCreatedOn(now);
		staff.setDateOfBirth(zdtNow);
		staff.setMaxId("257878");
		staff.setEmail("mail@mail.com");

		List<StaffEntity> staffList = new ArrayList<>();
		Page<StaffEntity> paginatedResponse = new PageImpl<>(staffList);

		when(staffRepository.findAll(any(StaffSpecification.class), any(Pageable.class))).thenReturn(paginatedResponse);

		response = tenantManagerService.viewAll(staffRequest, pageable);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void getProjectApproversTest() {

		ProjectEntity projectEntity = new ProjectEntity();
		ProjectContactEntity projectContact = new ProjectContactEntity();
		List<ProjectContactEntity> projectContacts = new ArrayList<>();

		projectContact.setContactEmail("mail@mail.com");
		projectContact.setContactFirstName("firstName");
		projectContact.setContactLastName("lastName");
		projectContact.setProjectRole("Account Approver");
		projectContacts.add(projectContact);

		projectEntity.setContractId("123");
		projectEntity.setCorrelationId("123456");
		projectEntity.setCountry("country");
		projectEntity.setProjectId(1L);
		projectEntity.setProjectContacts(projectContacts);

		when(projectRepository.findById(2L)).thenReturn(Optional.of(projectEntity));

		tenantManagerService.getProjectApprovers(2L);

		assertEquals("Account Approver", projectContact.getProjectRole());
	}

	@Test
	void getUserDisplayNamesTestWithUserId() {

		UserInfo userInfo = new UserInfo();
		userInfo.setUserId(1L);
		when(userRepository.getUserInfoByUserId(Mockito.anyLong())).thenReturn(Optional.of(userInfo));
		UserInfoRequest userInfoRequest = new UserInfoRequest();
		userInfoRequest.setUserId(1L);

		UserDisplayNameResponse response = tenantManagerService.getUserDisplayNames(userInfoRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void getUserDisplayNameWithProjectNameAndFirstName() {

		UserInfo userInfo = new UserInfo();
		userInfo.setUserId(1L);
		when(userRepository.getUserInfo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
				.thenReturn(Optional.of(userInfo));
		UserInfoRequest userInfoRequest = new UserInfoRequest();
		userInfoRequest.setFirstName("pragati");
		userInfoRequest.setProjectName("TM340369");

		UserDisplayNameResponse response = tenantManagerService.getUserDisplayNames(userInfoRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void getUserDisplayNameWithNegativeScenario() {

		UserDisplayNameResponse response = tenantManagerService.getUserDisplayNames(null);

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

	@Test
	void getStaffDetailsTestNegative() {

		StaffResponse staffResponse = tenantManagerService.getStaffDetails(1L);

		assertEquals(TenantManagerConstants.FAIL, staffResponse.getStatus());
	}

	@Test
	void saveTenantElsePartTest() {

		String testFirstName = "John";
		String testLastName = "Doe";
		String testEmail = "john.doe@example.com";

		// Prepare initial ProjectRequest and ProjectEntity
		ProjectRequest projectRequest = new ProjectRequest();
		projectRequest.setProjectId(1L);
		projectRequest.setProjectName("projectName");
		ProjectStatus projectStatus = new ProjectStatus();
		projectStatus.setProjectId(1L);
		projectRequest.setProjectStatus(projectStatus);

		ProjectEntity projectEntity = createProjectEntity(null, null, null, "Soumya", 1L);
		projectEntity.setCreatedOn(new Date());
		projectEntity.setUpdatedBy("Soumya");
		projectEntity.setProjectName("projectName");

		List<ProjectContactEntity> projectContactEntities = new ArrayList<>();
		ProjectContactEntity projectContactEntity = new ProjectContactEntity();
		projectContactEntity.setProjectContactId(1L);
		projectContactEntities.add(projectContactEntity);
		projectEntity.setProjectContacts(projectContactEntities);

		// First call: one contact
		List<ProjectContact> projectContactList = new ArrayList<>();
		ProjectContact projectContact1 = new ProjectContact();
		projectContact1.setProjectContactId(1L);
		projectContact1.setContactFirstName(testFirstName);
		projectContact1.setContactLastName(testLastName);
		projectContact1.setContactEmail(testEmail);
		projectContactList.add(projectContact1);
		projectRequest.setProjectContact(projectContactList);

		when(projectRepository.findById(projectRequest.getProjectId())).thenReturn(Optional.of(projectEntity));

		TenantBaseResponse response1 = tenantManagerService.saveTenant(projectRequest, "traceId");
		assertNotNull(response1);
		assertNotEquals("FAIL", response1.getStatus(), "First save should not fail");

		// Second call: add a duplicate email with a different contact ID
		ProjectContact projectContact2 = new ProjectContact();
		projectContact2.setProjectContactId(2L);
		projectContact2.setContactFirstName(testFirstName);
		projectContact2.setContactLastName(testLastName);
		projectContact2.setContactEmail(testEmail);
		List<ProjectContact> projectContactList2 = new ArrayList<>(projectContactList);
		projectContactList2.add(projectContact2);
		projectRequest.setProjectContact(projectContactList2);

		TenantBaseResponse response2 = tenantManagerService.saveTenant(projectRequest, "traceId");
		assertNotNull(response2);
		assertEquals("FAIL", response2.getStatus().toUpperCase(), "Should fail due to duplicate email");
		assertNotNull(response2.getErrorResponse());
		assertTrue(response2.getErrorResponse().getErrorMessage().contains("already exists"));
	}

	@Test
	void duplicateProjectCreationTest() {
		// Arrange
		ProjectRequest projectRequest1 = new ProjectRequest();
		projectRequest1.setProjectId(1L);
		projectRequest1.setProjectName("projectName");
		projectRequest1.setProgramName("programName");
		projectRequest1.setState("CA");
		ProjectStatus projectStatus1 = new ProjectStatus();
		projectStatus1.setProjectId(1L);
		projectRequest1.setProjectStatus(projectStatus1);

		ProjectRequest projectRequest2 = new ProjectRequest();
		projectRequest2.setProjectId(null);
		projectRequest2.setProjectName("projectName");
		projectRequest2.setProgramName("programName");
		projectRequest2.setState("CA");
		ProjectStatus projectStatus2 = new ProjectStatus();
		projectStatus2.setProjectId(null);
		projectRequest2.setProjectStatus(projectStatus2);

		List<ProjectEntity> emptyList = new ArrayList<>();
		List<ProjectEntity> existingProjectList = new ArrayList<>();
		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setProjectId(2L);
		existingProjectList.add(projectEntity);

		when(projectRepository.findByProjectNameAndProgramNameAndState(Mockito.anyString(), Mockito.anyString(),
				Mockito.anyString())).thenReturn(emptyList) // First call: no duplicate
				.thenReturn(existingProjectList); // Second call: duplicate

		// Act
		TenantBaseResponse response1 = tenantManagerService.saveTenant(projectRequest1, "traceId");
		TenantBaseResponse response2 = tenantManagerService.saveTenant(projectRequest2, "traceId");

		// Assert
		assertNull(response1.getErrorResponse(), "First save should not have error");
		assertNotNull(response2.getErrorResponse(), "Second save should have error due to duplicate");
		assertEquals(TenantManagerConstants.FAIL, response2.getStatus());
		assertTrue(response2.getErrorResponse().getErrorMessage().contains("exist"),
				"Error message should indicate duplicate record");
	}

}

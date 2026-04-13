package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.contract.StaffResponse;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.contract.StaffSearchResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TMUserResponse;
import com.mars.tenantmanager.contract.TeamUser;
import com.mars.tenantmanager.contract.TeamUserAutoCompleteRequest;
import com.mars.tenantmanager.contract.TeamUserResponse;
import com.mars.tenantmanager.contract.TeamUserSaveRequest;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserActivityDetailsVO;
import com.mars.tenantmanager.contract.UserDetailsResponse;
import com.mars.tenantmanager.contract.UserDisplayNameResponse;
import com.mars.tenantmanager.contract.UserIdList;
import com.mars.tenantmanager.contract.UserInfoRequest;
import com.mars.tenantmanager.contract.UserInfoResponse;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserModel;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.services.TenantManagerService;
import com.mars.tenantmanager.services.UserServicesImpl;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class UserRestControllerTest {

	@InjectMocks
	private UserRestController userRestController;

	@Mock
	private TenantManagerService tenantManagerService;

	@Mock
	private ConversionUtility conversionUtility;

	@Mock
	private ADAuthentication authentication;

	@Mock
	private UserServicesImpl userServices;

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(userRestController).build();
	}

	@Test
	void saveProjectHolidays() throws Exception {

		StaffVO staffRequest = new StaffVO();

		mockMvc.perform(put("/mars/tm/project/user").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(staffRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void saveStaff() throws Exception {

		StaffVO staffRequest = new StaffVO();

		mockMvc.perform(post("/mars/tm/project/user").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(staffRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void createTeamUser() throws Exception {

		TeamUserSaveRequest teamUserSaveRequest = new TeamUserSaveRequest();

		mockMvc.perform(put("/mars/tm/project/teamUser").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(teamUserSaveRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTenantManagerUserByUserId() throws Exception {

		UserIdList userIdList = new UserIdList();

		mockMvc.perform(put("/mars/tm/project/teamUser").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(userIdList))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getStaffDetailsByUserId() throws Exception {

		StaffResponse response = new StaffResponse();

		when(tenantManagerService.getStaffDetails(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/project/user/{userId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void autoSearchForTeamUser() throws Exception {

		TeamUserAutoCompleteRequest teamUserAutoCompleteRequest = new TeamUserAutoCompleteRequest();

		mockMvc.perform(post("/mars/tm/project/teamuserautocomplete").contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(teamUserAutoCompleteRequest))).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void getStaff() throws Exception {

		StaffVO staff = new StaffVO();

		when(tenantManagerService.viewStaff(ArgumentMatchers.anyLong(), ArgumentMatchers.anyLong())).thenReturn(staff);

		mockMvc.perform(get("/mars/tm/project/user/{staffId}/{projectId}", 1L, 1L)).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void deleteStaff() throws Exception {

		StaffSaveResponse response = new StaffSaveResponse();

		mockMvc.perform(post("/mars/tm/project/users/delete").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTenantManagerUserByUserIdTest() throws Exception {

		TMUserResponse response = new TMUserResponse();

		mockMvc.perform(post("/mars/tm/project/tmuser").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTenantManagerUser() throws Exception {

		User response = new User();

		when(tenantManagerService.getTenantManagerUser("257878")).thenReturn(response);

		mockMvc.perform(get("/mars/tm/project/tenantmanager/user/{maxId}", "257878")).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void fetchActiveUsers() throws Exception {

		ActiveUserResponse response = new ActiveUserResponse();

		mockMvc.perform(post("/mars/tm/project/activeusers").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getProject() throws Exception {

		UserInfoResponse response = new UserInfoResponse();
		UserInfoRequest userInfoRequest = new UserInfoRequest();

		when(tenantManagerService.getUserByInfo(userInfoRequest)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/project/userinfo").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getActiveTeams() throws Exception {

		UserListResponse response = new UserListResponse();

		mockMvc.perform(post("/mars/tm/project/teams/activeteams").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getUsersActiveRole() throws Exception {

		UserListResponse response = new UserListResponse();

		mockMvc.perform(post("/mars/tm/project/users/permissiongroup").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void autoComplete() throws Exception {

		TenantBaseResponse response = new TenantBaseResponse();

		mockMvc.perform(post("/mars/tm/project/users/autocomplete").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void userActivityTracking() throws Exception {

		BaseResponse response = new BaseResponse();
		UserActivityDetailsVO userActivityVO = new UserActivityDetailsVO();

		when(tenantManagerService.storeUserActivity(userActivityVO)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/project/useractivity").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(response))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getUserDisplayNameTest() throws Exception {

		UserDisplayNameResponse userDisplayNameResponse = new UserDisplayNameResponse();
		UserInfoRequest userInfoRequest = new UserInfoRequest();

		when(tenantManagerService.getUserDisplayNames(userInfoRequest)).thenReturn(userDisplayNameResponse);

		mockMvc.perform(post("/mars/tm/project/user/displayname").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(userInfoRequest))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void createStaffTest() {

		StaffSaveResponse staffSaveResponse = new StaffSaveResponse();
		StaffVO staffVO = new StaffVO();
		staffVO.setEmail("prem@maximus.com");
		staffVO.setFirstName("prem");

		when(userServices.saveStaff(staffVO, null, null)).thenReturn(staffSaveResponse);

		StaffSaveResponse response = userRestController.createStaff(staffVO, new HashMap<>());

		assertSame(staffSaveResponse, response);
	}

	@Test
	void saveStaffTest() throws Exception {

		StaffSaveResponse staffSaveResponse = new StaffSaveResponse();
		StaffVO staffVO = new StaffVO();
		staffVO.setEmail("prem@maximus.com");
		staffVO.setFirstName("prem");

		when(userServices.saveStaff(staffVO, null, null)).thenReturn(staffSaveResponse);

		mockMvc.perform(post("/mars/tm/project/user").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(staffVO))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getStaffListTest() {

		StaffSearchResponse staffSearchResponse = new StaffSearchResponse();
		staffSearchResponse.setStatus("ACTIVE");
		StaffVO staffVO = new StaffVO();
		staffVO.setEmail("prem@maximus.com");
		staffVO.setFirstName("prem");
		Pageable pageable = PageRequest.of(0, 8);

		when(tenantManagerService.viewAll(staffVO, pageable)).thenReturn(staffSearchResponse);

		StaffSearchResponse response = userRestController.getStaffList(staffVO, pageable);

		assertSame(staffSearchResponse, response);
	}

	@Test
	void getUsersDetailsByListOfUserIdsTest() {

		UserDetailsResponse userDetailsResponse = new UserDetailsResponse();
		userDetailsResponse.setStatus("ACTIVE");

		Map<String, List<Long>> useIds = new HashMap<>();
		List<Long> listUserIds = new ArrayList<>();
		listUserIds.add(1L);
		useIds.put("one", listUserIds);

		when(tenantManagerService.getUsersDetailsByListOfUserIds(Mockito.any(), Mockito.any())).thenReturn(
				userDetailsResponse);

		UserDetailsResponse response = userRestController.getUsersDetailsByListOfUserIds(useIds, 1L);

		assertSame(userDetailsResponse, response);
	}

	@Test
	void getUsersDetailsByProjectId() throws Exception {

		mockMvc.perform(get("/mars/tm/project/user/details/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());

		mockMvc.perform(get("/mars/tm/project/user/details/{projectId}/{status}", 1L, "ACTIVE"))
				.andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getTenantManagerUserTest() throws Exception {

		User user = new User();
		user.setUserId(1L);

		when(tenantManagerService.getTenantManagerUser(Mockito.anyString())).thenReturn(user);

		mockMvc.perform(get("/mars/tm/project/tenantmanager/user/{maxId}", "maxId")).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void validateStaffTest() {

		MUser mUser = new MUser();
		mUser.setStatus("ACTIVE");
		mUser.setFirstName("pragati");
		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);
		List<StaffEntity> staffList = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);

		List<UserEntity> userList = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setProjectId(1L);
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(1L);
		userList.add(userEntity);

		staffEntity.setUsersList(userList);
		staffList.add(staffEntity);
		when(tenantManagerService.getStaffList(Mockito.anyString())).thenReturn(staffList);
		when(tenantManagerService.isUserExists(Mockito.anyList(), Mockito.anyLong())).thenReturn(true);
		when(tenantManagerService.matches(Mockito.any(), Mockito.anyLong())).thenReturn(true);

		when(conversionUtility.getUserFromStaff(Mockito.any())).thenReturn(userList);

		MUser user1 = userRestController.validateStaff("maxId", 1L);

		assertEquals(TenantManagerConstants.SUCCESS, user1.getStatus());
	}

	@Test
	void validateStaffTestWithStatusAsActive() {

		MUser mUser = new MUser();
		mUser.setStatus("ACTIVE");
		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);
		List<StaffEntity> staffList = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);

		List<UserEntity> userList = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setProjectId(1L);
		userEntity.setUserStatus("ACTIVE");
		userEntity.setProjectId(1L);
		userList.add(userEntity);

		staffEntity.setUsersList(userList);
		staffList.add(staffEntity);
		when(tenantManagerService.getStaffList(Mockito.anyString())).thenReturn(staffList);
		when(tenantManagerService.isUserExists(Mockito.anyList(), Mockito.anyLong())).thenReturn(true);
		when(tenantManagerService.matches(Mockito.any(), Mockito.anyLong())).thenReturn(true);

		when(conversionUtility.getUserFromStaff(Mockito.any())).thenReturn(userList);

		MUser user1 = userRestController.validateStaff("maxId", 1L);

		assertEquals(TenantManagerConstants.FAIL, user1.getStatus());
	}

	@Test
	void validateStaffTestWithStatusAsInActive() {

		MUser mUser = new MUser();
		mUser.setStatus("ACTIVE");
		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);
		List<StaffEntity> staffList = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);

		List<UserEntity> userList = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setProjectId(1L);
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(1L);
		userList.add(userEntity);

		staffEntity.setUsersList(userList);
		staffList.add(staffEntity);
		when(tenantManagerService.getStaffList(Mockito.anyString())).thenReturn(staffList);
		when(tenantManagerService.isUserExists(Mockito.anyList(), Mockito.anyLong())).thenReturn(true);
		when(tenantManagerService.matches(Mockito.any(), Mockito.anyLong())).thenReturn(true);

		when(conversionUtility.getUserFromStaff(Mockito.any())).thenReturn(userList);

		MUser user1 = userRestController.validateStaff("maxId", 1L);

		assertEquals(TenantManagerConstants.FAIL, user1.getStatus());
	}

	@Test
	void validateStaffWithStaffAndUserAsNull() {

		List<StaffEntity> staffList = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffList.add(staffEntity);

		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(null);
		when(tenantManagerService.getStaffList(Mockito.anyString())).thenReturn(staffList);
		when(tenantManagerService.isUserExists(Mockito.anyList(), Mockito.anyLong())).thenReturn(true);
		when(tenantManagerService.matches(Mockito.any(), Mockito.anyLong())).thenReturn(true);

		MUser user1 = userRestController.validateStaff("maxId", 1L);

		assertEquals(TenantManagerConstants.SUCCESS, user1.getStatus());
	}

	@Test
	void getTeamUserInfoBySuperVisor() {

		TeamUser teamuser = new TeamUser(1L, "test");
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		teamuser.addUser(userModel);
		TeamUserResponse teamUserList = new TeamUserResponse();
		teamUserList.setTeamUsers(Collections.singletonList(teamuser));

		when(userServices.getTeamUserInfoBySupervisor(Mockito.anyLong())).thenReturn(teamUserList);

		TeamUserResponse teamUsersList = userRestController.getTeamUserInfoBySupervisor(1L);

		assertSame(teamUsersList, teamUserList);
	}

	@Test
	void validateStaff_matchesIsFalse() {

		MUser mUser = new MUser();
		mUser.setStatus("ACTIVE");
		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);

		List<StaffEntity> staffList = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffList.add(staffEntity);

		when(tenantManagerService.getStaffList(Mockito.anyString())).thenReturn(staffList);
		when(tenantManagerService.isUserExists(Mockito.anyList(), Mockito.anyLong())).thenReturn(true);
		// This is the key: matches returns false
		when(tenantManagerService.matches(Mockito.any(), Mockito.anyLong())).thenReturn(false);

		MUser result = userRestController.validateStaff("maxId", 1L);

		// The user should be unchanged, no validationList added
		assertEquals("ACTIVE", result.getStatus());
		assertNull(result.getValidationList());
	}

	@Test
	void getUsersDetailsByProjectId1_statusIsNull() {

		UserDetailsResponse userDetailsResponse = new UserDetailsResponse();
		when(tenantManagerService.getUsersDetailsByProjectId(1L, null)).thenReturn(userDetailsResponse);

		UserDetailsResponse response = userRestController.getUsersDetailsByProjectId1(1L, null);

		assertSame(userDetailsResponse, response);
	}

	@Test
	void getTMUsersDetailsTest() throws Exception {

		UserDetailsResponse userDetailsResponse = new UserDetailsResponse();
		when(tenantManagerService.getTMUsersDetails()).thenReturn(userDetailsResponse);

		mockMvc.perform(get("/mars/tm/project/user/details/tenantmanager")).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void userStatus_activeStatus_nullFirstName_linkedToProject() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName(null);
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("ACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertEquals(TenantManagerConstants.STAFF_VALIDATION_CODE_1, validation.getValidationErrorCode());
		assertEquals(TenantManagerConstants.FAIL, user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nullFirstName_linkedToProject() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName(null);
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertEquals(TenantManagerConstants.STAFF_VALIDATION_CODE_2, validation.getValidationErrorCode());
		assertEquals(TenantManagerConstants.FAIL, user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nonNullFirstName_linkedToProject_projectIdMatches() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("John");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(2L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 2L);

		assertEquals(TenantManagerConstants.SUCCESS, user.getStatus());
	}

	@Test
	void userStatus_linkedToProjectFalse_noEffect() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName(null);
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("ACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, false, user, staff, 1L);

		assertNull(validation.getValidationErrorCode());
		assertNull(user.getStatus());
	}

	@Test
	void userStatus_activeStatus_nonNullFirstName_linkedToProject() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("John");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("ACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertNull(validation.getValidationErrorCode());
		assertNull(user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nonNullFirstName_linkedToProject_projectIdDoesNotMatch() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("John");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(99L); // Not matching
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertNull(user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nullFirstName_notLinkedToProject() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName(null);
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, false, user, staff, 1L);

		assertNull(validation.getValidationErrorCode());
		assertNull(user.getStatus());
	}

	@Test
	void userStatus_otherStatus_nullFirstName_linkedToProject() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName(null);
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("OTHER"); // Not ACTIVE or INACTIVE
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertNull(validation.getValidationErrorCode());
		assertNull(user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nonNullFirstName_linkedToProject_projectIdNotMatch() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("Jane");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(2L); // Not matching
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertNull(user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nonNullFirstName_linkedToProject_projectIdDoesNotMatch_lastIfNotTaken() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("Alex");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(999L); // Not matching projectId
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertNull(user.getStatus());
	}

	@Test
	void userStatus_notInactiveStatus_nonNullFirstName_linkedToProject_projectIdMatches() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("Alex");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("ACTIVE"); // Not INACTIVE
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertNull(user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nullFirstName_linkedToProject_projectIdMatches() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName(null); // Null first name
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, true, user, staff, 1L);

		assertEquals(TenantManagerConstants.FAIL, user.getStatus());
	}

	@Test
	void userStatus_inactiveStatus_nonNullFirstName_notLinkedToProject_projectIdMatches() {

		ValidationError validation = new ValidationError();
		MUser user = new MUser();
		user.setFirstName("Alex");
		StaffEntity staff = new StaffEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserStatus("INACTIVE");
		userEntity.setProjectId(1L);
		List<UserEntity> userEntities = List.of(userEntity);
		when(conversionUtility.getUserFromStaff(staff)).thenReturn(userEntities);

		userRestController.userStatus(validation, false, user, staff, 1L);

		assertNull(user.getStatus());
	}

}

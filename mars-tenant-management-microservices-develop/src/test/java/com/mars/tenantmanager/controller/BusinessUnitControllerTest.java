package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.BusinessDaysResponse;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitListVO;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.CommonResponse;
import com.mars.tenantmanager.contract.TeamCombinedVO;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamResponse;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.TeamsIdNamesInfo;
import com.mars.tenantmanager.contract.TeamsIdNamesResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.services.BusinessUnitService;
import com.mars.tenantmanager.services.TeamService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class BusinessUnitControllerTest {

	@InjectMocks
	private BusinessUnitController controller;

	@Mock
	private TeamService teamService;

	@Mock
	private BusinessUnitService businessService;

	@Test
	void getUnitsByProjectIdTest() {

		BusinessUnitBaseResponse mockResponse = getBusinessUnitBaseResponse();

		when(businessService.getBusinessUnitByProject(Mockito.anyLong())).thenReturn(mockResponse);

		BusinessUnitBaseResponse response = controller.getUnitsByProjectId(1L);

		assertSame(mockResponse, response);
	}

	@Test
	void getUnitsForTeamByProjectIdTest() {

		BusinessUnitBaseResponse businessUnitBaseResponse = getBusinessUnitBaseResponse();
		when(businessService.getBusinessUnitForTeamByProject(Mockito.anyLong())).thenReturn(businessUnitBaseResponse);

		BusinessUnitBaseResponse response = controller.getUnitsForTeamByProjectId(1L);

		assertSame(businessUnitBaseResponse, response);
	}

	@Test
	void createOrUpdateBusinessUnit_valid_test() {

		BusinessUnitBaseResponse expectedBaseResponse = getBusinessUnitBaseResponse();
		BusinessUnitVO businessUnitVO = new BusinessUnitVO();

		Map<String, String> headers = new HashMap<>();
		headers.put(TenantManagerConstants.X_B3_TRACEID, "testTraceId");

		when(businessService.createOrUpdateBusinessUnit(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(
				expectedBaseResponse);

		ResponseEntity<BusinessUnitBaseResponse> actualResponse = controller.createOrUpdateBusinessUnit(businessUnitVO,
				headers);

		assertEquals(expectedBaseResponse, actualResponse.getBody());
		assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
	}

	@Test
	void createOrUpdateBusinessUnit_nullError_test() {

		BusinessUnitBaseResponse expectedBaseResponse = getBusinessUnitBaseResponse();
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		expectedBaseResponse.setErrorResponse(errResponse);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		Map<String, String> headers = new HashMap<>();
		headers.put(TenantManagerConstants.X_B3_TRACEID, "testTraceId");

		when(businessService.createOrUpdateBusinessUnit(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(
				expectedBaseResponse);

		ResponseEntity<BusinessUnitBaseResponse> actualResponse = controller.createOrUpdateBusinessUnit(businessUnitVO,
				headers);

		assertEquals(expectedBaseResponse, actualResponse.getBody());
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, actualResponse.getStatusCode());
	}

	@Test
	void createOrUpdateBusinessUnit_notFound_test() {

		BusinessUnitBaseResponse expectedBaseResponse = getBusinessUnitBaseResponse();
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.BUSINESS_UNIT_NOT_FOUND);
		expectedBaseResponse.setErrorResponse(errResponse);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		Map<String, String> headers = new HashMap<>();
		headers.put(TenantManagerConstants.X_B3_TRACEID, "testTraceId");

		when(businessService.createOrUpdateBusinessUnit(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(
				expectedBaseResponse);

		ResponseEntity<BusinessUnitBaseResponse> actualResponse = controller.createOrUpdateBusinessUnit(businessUnitVO,
				headers);

		assertEquals(expectedBaseResponse, actualResponse.getBody());
		assertEquals(HttpStatus.NOT_FOUND, actualResponse.getStatusCode());
	}

	@Test
	void createOrUpdateBusinessUnit_unprocessable_test() {

		BusinessUnitBaseResponse expectedBaseResponse = getBusinessUnitBaseResponse();
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.BUSINESS_RECORD_EXISTED);
		expectedBaseResponse.setErrorResponse(errResponse);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		Map<String, String> headers = new HashMap<>();
		headers.put(TenantManagerConstants.X_B3_TRACEID, "testTraceId");

		when(businessService.createOrUpdateBusinessUnit(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(
				expectedBaseResponse);

		ResponseEntity<BusinessUnitBaseResponse> actualResponse = controller.createOrUpdateBusinessUnit(businessUnitVO,
				headers);

		assertEquals(expectedBaseResponse, actualResponse.getBody());
		assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, actualResponse.getStatusCode());
	}

	@Test
	void createOrUpdateBusinessUnit_serverError_test() {

		BusinessUnitBaseResponse expectedBaseResponse = getBusinessUnitBaseResponse();
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.ERROR_CODE_DATABASE);
		expectedBaseResponse.setErrorResponse(errResponse);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		Map<String, String> headers = new HashMap<>();
		headers.put(TenantManagerConstants.X_B3_TRACEID, "testTraceId");

		when(businessService.createOrUpdateBusinessUnit(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(
				expectedBaseResponse);

		ResponseEntity<BusinessUnitBaseResponse> actualResponse = controller.createOrUpdateBusinessUnit(businessUnitVO,
				headers);

		assertEquals(expectedBaseResponse, actualResponse.getBody());
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, actualResponse.getStatusCode());
	}

	@Test
	void getTeamsByProjectIdTest() {

		TeamResponse teamResponse = getTeamResponse();

		when(teamService.getTeamsByProjectAndBusinessUnit(Mockito.anyLong(), Mockito.any())).thenReturn(teamResponse);

		TeamResponse response = controller.getTeamsByProjectId(1L, 2L);

		assertSame(teamResponse, response);
	}

	@Test
	void getTeamsByProjectIdTestWithBusinessIdAs0() {

		TeamResponse teamResponse = getTeamResponse();
		when(teamService.getTeamsByProjectAndBusinessUnit(Mockito.anyLong(), Mockito.any())).thenReturn(teamResponse);

		TeamResponse response = controller.getTeamsByProjectId(1L, 0L);

		verify(teamService).getTeamsByProjectAndBusinessUnit(1L, null);
		verify(teamService, never()).getTeamsByProjectAndBusinessUnit(Mockito.anyLong(), Mockito.anyLong());

		assertSame(teamResponse, response);
	}

	@Test
	void createTeamsTest() {

		TeamResponse teamResponse = getTeamResponse();
		TeamRequest teamVO = new TeamRequest();
		Map<String, String> headers = new HashMap<>();

		when(teamService.createTeam(Mockito.any(), Mockito.any())).thenReturn(teamResponse);

		TeamResponse response = controller.createTeams(teamVO, headers);

		assertSame(teamResponse, response);
	}

	@Test
	void getActiveBusinessNamesTest() {

		UserListResponse userListResponse = getUserListResponse();
		UserPermissionGroupRequest request = getUserPermissionGroupRequest();

		when(businessService.getActiveBusinessNames(Mockito.any())).thenReturn(userListResponse);

		UserListResponse response = controller.getActiveBusinessNames(request);

		assertSame(userListResponse, response);
	}

	@Test
	void getActiveBusinessUnitsAndTeamsTest() {

		ActiveUserResponse activeUserResponse = getActiveUserResponse();
		Map<String, List<Long>> taskTypeIds = new HashMap<>();
		taskTypeIds.put("taskIds", Arrays.asList(1L, 2L));

		when(businessService.getActiveBusinessUnitsAndTeams(Mockito.any())).thenReturn(activeUserResponse);

		ActiveUserResponse response = controller.getActiveBusinessUnitsAndTeams(taskTypeIds);

		assertSame(activeUserResponse, response);
	}

	@Test
	void getTeamIdsByUserIDTest() {

		TeamsIdNamesResponse teamsIdNamesResponse = getTeamsIdNamesResponse();
		when(teamService.getTeamIdsByUserId(Mockito.anyLong())).thenReturn(teamsIdNamesResponse);

		TeamsIdNamesResponse response = controller.getTeamIdsByUserID(1L);

		assertSame(teamsIdNamesResponse, response);
	}

	@Test
	void saveBusinessDaysTest() {

		BusinessDaysResponse businessDaysResponse = getBusinessDaysResponse();

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		List<BusinessDaysVO> businessDaysVOList = new ArrayList<>();
		businessDaysVOList.add(businessDaysVO);
		Map<String, String> headers = new HashMap<>();

		when(businessService.saveBusinessDays(Mockito.any(), Mockito.any())).thenReturn(businessDaysResponse);

		BusinessDaysResponse response = controller.saveBusinessDays(businessDaysVOList, headers);

		assertSame(businessDaysResponse, response);
	}

	@Test
	void getBusinessDaysTest() {

		BusinessDaysResponse businessDaysResponse = getBusinessDaysResponse();

		when(businessService.getBusinessDays(Mockito.anyLong())).thenReturn(businessDaysResponse);

		BusinessDaysResponse response = controller.getBusinessDays(1L);

		assertSame(businessDaysResponse, response);
	}

	private BusinessDaysVO getBusinessDaysVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		businessDaysVO.setBusinessDaysId(1L);
		businessDaysVO.setProjectId(1L);
		businessDaysVO.setBusinessDayName(null);
		businessDaysVO.setStartDate(ldNow);
		businessDaysVO.setEndDate(ldNow.plusDays(10));
		businessDaysVO.setTaskIndicator(true);
		businessDaysVO.setSrIndicator(false);
		businessDaysVO.setCreatedOn(zdtNow);
		businessDaysVO.setCreatedBy("user");
		businessDaysVO.setUpdatedBy(null);
		businessDaysVO.setUpdatedOn(null);

		return businessDaysVO;
	}

	private BusinessDaysResponse getBusinessDaysResponse() {

		BusinessDaysResponse businessDaysResponse = new BusinessDaysResponse();
		businessDaysResponse.setBusinessDays(List.of(getBusinessDaysVO()));
		businessDaysResponse.setData(getBusinessDaysVO());
		businessDaysResponse.setErrorResponse(null);
		businessDaysResponse.setStatus(null);
		businessDaysResponse.setValidationList(null);

		return businessDaysResponse;
	}

	private TeamsIdNamesResponse getTeamsIdNamesResponse() {

		TeamsIdNamesResponse teamsIdNamesResponse = new TeamsIdNamesResponse();

		TeamsIdNamesInfo teamsIdNamesInfo = getTeamsIdNamesInfo();
		List<TeamsIdNamesInfo> data = new ArrayList<>();
		data.add(teamsIdNamesInfo);
		teamsIdNamesResponse.setData(data);
		teamsIdNamesResponse.setErrorResponse(null);
		teamsIdNamesResponse.setStatus(null);
		teamsIdNamesResponse.setValidationList(null);

		return teamsIdNamesResponse;
	}

	private TeamsIdNamesInfo getTeamsIdNamesInfo() {

		TeamsIdNamesInfo teamsIdNamesInfo = new TeamsIdNamesInfo();
		teamsIdNamesInfo.setTeamId(1L);
		teamsIdNamesInfo.setTeamName("test");

		return teamsIdNamesInfo;
	}

	private ActiveUserResponse getActiveUserResponse() {

		ActiveUserResponse activeUserResponse = new ActiveUserResponse();
		activeUserResponse.setCommonResponse(List.of(getCommonResponse()));
		activeUserResponse.setCommonTeamResponse(List.of(getCommonResponse()));

		return activeUserResponse;
	}

	private CommonResponse getCommonResponse() {

		CommonResponse commonResponse = new CommonResponse();
		commonResponse.setValue("response");
		commonResponse.setId(1L);

		return commonResponse;
	}

	private UserPermissionGroupRequest getUserPermissionGroupRequest() {

		UserPermissionGroupRequest userPermissionGroupRequest = new UserPermissionGroupRequest();
		userPermissionGroupRequest.setProjectId(1L);
		userPermissionGroupRequest.setPermissionGroupId(Arrays.asList(1L, 2L));

		return userPermissionGroupRequest;
	}

	private UserListResponse getUserListResponse() {

		UserListResponse userListResponse = new UserListResponse();
		User user = getUser();

		userListResponse.setUsers(List.of(user));
		userListResponse.setTeamNames(Arrays.asList("test", "service"));
		userListResponse.setBusinessNames(List.of("back office"));

		return userListResponse;
	}

	private User getUser() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		User user = new User();
		user.setProjectId(1L);
		user.setUserId(1234L);
		user.setAccountType(null);
		user.setAccountAuthorization(null);
		user.setAccountAuthorizationdate(ldNow);
		user.setOverrideAuthorization(null);
		user.setOverrideAuthorizationReason(null);
		user.setReasonPHIAccess(null);
		user.setReactivateReason(null);
		user.setRequirePHIAccess(null);
		user.setReasonPIIAccess(null);
		user.setRequirePIIAccess(null);
		user.setStaffId(1L);
		user.setInactivateReason(null);
		user.setInactivateImmediately(false);
		user.setReactivateReason("hire");
		user.setStartDate(ldNow);
		user.setEndDate(ldNow);
		user.setUserStatus("active");
		user.setCiscoAgentId("agentId");
		user.setUserProjectRole(null);
		user.setCreatedOn(zdtNow);
		user.setCreatedBy("admin");
		user.setUpdatedBy(null);
		user.setUpdatedOn(null);

		return user;
	}

	private TeamResponse getTeamResponse() {

		TeamResponse teamResponse = new TeamResponse();

		TeamCombinedVO teamCombinedVO = getTeamCombinedVO();
		List<TeamCombinedVO> teamList = new ArrayList<>();
		teamList.add(teamCombinedVO);
		teamResponse.setTeamList(teamList);

		TeamVO data = getTeamVO();
		teamResponse.setData(data);

		TeamRequest teamRequest = getTeamRequest();
		teamResponse.setTeamRequest(teamRequest);
		return teamResponse;
	}

	private TeamRequest getTeamRequest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		TeamRequest teamRequest = new TeamRequest();
		teamRequest.setTeamId(1L);
		teamRequest.setBusinessUnitId(1L);
		teamRequest.setProjectId(1L);
		teamRequest.setTeamName("unitTest");
		teamRequest.setDescription("unitTest");
		teamRequest.setEffectiveStartDate(ldNow);
		teamRequest.setEffectiveEndDate(ldNow.plusDays(15));
		teamRequest.setCreatedBy("user");
		teamRequest.setCreatedOn(zdtNow);
		teamRequest.setUpdatedBy(null);
		teamRequest.setUpdatedOn(null);

		return teamRequest;
	}

	private TeamCombinedVO getTeamCombinedVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		TeamCombinedVO teamCombinedVO = new TeamCombinedVO(null, null, null, null, null, null, null, null, null, null,
				null, null);
		teamCombinedVO.setTeamId(1L);
		teamCombinedVO.setBusinessUnitId(1L);
		teamCombinedVO.setProjectId(1L);
		teamCombinedVO.setTeamName("unitTest");
		teamCombinedVO.setDescription("unitTest");
		teamCombinedVO.setEffectiveStartDate(ldNow);
		teamCombinedVO.setEffectiveEndDate(ldNow.plusDays(15));
		teamCombinedVO.setCreatedBy("user");
		teamCombinedVO.setCreatedOn(zdtNow);
		teamCombinedVO.setUpdatedBy(null);
		teamCombinedVO.setUpdatedOn(null);
		teamCombinedVO.setBusinessUnitName(null);
		teamCombinedVO.setTeamStatus("active");

		UserStaffCombinedVO userStaffCombinedVO = getUserStaffCombinedVO();
		List<UserStaffCombinedVO> users = new ArrayList<>();
		users.add(userStaffCombinedVO);
		teamCombinedVO.setUsers(users);

		return teamCombinedVO;
	}

	private UserStaffCombinedVO getUserStaffCombinedVO() {

		UserStaffCombinedVO userStaffCombinedVO = new UserStaffCombinedVO(1L, 1L, 1L, "service", "active", "Emma", "L",
				"", "emma@gmail.com", "32123");
		userStaffCombinedVO.setSupervisorFlag(false);

		TeamUserVO teamUSer = getTeamUserVO();
		userStaffCombinedVO.setTeamUSer(teamUSer);

		return userStaffCombinedVO;
	}

	private TeamUserVO getTeamUserVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		TeamUserVO teamUserVO = new TeamUserVO();
		teamUserVO.setTeamId(1L);
		teamUserVO.setTeamUserId(1L);
		teamUserVO.setUserId(1L);
		teamUserVO.setEffectiveStartDate(ldNow);
		teamUserVO.setEffectiveEndDate(ldNow.plusDays(2));
		teamUserVO.setCreatedBy("user");
		teamUserVO.setCreatedOn(zdtNow);
		teamUserVO.setUpdatedBy(null);
		teamUserVO.setUpdatedOn(null);
		teamUserVO.setSupervisorFlag(true);

		return teamUserVO;
	}

	private BusinessUnitBaseResponse getBusinessUnitBaseResponse() {

		BusinessUnitBaseResponse businessUnitBaseResponse = new BusinessUnitBaseResponse();

		TeamVO teamVO = getTeamVO();
		List<TeamVO> teams = new ArrayList<>();
		teams.add(teamVO);
		businessUnitBaseResponse.setTeams(teams);

		BusinessUnitListVO businessUnitListVO = getBusinessUnitListVO();
		List<BusinessUnitListVO> businessUnits = new ArrayList<>();
		businessUnits.add(businessUnitListVO);
		businessUnitBaseResponse.setBusinessUnits(businessUnits);

		BusinessUnitVO data = getBusinessUnitVO();
		businessUnitBaseResponse.setData(data);

		return businessUnitBaseResponse;
	}

	private BusinessUnitVO getBusinessUnitVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		businessUnitVO.setBusinessUnitId(1L);
		businessUnitVO.setProjectId(44L);
		businessUnitVO.setBusinessUnitName("unit test");
		businessUnitVO.setDescription("unit test");
		businessUnitVO.setEffectiveStartDate(ldNow);
		businessUnitVO.setEffectiveEndDate(ldNow.plusDays(2));
		businessUnitVO.setCreatedBy("user");
		businessUnitVO.setCreatedOn(zdtNow);
		businessUnitVO.setUpdatedBy(null);
		businessUnitVO.setUpdatedOn(null);
		businessUnitVO.setTasks(null);

		return businessUnitVO;
	}

	private BusinessUnitListVO getBusinessUnitListVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		BusinessUnitListVO businessUnitListVO = new BusinessUnitListVO();
		businessUnitListVO.setBusinessUnitId(1L);
		businessUnitListVO.setProjectId(44L);
		businessUnitListVO.setBusinessUnitName("unit test");
		businessUnitListVO.setDescription("unit test");
		businessUnitListVO.setEffectiveStartDate(zdtNow);
		businessUnitListVO.setEffectiveEndDate(null);
		businessUnitListVO.setCreatedBy("user");
		businessUnitListVO.setCreatedOn(zdtNow);
		businessUnitListVO.setUpdatedBy(null);
		businessUnitListVO.setUpdatedOn(null);
		businessUnitListVO.setTasks(null);
		businessUnitListVO.setBusinessUnitStatus("success");

		return businessUnitListVO;
	}

	private TeamVO getTeamVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		TeamVO teamVO = new TeamVO();
		teamVO.setTeamId(1L);
		teamVO.setBusinessUnitId(1L);
		teamVO.setProjectId(1L);
		teamVO.setTeamName("back office");
		teamVO.setDescription("back office");
		teamVO.setEffectiveStartDate(ldNow);
		teamVO.setEffectiveEndDate(ldNow.plusDays(15));
		teamVO.setCreatedBy("user");
		teamVO.setCreatedOn(zdtNow);
		teamVO.setUpdatedBy(null);
		teamVO.setUpdatedOn(null);
		teamVO.setTeamStatus("success");

		BusinessUnitEntity businessUnitEntity = getBusinessUnitEntity();
		List<BusinessUnitEntity> businessUnit = new ArrayList<>();
		businessUnit.add(businessUnitEntity);
		teamVO.setBusinessUnit(businessUnit);

		return teamVO;
	}

	private BusinessUnitEntity getBusinessUnitEntity() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setBusinessUnitId(1L);
		businessUnitEntity.setProjectId(44L);
		businessUnitEntity.setBusinessUnitName("unit test");
		businessUnitEntity.setDescription("unit test");
		businessUnitEntity.setEffectiveStartDate(ldNow);
		businessUnitEntity.setEffectiveEndDate(ldNow.plusDays(2));
		businessUnitEntity.setCreatedBy("user");
		businessUnitEntity.setCreatedOn(now);
		businessUnitEntity.setUpdatedBy(null);
		businessUnitEntity.setUpdatedOn(null);
		businessUnitEntity.setBusinessUnitStatus(null);

		TeamEntity teamEntity = getTeamEntity();
		List<TeamEntity> teams = new ArrayList<>();
		teams.add(teamEntity);
		businessUnitEntity.setTeams(teams);

		return businessUnitEntity;
	}

	private TeamEntity getTeamEntity() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setTeamId(1L);
		teamEntity.setProjectId(1L);
		teamEntity.setTeamName("back office");
		teamEntity.setDescription("back office");
		teamEntity.setEffectiveStartDate(ldNow);
		teamEntity.setEffectiveEndDate(ldNow.plusDays(15));
		teamEntity.setCreatedBy("user");
		teamEntity.setCreatedOn(now);
		teamEntity.setUpdatedBy(null);
		teamEntity.setUpdatedOn(null);
		teamEntity.setTeamStatus("success");
		teamEntity.setBusinessUnitId(1L);

		return teamEntity;
	}

}

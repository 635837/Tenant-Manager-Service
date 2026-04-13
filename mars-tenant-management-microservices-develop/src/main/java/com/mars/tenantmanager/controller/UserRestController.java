package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.AutoCompleteResponse;
import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.contract.StaffResponse;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.contract.StaffSearchResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TMUserResponse;
import com.mars.tenantmanager.contract.TeamUserAutoCompleteRequest;
import com.mars.tenantmanager.contract.TeamUserResponse;
import com.mars.tenantmanager.contract.TeamUserSaveRequest;
import com.mars.tenantmanager.contract.TeamUserSaveResponse;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserActivityDetailsVO;
import com.mars.tenantmanager.contract.UserAutoCompleteRequest;
import com.mars.tenantmanager.contract.UserDetailsResponse;
import com.mars.tenantmanager.contract.UserDisplayNameResponse;
import com.mars.tenantmanager.contract.UserIdList;
import com.mars.tenantmanager.contract.UserInfoRequest;
import com.mars.tenantmanager.contract.UserInfoResponse;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.services.TenantManagerService;
import com.mars.tenantmanager.services.UserServicesImpl;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.ConversionUtility;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ValidationError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.PROJECT_NAME;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_ACTIVE_STATUS;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_INACTIVE_STATUS;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_VALIDATION_CODE_1;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_VALIDATION_CODE_2;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_VALIDATION_CODE_5;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.X_B3_TRACEID;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm/project")
@Tag(name = "User Controller - API's")
@Slf4j
@RequiredArgsConstructor
public class UserRestController {

	private final TenantManagerService tenantManagerService;

	private final UserServicesImpl userServices;

	private final ConversionUtility conversionUtility;

	private final ADAuthentication authentication;

	@Operation(method = "PUT", summary = "Create Staff", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = StaffSaveResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/user", produces = "application/json")
	@CacheEvict(cacheNames = { "usersByProject",
			"teams" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public StaffSaveResponse createStaff(@RequestBody StaffVO staffRequest,
			@RequestHeader Map<String, String> headers) {

		return userServices.saveStaff(staffRequest, headers.get(PROJECT_NAME), headers.get(X_B3_TRACEID));
	}

	@Operation(method = "POST", summary = "Save and Update Staff", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = StaffSaveResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/user", produces = "application/json")
	@CacheEvict(cacheNames = { "usersByProject",
			"teams" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public StaffSaveResponse saveStaff(@RequestBody StaffVO staffRequest, @RequestHeader Map<String, String> headers) {

		return userServices.saveStaff(staffRequest, headers.get(PROJECT_NAME), headers.get(X_B3_TRACEID));
	}

	@Operation(method = "PUT", summary = "Create Team User", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TeamUserSaveResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@CacheEvict(cacheNames = { "teams" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	@PutMapping(value = "/teamUser", produces = "application/json")
	public TeamUserSaveResponse createTeamUser(@RequestBody TeamUserSaveRequest teamUserSaveRequest,
			@RequestHeader Map<String, String> headers) {

		log.info("traceId from header--->>> {}", headers.get(X_B3_TRACEID));

		return tenantManagerService.saveTeamUser(teamUserSaveRequest, headers.get(X_B3_TRACEID));
	}

	@Operation(method = "POST", summary = "Team User Autocomplete", responses = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/teamuserautocomplete", produces = "application/json")
	public AutoCompleteResponse autoSearchForTeamUser(
			@RequestBody TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		return tenantManagerService.autoSearchForTeamUser(teamUserAutoCompleteRequest);
	}

	@Operation(method = "GET", summary = "Get Staff Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = StaffResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/user/{staffId}/{projectId}", produces = "application/json")
	public StaffResponse getStaff(@PathVariable(value = "staffId") Long staffId,
			@PathVariable(value = "projectId") Long projectId) {

		StaffVO staff = tenantManagerService.viewStaff(staffId, projectId);
		StaffResponse sResponse = new StaffResponse();
		sResponse.setStaff(staff);
		sResponse.setStatus(SUCCESS);

		return sResponse;
	}

	@Operation(method = "POST", summary = "Search Staff", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = StaffSearchResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/users", produces = "application/json")
	public StaffSearchResponse getStaffList(@RequestBody StaffVO searchRequest, Pageable pageable) {

		return tenantManagerService.viewAll(searchRequest, pageable);
	}

	@Operation(method = "POST", summary = "Remove Users", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = StaffSaveResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })

	@PostMapping(value = "/users/delete", produces = "application/json")
	public StaffSaveResponse deleteStaff(@RequestBody UserIdList userIdList) {

		return tenantManagerService.deleteUser(userIdList);
	}

	@Operation(method = "GET", summary = "API to get user details by User ID", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = MUser.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/user/{userId}", produces = "application/json")
	public StaffResponse getStaffDetailsByUserId(@PathVariable(value = "userId") Long userId) {

		return tenantManagerService.getStaffDetails(userId);
	}

	@Operation(method = "POST", summary = "API to get tenant manager user details by User ID", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = MUser.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/tmuser", produces = "application/json")
	public TMUserResponse getTenantManagerUserByUserId(@RequestBody UserIdList userIdList) {

		return tenantManagerService.getTenantManagerUserByUserId(userIdList);
	}

	@Operation(method = "GET", summary = "API to perform Business validation", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = MUser.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/staff/rules/{maxId}/{projectId}", produces = "application/json")
	public MUser validateStaff(@PathVariable(value = "maxId") String maxId,
			@PathVariable(value = "projectId") Long projectId) {

		MUser user = authentication.activeDirectoryLookup(maxId);
		List<StaffEntity> staffList = tenantManagerService.getStaffList(maxId);
		List<ValidationError> validationList = new ArrayList<>();
		ValidationError validation = new ValidationError();
		boolean linkedToProject = tenantManagerService.isUserExists(staffList, projectId);

		for (StaffEntity staff : staffList) {

			if (tenantManagerService.matches(staff, projectId)) {

				if (user != null) {

					userStatus(validation, linkedToProject, user, staff, projectId);

				} else {

					validation.setValidationErrorCode(STAFF_VALIDATION_CODE_5);
					user = new MUser();
					user.setStatus(SUCCESS);
				}

				validationList.add(validation);
				user.setValidationList(validationList);
			}
		}

		return user;
	}

	protected void userStatus(ValidationError validation, boolean linkedToProject, MUser user, StaffEntity staff,
			Long projectId) {

		for (UserEntity userEntity : conversionUtility.getUserFromStaff(staff)) {

			String status = userEntity.getUserStatus();

			if (STAFF_ACTIVE_STATUS.equalsIgnoreCase(status) && user.getFirstName() == null
					&& linkedToProject) {

				validation.setValidationErrorCode(STAFF_VALIDATION_CODE_1);
				user.setStatus(FAIL);
			}

			if (STAFF_INACTIVE_STATUS.equalsIgnoreCase(status) && user.getFirstName() == null
					&& linkedToProject) {
				validation.setValidationErrorCode(STAFF_VALIDATION_CODE_2);
				user.setStatus(FAIL);
			}

			// User is active in AD and Inactive in TM
			if (STAFF_INACTIVE_STATUS.equalsIgnoreCase(status) && user.getFirstName() != null
					&& linkedToProject && userEntity.getProjectId().equals(projectId)) {

				user.setStatus(SUCCESS);
			}
		}
	}

	@Operation(method = "POST", summary = "User Activity Details", responses = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/useractivity", produces = "application/json")
	public BaseResponse userActivityTracking(@RequestBody UserActivityDetailsVO userActivityVO) {

		return tenantManagerService.storeUserActivity(userActivityVO);
	}

	@Operation(method = "POST", summary = "Created By Autocomplete", responses = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/users/autocomplete", produces = "application/json")
	public TenantBaseResponse autoComplete(@RequestBody UserAutoCompleteRequest request) {

		return tenantManagerService.userWildcardSearch(request);
	}

	@Operation(method = "POST", summary = "Get users by active roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserListResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/users/permissiongroup", produces = "application/json")
	public UserListResponse getUsersActiveRole(@RequestBody UserPermissionGroupRequest request) {

		return tenantManagerService.getUsersByActiveRoles(request);
	}

	@Operation(method = "POST", summary = "Get users by active roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserListResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/teams/activeteams", produces = "application/json")
	public UserListResponse getActiveTeams(@RequestBody UserPermissionGroupRequest request) {

		return tenantManagerService.getActiveTeams(request);
	}

	@Operation(method = "POST", summary = "Get users by project id and list of user ids", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserDetailsResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "userDetailsByProjectId", cacheManager = "tenantUnawareCacheManager")
	@PostMapping(value = "/users/userdetails/{projectId}", produces = "application/json")
	public UserDetailsResponse getUsersDetailsByListOfUserIds(@RequestBody Map<String, List<Long>> userId,
			@PathVariable(value = "projectId") Long projectId) {

		return tenantManagerService.getUsersDetailsByListOfUserIds(userId.get("userId"), projectId);
	}

	@Operation(method = "POST", summary = "Get User information by project name and first name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/userinfo", produces = "application/json")
	public UserInfoResponse getProject(@RequestBody UserInfoRequest userInfoRequest) {

		return tenantManagerService.getUserByInfo(userInfoRequest);
	}

	@Operation(method = "POST", summary = "Get active User information based on permission group ids", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = String.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/activeusers", produces = "application/json")
	public ActiveUserResponse fetchActiveUsers(
			@NotNull @Parameter(required = true) @Valid @RequestBody Map<String, List<Long>> permissionGroupIds) {

		return tenantManagerService.getActiveUsers(permissionGroupIds.get("permissionGroupId"));
	}

	@Operation(method = "GET", summary = "API to get tenant manager user by maxId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = MUser.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/tenantmanager/user/{maxId}", produces = "application/json")
	public User getTenantManagerUser(@PathVariable(value = "maxId") String maxId) {

		return tenantManagerService.getTenantManagerUser(maxId);
	}

	@Operation(method = "GET", summary = "Get users by project id and list of user ids", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserDetailsResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "usersByProject", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/user/details/{projectId}", produces = "application/json")
	public UserDetailsResponse getUsersDetailsByProjectId(@PathVariable(value = "projectId") Long projectId) {

		return tenantManagerService.getUsersDetailsByProjectId(projectId, null);
	}

	@Operation(method = "GET", summary = "Get users by project id and list of user ids", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserDetailsResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "usersByProjectAndStatus", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/user/details/{projectId}/{status}", produces = "application/json")
	public UserDetailsResponse getUsersDetailsByProjectId1(@PathVariable(value = "projectId") Long projectId,
			@PathVariable(value = "status") String status) {

		String userStatus = null;

		if (status != null) {

			userStatus = status.toUpperCase();
		}

		return tenantManagerService.getUsersDetailsByProjectId(projectId, userStatus);
	}

	@Operation(method = "GET", summary = "Get tenant manager users", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserDetailsResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "tmUsers", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/user/details/tenantmanager", produces = "application/json")
	public UserDetailsResponse getTMUsersDetails() {

		return tenantManagerService.getTMUsersDetails();
	}

	@Operation(method = "POST", summary = "Get User information by UserId or project name and first name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/user/displayname", produces = "application/json")
	public UserDisplayNameResponse getUserDisplayNames(@RequestBody UserInfoRequest userInfoRequest) {

		return tenantManagerService.getUserDisplayNames(userInfoRequest);
	}

	@Operation(method = "GET", summary = "Get all reporting team member details", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TeamUserResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/user/supervisor/teammembers/{userId}", produces = "application/json")
	public TeamUserResponse getTeamUserInfoBySupervisor(@PathVariable(value = "userId") Long userId) {

		return userServices.getTeamUserInfoBySupervisor(userId);
	}

}

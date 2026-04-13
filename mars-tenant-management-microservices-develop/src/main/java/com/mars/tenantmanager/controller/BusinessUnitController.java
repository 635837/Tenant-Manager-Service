package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.BusinessDaysResponse;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitUserResponse;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamResponse;
import com.mars.tenantmanager.contract.TeamsIdNamesResponse;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.services.BusinessUnitService;
import com.mars.tenantmanager.services.TeamService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "TenantManagerRestController Resource REST Endpoint", description = "Tenant API'S")
@RequiredArgsConstructor
public class BusinessUnitController {

	private final TeamService teamService;

	private final BusinessUnitService businessService;

	@Operation(method = "GET", summary = "Get BusinessUnit", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BusinessUnitBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "businessUnits", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/businessunit/{projectId}", produces = "application/json")
	public BusinessUnitBaseResponse getUnitsByProjectId(@PathVariable("projectId") Long projectId) {

		return businessService.getBusinessUnitByProject(projectId);
	}

	@Operation(method = "GET", summary = "Get BusinessUnits for Team creation", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BusinessUnitBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/team/businessunits/{projectId}", produces = "application/json")
	public BusinessUnitBaseResponse getUnitsForTeamByProjectId(@PathVariable("projectId") Long projectId) {

		return businessService.getBusinessUnitForTeamByProject(projectId);
	}

	@Operation(method = "PUT", summary = "Create or update business unit", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BusinessUnitBaseResponse.class))),
			@ApiResponse(responseCode = "403", description = "Forbidden Access"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "422", description = "Unprocessable Content") })
	@PutMapping(value = "/businessunit", produces = "application/json")
	public ResponseEntity<BusinessUnitBaseResponse> createOrUpdateBusinessUnit(
			@RequestBody BusinessUnitVO businessUnitVO, @RequestHeader Map<String, String> headers) {

		BusinessUnitBaseResponse response = businessService.createOrUpdateBusinessUnit(businessUnitVO,
				businessUnitVO.getProjectId(), headers.get(TenantManagerConstants.X_B3_TRACEID));

		if (response.getErrorResponse() != null) {

			String errorCode = response.getErrorResponse().getErrorCode();

			if (StringUtils.isBlank(errorCode)) {

				return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

			} else if (errorCode.equalsIgnoreCase(TenantManagerConstants.BUSINESS_UNIT_NOT_FOUND)) {

				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);

			} else if (errorCode.equalsIgnoreCase(TenantManagerConstants.BUSINESS_RECORD_EXISTED)) {

				return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);

			} else {

				return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
			}
		}

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@Operation(method = "GET", summary = "Get Teams by Project", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TeamResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "teams", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/teams/{projectId}/{businessUnitId}", produces = "application/json")
	public TeamResponse getTeamsByProjectId(@PathVariable("projectId") Long projectId,
			@PathVariable("businessUnitId") Long businessUnitId) {

		if (businessUnitId == 0) {

			return teamService.getTeamsByProjectAndBusinessUnit(projectId, null);

		} else {

			return teamService.getTeamsByProjectAndBusinessUnit(projectId, businessUnitId);
		}
	}

	@PutMapping(value = "/team", produces = "application/json")
	public TeamResponse createTeams(@RequestBody TeamRequest teamVO, @RequestHeader Map<String, String> headers) {

		return teamService.createTeam(teamVO, headers.get(TenantManagerConstants.X_B3_TRACEID));
	}

	@Operation(method = "POST", summary = "Get users by active roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UserListResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/business/activebusinessnames", produces = "application/json")
	public UserListResponse getActiveBusinessNames(@RequestBody UserPermissionGroupRequest request) {

		return businessService.getActiveBusinessNames(request);
	}

	@Operation(method = "POST", summary = "Get active User business unit names and team names based on task type ids", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ActiveUserResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/business/activebusinessunitsandteams", produces = "application/json")
	public ActiveUserResponse getActiveBusinessUnitsAndTeams(@Valid @RequestBody Map<String, List<Long>> taskTypeIds) {

		return businessService.getActiveBusinessUnitsAndTeams(taskTypeIds.get("taskTypeId"));
	}

	@Operation(method = "GET", summary = "Get team ids and team names upon userId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TeamsIdNamesResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/teams/user/{userId}", produces = "application/json")
	public TeamsIdNamesResponse getTeamIdsByUserID(@PathVariable("userId") Long userId) {

		return teamService.getTeamIdsByUserId(userId);
	}

	@Operation(method = "PUT", summary = "Adding Business Days", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BusinessDaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/businessdays", produces = "application/json")
	public BusinessDaysResponse saveBusinessDays(@RequestBody List<BusinessDaysVO> businessDaysVO,
			@RequestHeader Map<String, String> headers) {

		return businessService.saveBusinessDays(businessDaysVO, headers.get(TenantManagerConstants.X_B3_TRACEID));
	}

	@Operation(method = "GET", summary = "Get Business Days by Project Id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BusinessDaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "businessDays", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/businessdays/project/{projectId}", produces = "application/json")
	public BusinessDaysResponse getBusinessDays(@PathVariable("projectId") Long projectId) {

		return businessService.getBusinessDays(projectId);
	}

	@Operation(method = "GET", summary = "Get Business Units by User Id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BusinessDaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/businessUnitsByUserId/{userId}", produces = "application/json")
	public BusinessUnitUserResponse getBusinessUnitByUserId(@PathVariable("userId") Long userId) {

		return businessService.getBusinessUnitByUserId(userId);
	}

}

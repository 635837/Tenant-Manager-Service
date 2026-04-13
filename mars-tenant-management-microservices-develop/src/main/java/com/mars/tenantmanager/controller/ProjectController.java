package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectInfoResponse;
import com.mars.tenantmanager.contract.RefreshResponse;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.TimeWarpOffsetResponse;
import com.mars.tenantmanager.contract.TmAccessResponse;
import com.mars.tenantmanager.contract.UserProjectRoleResponse;
import com.mars.tenantmanager.services.ProjectConfigRefreshService;
import com.mars.tenantmanager.services.ProjectServices;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@CrossOrigin(maxAge = 4000)
@RestController
@Tag(name = "Project Controller", description = "Tenant manager - project API'S")
@RequiredArgsConstructor
public class ProjectController {

	private final ProjectServices projectServices;

	private final ProjectConfigRefreshService projectConfigRefreshService;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	@Operation(method = "POST", summary = "Generate access token", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/mars/cp/token", produces = "application/json")
	public ResponseEntity<String> generateCPAccess(@RequestBody Map<String, String> data) {

		executor.submit(() -> log.info("generateCPAccess projectId {}, {}", data.get("projectId"), data.get("roleId")));

		return new ResponseEntity<>(HttpStatus.ACCEPTED);
	}

	@Operation(method = "GET", summary = "Get Projects for CP based on OneLogin flow", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/cp/projects/{email}", produces = "application/json")
	public ProjectBaseResponse getProjects(@PathVariable("email") String emailId) {

		return projectServices.getProjects(emailId);
	}

	@Operation(method = "GET", summary = "Get Projects for TM based on OneLogin flow", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/tm/access/{maxId}", produces = "application/json")
	public TmAccessResponse validateTmUserAccessGet(@PathVariable("maxId") String maxId,
			@RequestHeader Map<String, String> headers) {

		return projectServices.validateTmUserAccess(maxId, headers.get(TenantManagerConstants.HEADER_ONELOGIN_JWT),
				headers.get(TenantManagerConstants.X_B3_TRACEID), true);
	}

	@Operation(method = "POST", summary = "Get Projects for TM based on OneLogin flow", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/mars/tm/access/{maxId}", produces = "application/json")
	public TmAccessResponse validateTmUserAccess(@PathVariable("maxId") String maxId,
			@RequestHeader Map<String, String> headers) {

		return projectServices.validateTmUserAccess(maxId, headers.get(TenantManagerConstants.HEADER_ONELOGIN_JWT),
				headers.get(TenantManagerConstants.X_B3_TRACEID), false);
	}

	@Operation(method = "POST", summary = "Refresh token endpoint returns dummy response. All the refresh token logic is in apigee", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/mars/tm/access/refreshtoken", produces = "application/json")
	public BaseResponse validateTmUserAccess() {

		BaseResponse response = new BaseResponse();
		response.setStatus(TenantManagerConstants.SUCCESS);

		return response;
	}

	@Operation(method = "GET", summary = "Get User for CP based on Project you selected", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/cp/userrole/{email}/{projectId}", produces = "application/json")
	public UserProjectRoleResponse fetchUsers(@PathVariable("email") String emailId,
			@PathVariable("projectId") Long projectId, @RequestHeader Map<String, String> headers) {

		return projectServices.fetchUsers(emailId, projectId, headers.get(TenantManagerConstants.X_B3_TRACEID),
				headers.get(TenantManagerConstants.HEADER_AUTHORIZATION));
	}

	@Operation(method = "GET", summary = "Get project information by id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/cp/project/info/{projectId}", produces = "application/json")
	public ProjectInfoResponse getProject(@PathVariable("projectId") Long projectId) {

		return projectServices.getProjectInfoById(projectId);
	}

	@Operation(method = "GET", summary = "Get project information by name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/cp/projectname/info/{projectName}", produces = "application/json")
	public ProjectInfoResponse getProject(@PathVariable("projectName") String projectName) {

		return projectServices.getProjectInfoByName(projectName);
	}

	@GetMapping(value = "/mars/cp/project/refresh/{projectId}", produces = "application/json")
	@Operation(method = "GET", summary = "Trigger Refresh Project By RoleId", responses = {
			@ApiResponse(responseCode = "202", description = "ACCEPTED", content = @Content(schema = @Schema(implementation = RefreshResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "The resource not found") })
	public RefreshResponse refreshProjectByRoleId(@PathVariable(value = "projectId") Long projectId) {

		long start = System.currentTimeMillis();
		RefreshResponse response = projectConfigRefreshService.getConfigDetails(projectId);
		log.info("Time taken for refreshProjectByRoleId is {} for projectId {}",
				(System.currentTimeMillis() - start) / 1000, projectId);

		return response;
	}

	@Operation(method = "GET", summary = "Get Fields based on Project Name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = List.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/tm/fields/{projectName}", produces = "application/json")
	public List<Map<String, Object>> fetchFields(@PathVariable("projectName") String projectName) {

		return projectServices.fetchAllFields(projectName);
	}

	@Operation(method = "GET", summary = "Get Fields based on Project name and field name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = List.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/tm/fields/{projectName}/{fieldName}", produces = "application/json")
	public List<Map<String, Object>> fetchFieldInfoByFieldName(@PathVariable("projectName") String projectName,
			@PathVariable("fieldName") String fieldName) {

		return projectServices.fetchFieldInfoByFieldName(projectName, fieldName);
	}

	@Operation(method = "GET", summary = "Get project's time warp offset", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/mars/cp/timewarp/offset", produces = "application/json")
	public TimeWarpOffsetResponse getTimeWarpOffset(@RequestHeader(value = "Project-Name") String projectName) {

		return projectServices.getTimeWarpOffset(projectName);
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}

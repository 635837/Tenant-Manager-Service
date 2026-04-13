package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ProjectRoleCommonResponse;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectRolesAutoCompleteCommonResponse;
import com.mars.tenantmanager.contract.RoleResponse;
import com.mars.tenantmanager.contract.RoleSearchResponse;
import com.mars.tenantmanager.contract.RoleVO;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.UserProjectRoleRequest;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.services.ProjectRoleService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "TenantManagerRestController Resource REST Endpoint", description = "Tenant API'S")
@Validated
@RequiredArgsConstructor
public class ProjectRoleController {

	private final ProjectRoleService projectRoleService;

	@Operation(method = "PUT", summary = "Save and Update role", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRoleCommonResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/project/role", produces = "application/json")
	public ProjectRoleCommonResponse saveRole(@Valid @RequestBody ProjectRoleRequest projectroleRequest,
			@RequestHeader Map<String, String> headers) {

		return projectRoleService.saveProjectRoles(projectroleRequest,
				headers.get(TenantManagerConstants.X_B3_TRACEID));
	}

	@Operation(method = "GET", summary = "Get roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRoleCommonResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "rolesByProject", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/project/role/{projectId}", produces = "application/json")
	public ProjectRoleCommonResponse getAllRoles(@PathVariable("projectId") Long projectId) {

		return projectRoleService.getRoles(projectId);
	}

	@Operation(method = "POST", summary = "Auto Complete", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRolesAutoCompleteCommonResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/roleAutocomplete/{projectId}", produces = "application/json")
	public ProjectRolesAutoCompleteCommonResponse roleAutocomplete(@RequestBody ProjectRoleRequest roleRequest,
			@PathVariable("projectId") Long projectId) {

		return projectRoleService.autoSearch(roleRequest, projectId);
	}

	@Operation(method = "POST", summary = "Search Roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleSearchResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/searchRoles", produces = "application/json")
	public RoleSearchResponse getRoleList(@RequestBody ProjectRoleRequest projectRoleRequest, Pageable pageable) {

		return projectRoleService.viewAll(projectRoleRequest, pageable);
	}

	@Operation(method = "GET", summary = "Get Project Role", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/getRole/{roleId}", produces = "application/json")
	public RoleResponse getRoleList(@PathVariable("roleId") Long roleId) {

		return projectRoleService.getProjectRole(roleId);
	}

	@Operation(method = "POST", summary = "Assign Roles to User", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/roles/{projectId}", produces = "application/json")
	public RoleResponse getRolesDropDownList(@PathVariable("projectId") Long projectId, @RequestBody StaffVO staffVo) {

		Long userId = null;

		if (staffVo.getMaxId() != null && !staffVo.getMaxId().isEmpty()) {

			userId = projectRoleService.getUserId(projectId, staffVo.getMaxId());
		}

		return projectRoleService.getRolesDropDownList(projectId, userId);
	}

	@Operation(method = "POST", summary = "Assign Role", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/getRoleDescription", produces = "application/json")
	public RoleResponse getRoleDescription(@RequestBody RoleVO roleRequest) {

		return projectRoleService.getRoleDescription(roleRequest);
	}

	@Operation(method = "PUT", summary = "Save or Update Roles to user", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/assignRole", produces = "application/json")
	public UserProjectRoleRequest saveRoleAssigned(@RequestBody UserProjectRoleRequest userProjectRoleRequest) {

		return projectRoleService.saveRoleAssigned(userProjectRoleRequest);
	}

	@Operation(method = "POST", summary = "Remove Roles from user", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/role/delete", produces = "application/json")
	public UserProjectRoleRequest removeRoleAssigned(@RequestBody UserProjectRoleVO userProjectRoleVO) {

		return projectRoleService.removeRoleAssigned(userProjectRoleVO);
	}

	@Operation(method = "GET", summary = "Fetch Role Names", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = RoleResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/project/rolename/{projectId}", produces = "application/json")
	public RoleResponse getProjectRoles(@PathVariable Long projectId) {

		return projectRoleService.getRoleNames(projectId);
	}

}

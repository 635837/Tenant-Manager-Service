package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ClonePermissionsRequest;
import com.mars.tenantmanager.contract.ConfigResponse;
import com.mars.tenantmanager.contract.PermissionConfigurationRequest;
import com.mars.tenantmanager.contract.PermissionDescriptionResponse;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.PermissionResponse;
import com.mars.tenantmanager.contract.PermissionRoleResponse;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.services.PermissionServices;
import com.mars.tenantmanager.services.UpdatePermissionsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "TenantManagerRestController Resource REST Endpoint")
@RequiredArgsConstructor
public class PermissionController {

	private final UpdatePermissionsServiceImpl updatePermissionsService;

	private final PermissionServices permissionServices;

	@Operation(method = "GET", summary = "Get Permissions", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/project/permission/{projectId}", produces = "application/json")
	public PermissionResponse getAllPermissions(@PathVariable("projectId") Long projectId, Pageable pageable) {

		return permissionServices.getPermissions(projectId, pageable);
	}

	@Operation(method = "PUT", summary = "View Permissions", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/project/viewPermission/{permissionGroupId}", produces = "application/json")
	public PermissionRoleResponse viewPermissions(@PathVariable("permissionGroupId") Long permissionGroupId,
			@RequestBody PermissionRoleResponse permissionName) {

		return permissionServices.viewPermissions(permissionName, permissionGroupId);
	}

	@Operation(method = "POST", summary = "Save Permissions", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/permission", produces = "application/json")
	public PermissionRoleResponse savePermissions(@RequestBody PermissionGroupVO permissionVO) {

		return permissionServices.savePermissions(permissionVO);
	}

	@Operation(method = "POST", summary = "Get Permissions Name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/permissiongroup/{projectId}", produces = "application/json")
	public PermissionRoleResponse getPermissionNameDropdown(@PathVariable("projectId") Long projectId,
			@RequestBody Map<String, String> permssionMap) {

		return permissionServices.getPermissionName(projectId, permssionMap.get("permissionGroupName"));
	}

	@Operation(method = "POST", summary = "Get Permissions Description", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/getPermissionDescription/{projectId}", produces = "application/json")
	public PermissionDescriptionResponse getPermissionDescription(@PathVariable("projectId") Long projectId,
			@RequestBody PermissionGroupVO permissionGroupVO) {

		return permissionServices.getPermissionDescription(projectId, permissionGroupVO);
	}

	@Operation(method = "POST", summary = "Modify Permission", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectSaveResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/config", produces = "application/json")
	public ProjectSaveResponse updatePermission(
			@RequestBody PermissionConfigurationRequest permissionConfigurationRequest) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		updatePermissionsService.updatePermissions(permissionConfigurationRequest, projectSaveResponse);

		return projectSaveResponse;
	}

	@Operation(method = "POST", summary = "Clone Permission", responses = {
			@ApiResponse(responseCode = "200", description = "OK"),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/clonepermissions", produces = "application/json")
	public ConfigResponse clonePermissions(@RequestBody ClonePermissionsRequest clonePermissionsRequest) {

		return updatePermissionsService.clonePermissions(clonePermissionsRequest);
	}

}

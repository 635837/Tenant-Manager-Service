package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.CRMConfiguration;
import com.mars.tenantmanager.contract.ConfigResponse;
import com.mars.tenantmanager.contract.PageResponse;
import com.mars.tenantmanager.contract.ProjectDetailResponse;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.services.ProjectConfigPermissionService;
import com.mars.tenantmanager.services.ProjectServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "TenantManagerRestController Resource REST Endpoint", description = "Tenant API'S")
@RequiredArgsConstructor
public class ProjectUploadController {

	private final ProjectServices projectServices;

	private final ProjectConfigPermissionService projectConfigPermissionService;

	@Operation(method = "GET", summary = "Get Project Configuration by role id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projectdetail/{projectId}/{projectRoleId}", produces = "application/json")
	public CRMConfiguration getProjectConfiguration(@PathVariable Long projectId, @PathVariable Long projectRoleId) {

		return projectServices.fetchProjectConfigurationDetails(projectId, projectRoleId);
	}

	@Operation(method = "GET", summary = "Get Project Page Configuration", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/config/project/{projectId}/{permissionGroupId}", produces = "application/json")
	public ConfigResponse getProject(@PathVariable Long projectId, @PathVariable Long permissionGroupId) {

		return projectConfigPermissionService.fetchConfiguration(projectId, permissionGroupId);
	}

	@Operation(method = "GET", summary = "Get Section Configuration", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/config/project/page/{pageId}/{permissionGroupId}", produces = "application/json")
	public ConfigResponse getPageConfig(@PathVariable Long pageId, @PathVariable Long permissionGroupId) {

		return projectConfigPermissionService.fetchPageConfiguration(pageId, permissionGroupId);
	}

	@Operation(method = "GET", summary = "Get Fields and Sections Configuration", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/config/project/section/{sectionId}/{permissionGroupId}", produces = "application/json")
	public ConfigResponse getSectionConfig(@PathVariable Long sectionId, @PathVariable Long permissionGroupId) {

		return projectConfigPermissionService.fetchSectionConfiguration(sectionId, permissionGroupId);
	}

	@Operation(method = "GET", summary = "Get Project Configuration", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projects/{projectId}", produces = "application/json")
	public ProjectDetailResponse getProjectDetail(@PathVariable Long projectId) {

		return projectServices.getProjectById(projectId);
	}

	@Operation(method = "POST", summary = "Get Page Names", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "project/pages/{projectId}", produces = "application/json")
	public PageResponse getPageNames(@PathVariable Long projectId, @RequestBody Map<String, String> pageMap) {

		return projectServices.getPageNamesByProjectId(projectId, pageMap.get("key"));
	}

}

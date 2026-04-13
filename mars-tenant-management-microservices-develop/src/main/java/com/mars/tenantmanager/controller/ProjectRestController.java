package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.PaginatedResponse;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.services.TenantManagerService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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

import java.util.Map;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "TenantManagerRestController Resource REST Endpoint", description = "Tenant API'S")
@RequiredArgsConstructor
public class ProjectRestController {

	private final TenantManagerService tenantManagerService;

	@Operation(method = "PUT", summary = "Save and Update Tenant Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/project", produces = "application/json")
	public TenantBaseResponse saveTenant(@RequestBody ProjectRequest tenantRequest,
			@RequestHeader Map<String, String> headers) {

		return tenantManagerService.saveTenant(tenantRequest, headers.get(TenantManagerConstants.X_B3_TRACEID));
	}

	@Operation(method = "GET", summary = "Get Tenant Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/project/{projectId}", produces = "application/json")
	public TenantBaseResponse getTenantId(@PathVariable(value = "projectId") Long projectId) {

		return tenantManagerService.getTenant(projectId);
	}

	@Operation(method = "POST", summary = "Search Tenant Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/projects", produces = "application/json")
	public TenantBaseResponse searchTenant(@RequestBody ProjectRequest searchRequest) {

		return tenantManagerService.searchTenant(searchRequest);
	}

	@Operation(method = "GET", summary = "Get Projects", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projects", produces = "application/json")
	public PaginatedResponse getTenantList(Pageable pageable) {

		return tenantManagerService.getTenants(pageable);
	}

	@Operation(method = "GET", summary = "Get Projects for CRM", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "allProjects", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/allProjects", produces = "application/json")
	public ProjectBaseResponse getProjectList() {

		return tenantManagerService.getAllProjects();
	}

	@Operation(method = "POST", summary = "Auto Complete", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/autocomplete", produces = "application/json")
	public TenantBaseResponse autocomplete(@RequestBody ProjectRequest tenantRequest) {

		return tenantManagerService.wildcardSearch(tenantRequest);
	}

	@Operation(method = "GET", summary = "Fetch Approvers", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TenantBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/project/approver/{projectId}", produces = "application/json")
	public TenantBaseResponse getProjectApprovers(@PathVariable(value = "projectId") Long projectId) {

		return tenantManagerService.getProjectApprovers(projectId);

	}

	@Operation(method = "GET", summary = "Fetch ProjectId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Map.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projectname/{projectName}", produces = "application/json")
	public Map<String, String> getProjectIdByProjectName(@PathVariable(value = "projectName") String projectName) {

		return tenantManagerService.getProjectIdByProjectName(projectName);
	}

}

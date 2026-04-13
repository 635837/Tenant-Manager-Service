package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.EndpointPermission;
import com.mars.tenantmanager.contract.EndpointPermissionsVO;
import com.mars.tenantmanager.contract.ProjectRoleEndpointRequest;
import com.mars.tenantmanager.contract.ProjectRoleEndpointResponse;
import com.mars.tenantmanager.contract.ProjectRoleEndpointsResponse;
import com.mars.tenantmanager.services.ProjectRoleEndpointService;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "Project Role Endpoint Controller", description = "Tenant manager - ProjectRole Endpoint API'S")
@RequiredArgsConstructor
public class ProjectRoleEndpointController {

	private final ProjectRoleEndpointService projectRoleEndpointService;

	private final UpdateUtility utility;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	@Operation(method = "PATCH", summary = "Saves endpoints access information for give project role id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRoleEndpointResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PatchMapping(value = "/projectrole/endpoints", produces = "application/json")
	public ProjectRoleEndpointResponse saveProjectRoleEndpoints(@RequestBody ProjectRoleEndpointRequest request) {

		return projectRoleEndpointService.saveProjectRoleEndpoints(request);
	}

	@Operation(method = "POST", summary = "Saves endpoints association to project roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = List.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/endpoints/projectroles", produces = "application/json")
	public BaseResponse saveEndpointsToProjectRolesMapping(@RequestBody List<EndpointPermissionsVO> request) {

		return projectRoleEndpointService.saveEndpointsToProjectRolesMapping(request);
	}

	@Operation(method = "GET", summary = "Retrieves all endpoints and their access information for a given project role", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRoleEndpointResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projectrole/endpoints/{projectRoleId}", produces = "application/json")
	public ProjectRoleEndpointResponse getEndpointsByMicroserviceName(@PathVariable Long projectRoleId) {

		return projectRoleEndpointService.getAllEndpointsByProjectRoleId(projectRoleId, false);
	}

	@Operation(method = "GET", summary = "Retrieves all accessible endpoints for all the active project roles", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRoleEndpointsResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projectrole/active/endpoints", produces = "application/json")
	public ProjectRoleEndpointsResponse getActiveEndpointsForAllProjectRoles() {

		return projectRoleEndpointService.getActiveEndpointsForAllProjectRoles();
	}

	@Operation(method = "GET", summary = "Retrieves accessible endpoints and their access information for a given email and projectId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectRoleEndpointsResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/projectrole/active/endpoints/{email}/{projectId}", produces = "application/json")
	public ProjectRoleEndpointResponse getEndpointsByEmailAndProjectId(@PathVariable("email") String emailId,
			@PathVariable("projectId") Long projectId) {

		return projectRoleEndpointService.getAllEndpointByProjectRoleId(emailId, projectId);
	}

	@Operation(method = "POST", summary = "Checks if given role id has access to given endpoint", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/access", produces = "application/json")
	public BaseResponse hasAccessToEndpoint(@RequestBody EndpointPermission endpointPermission) {

		return projectRoleEndpointService.hasAccessToEndpoint(endpointPermission);
	}

	@Operation(method = "POST", summary = "Checks if given role id has access to given endpoint", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/projectrole/map/endpoint", produces = "application/json")
	public ResponseEntity<String> mapProjectRoleToEndpoint(@RequestBody EndpointPermission endpointPermission) {

		executor.submit(() -> {

			utility.resetMultiTenantRequestContext();
			projectRoleEndpointService.mapRoleToEndpoint(endpointPermission);
		});

		return new ResponseEntity<>(HttpStatus.ACCEPTED);
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}

package com.mars.tenantmanager.controller.v2;

import com.mars.tenantmanager.contract.ClonePermissionsRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.v2.UIConfigV2Response;
import com.mars.tenantmanager.contract.v2.UIPermissionConfigurationRequestV2;
import com.mars.tenantmanager.services.v2.UIPermissionServiceV2;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(maxAge = 4000)
@RequestMapping(value = "/mars/tm/v2")
@Tag(name = "/mars/tm/v2", description = "PermissionV2Controller Resource REST Endpoint")
@RequiredArgsConstructor
public class UIPermissionV2Controller {

	private final UIPermissionServiceV2 permissionV2Service;

	@Operation(method = "POST", summary = "Configure Permission", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ProjectSaveResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/config", produces = "application/json")
	public ProjectSaveResponse updatePermissionV2(
			@RequestBody UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequestV2) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		permissionV2Service.updatePermissionsV2(uIPermissionConfigurationRequestV2, projectSaveResponse);

		return projectSaveResponse;
	}

	@Operation(method = "POST", summary = "Clone Permission", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIConfigV2Response.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/clonepermissions", produces = "application/json")
	public UIConfigV2Response clonePermissions(@RequestBody ClonePermissionsRequest clonePermissionsRequest) {

		return permissionV2Service.clonePermissions(clonePermissionsRequest);
	}

}

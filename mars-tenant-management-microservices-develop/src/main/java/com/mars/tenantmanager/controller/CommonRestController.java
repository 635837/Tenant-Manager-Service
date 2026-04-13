package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.TenantManagerConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm/common")
@Tag(name = "UserRestController Resource REST Endpoint", description = "Tenant API'S")
@RequiredArgsConstructor
public class CommonRestController {

	private final ADAuthentication authentication;

	@Operation(method = "GET", summary = "Validate & fetch MAX ID", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = MUser.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/activedirectory/{maxId}", produces = "application/json")
	public MUser fetchADDetails(@PathVariable(value = "maxId") String maxId) {

		MUser user = authentication.activeDirectoryLookup(maxId);

		if (user != null && user.getStatus() == null) {

			user.setStatus(TenantManagerConstants.FAIL);
		}

		return user;
	}

	@Operation(method = "GET", summary = "Validate & fetch user details", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = MUser.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/activedirectory/email/{maxEmail}", produces = "application/json")
	public MUser fetchADDetailsByEmail(@PathVariable(value = "maxEmail") String maxEmail) {

		MUser user = authentication.activeDirectoryLookupByEmail(maxEmail);

		if (user != null && user.getStatus() == null) {

			user.setStatus(TenantManagerConstants.FAIL);
		}

		return user;
	}

}

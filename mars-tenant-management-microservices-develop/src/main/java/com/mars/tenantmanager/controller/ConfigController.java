package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ConfigFileResponse;
import com.mars.tenantmanager.services.ConfigServicesImpl;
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

@RestController
@CrossOrigin(maxAge = 4000)
@RequestMapping("/mars/config")
@Tag(name = "ConfigController Resource REST Endpoint", description = "ConfigController API'S")
@RequiredArgsConstructor
public class ConfigController {

	private final ConfigServicesImpl configServiceImpl;

	@GetMapping(value = "/project/{projectId}/{roleId}", produces = "application/json")
	@Operation(method = "GET", summary = "Search Events", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ConfigFileResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "The resource not found") })
	public ConfigFileResponse getConfigById(@PathVariable(value = "projectId") Long projectId,
			@PathVariable(value = "roleId") Long roleId) {

		return configServiceImpl.getConfig(projectId, roleId);
	}

}

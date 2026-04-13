package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.CPUserBaseResponse;
import com.mars.tenantmanager.contract.CPUserRequest;
import com.mars.tenantmanager.services.CPUserService;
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

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm/cp")
@Tag(name = "CP User Reports controller", description = "CP User Reports controller")
@RequiredArgsConstructor
public class CPReportsController {

	private final CPUserService cpUserService;

	@Operation(method = "POST", summary = "Get users active time for given date range", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = CPUserBaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/user/report", produces = "application/json")
	public CPUserBaseResponse getActiveBusinessNames(@RequestBody CPUserRequest request) {

		return cpUserService.createCPActiveTimeReport(request);
	}

}

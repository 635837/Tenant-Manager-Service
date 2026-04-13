package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ErrorLogVO;
import com.mars.tenantmanager.contract.MicroServiceEndpointVO;
import com.mars.tenantmanager.services.EndpointService;
import com.maximus.mars.contract.BaseResponse;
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

import java.util.List;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "Micro Service Endpoint Controller", description = "Tenant manager - MS Endpoint API'S")
@RequiredArgsConstructor
public class MicroserviceEndpointController {

	private final EndpointService endpointService;

	@Operation(method = "POST", summary = "Save endpoints for their corresponding microservices", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/endpoints", produces = "application/json")
	public BaseResponse saveEndpoint(@RequestBody List<MicroServiceEndpointVO> endpointVOs) {

		return endpointService.saveEndpoints(endpointVOs);
	}

	@Operation(method = "GET", summary = "Retrieves all endpoints ordered by microservice name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = List.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/endpoints", produces = "application/json")
	public List<MicroServiceEndpointVO> getAllEndpoints() {

		return endpointService.getAllEndpoints();
	}

	@Operation(method = "GET", summary = "Retrieves all endpoints for a given microservice name", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = List.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/endpoints/{microserviceName}", produces = "application/json")
	public List<MicroServiceEndpointVO> getEndpointsByMicroserviceName(@PathVariable String microserviceName) {

		return endpointService.getEndpointsByMicroService(microserviceName);
	}

	@Operation(method = "POST", summary = "Store the log of apigee cache failures", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/apigee/error/logs", produces = "application/json")
	public BaseResponse saveErrorLog(@RequestBody ErrorLogVO errorLogVO) {

		return endpointService.saveErrorLog(errorLogVO);
	}

}

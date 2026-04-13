package com.mars.tenantmanager.controller.v2;

import com.mars.tenantmanager.contract.v2.UIFieldV2ListResponse;
import com.mars.tenantmanager.contract.v2.UIFieldV2Response;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIFieldsDataTypeResponse;
import com.mars.tenantmanager.services.v2.UIFieldServiceV2;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(maxAge = 4000)
@RequestMapping(value = "/mars/tm/v2")
@Tag(name = "/mars/tm/v2", description = "FieldV2Controller Resource REST Endpoint")
@RequiredArgsConstructor
public class UIFieldV2Controller {

	private final UIFieldServiceV2 fieldV2Service;

	@Operation(method = "POST", summary = "Save,Update Field", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIFieldV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@PostMapping(value = "/field", produces = "application/json")
	public UIFieldV2Response saveField(@RequestBody @Valid List<UIFieldV2VO> fields) {

		return fieldV2Service.saveField(fields);
	}

	@Operation(method = "GET", summary = "Get UIFields", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIFieldV2ListResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/fields", produces = "application/json")
	public UIFieldV2ListResponse getAllFields() {

		return fieldV2Service.getAllFields();
	}

	@Operation(method = "GET", summary = "Get field by fieldId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIFieldV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/field/{fieldId}", produces = "application/json")
	public UIFieldV2Response getFieldById(@PathVariable Long fieldId) {

		return fieldV2Service.getFieldById(fieldId);
	}

	@Operation(method = "GET", summary = "Get Field Data types", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIFieldV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/field/dataTypes", produces = "application/json")
	public UIFieldsDataTypeResponse getFieldDataTypes() {

		return fieldV2Service.getFieldDataTypes();
	}

}

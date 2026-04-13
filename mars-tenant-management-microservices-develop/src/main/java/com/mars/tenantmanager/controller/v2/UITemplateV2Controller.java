package com.mars.tenantmanager.controller.v2;

import com.mars.tenantmanager.contract.v2.UITemplateListResponse;
import com.mars.tenantmanager.contract.v2.UITemplateReqVO;
import com.mars.tenantmanager.contract.v2.UITemplateResponse;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.services.v2.UITemplateServiceV2;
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

@RestController
@CrossOrigin(maxAge = 4000)
@RequestMapping(value = "/mars/tm/v2")
@Tag(name = "/mars/tm/v2", description = "TemplateController Resource REST Endpoint")
@RequiredArgsConstructor
public class UITemplateV2Controller {

	private final UITemplateServiceV2 uiTemplateServiceV2;

	@Operation(method = "POST", summary = "Save,Update Template", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UITemplateResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@PostMapping(value = "/template", produces = "application/json")
	public UITemplateResponse saveTemplate(@RequestBody @Valid UITemplatesVO templatesVO) {

		return uiTemplateServiceV2.saveTemplate(templatesVO);
	}

	@Operation(method = "GET", summary = "Get Templates by pageId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UITemplateListResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/templates/{pageId}", produces = "application/json")
	public UITemplateListResponse getTemplatesByPageId(@PathVariable Long pageId) {

		return uiTemplateServiceV2.getTemplatesByPageId(pageId);
	}

	@Operation(method = "GET", summary = "Get template by templateId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UITemplateResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/template/{templateId}", produces = "application/json")
	public UITemplateResponse getTemplateById(@PathVariable Long templateId) {

		return uiTemplateServiceV2.getTemplateById(templateId);
	}

	@Operation(method = "POST", summary = "Get template by templateId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UITemplateResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@PostMapping(value = "/templateDetails", produces = "application/json")
	public UITemplateResponse getTemplateByKeys(@RequestBody UITemplateReqVO templateRequest) {

		return uiTemplateServiceV2.getTemplateByKeys(templateRequest);
	}

}

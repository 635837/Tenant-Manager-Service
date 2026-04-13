package com.mars.tenantmanager.controller.v2;

import com.mars.tenantmanager.contract.v2.UIGridColumnV2Response;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2Response;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.services.v2.UIGridServiceV2;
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
@Tag(name = "/mars/tm/v2", description = "UIGridV2Controller Resource REST Endpoint")
@RequiredArgsConstructor
public class UIGridV2Controller {

	private final UIGridServiceV2 uiGridServiceV2;

	@Operation(method = "POST", summary = "Save,Update Grid", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIGridV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@PostMapping(value = "/grid", produces = "application/json")
	public UIGridV2Response saveGrid(@RequestBody @Valid UIGridV2VO uIGridV2VO) {

		return uiGridServiceV2.saveGrid(uIGridV2VO);
	}

	@Operation(method = "GET", summary = "Get grid by gridId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIGridV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/grids/{gridId}", produces = "application/json")
	public UIGridV2Response getGridById(@PathVariable Long gridId) {

		return uiGridServiceV2.getGridById(gridId);
	}

	@Operation(method = "POST", summary = "Save,Update GridColumn", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIGridColumnV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@PostMapping(value = "/grid/column", produces = "application/json")
	public UIGridColumnV2Response saveGridColumn(@RequestBody @Valid UIGridColumnV2VO uIGridColumnV2VO) {

		return uiGridServiceV2.saveGridColumn(uIGridColumnV2VO);
	}

	@Operation(method = "GET", summary = "Get gridColumn by gridColumnId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIGridColumnV2Response.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/grid/column/{columnId}", produces = "application/json")
	public UIGridColumnV2Response getGridColumnById(@PathVariable Long columnId) {

		return uiGridServiceV2.getGridColumnById(columnId);
	}

}

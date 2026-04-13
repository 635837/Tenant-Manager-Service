package com.mars.tenantmanager.controller.v2;

import com.mars.tenantmanager.contract.v2.UIPageListResponse;
import com.mars.tenantmanager.contract.v2.UIPageResponse;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.services.v2.UIPageServiceV2;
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
@Tag(name = "/mars/tm/v2", description = "PageController Resource REST Endpoint")
@RequiredArgsConstructor
public class UIPageV2Controller {

	private final UIPageServiceV2 pageService;

	@Operation(method = "POST", summary = "Save,Update Page", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIPageResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@PostMapping(value = "/page", produces = "application/json")
	public UIPageResponse savePage(@RequestBody @Valid UIPageVO pageRequest) {

		return pageService.savePage(pageRequest);
	}

	@Operation(method = "GET", summary = "Get pages by projectId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIPageListResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/pages/{projectId}", produces = "application/json")
	public UIPageListResponse getPagesByProjectId(@PathVariable Long projectId) {

		return pageService.getPagesByProjectId(projectId);
	}

	@Operation(method = "GET", summary = "Get page by pageId", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UIPageResponse.class))),
			@ApiResponse(responseCode = "400", description = "Bad Request"),
			@ApiResponse(responseCode = "401", description = "Unauthorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"),
			@ApiResponse(responseCode = "404", description = "The resource not found") })
	@GetMapping(value = "/page/{pageId}", produces = "application/json")
	public UIPageResponse getPageById(@PathVariable Long pageId) {

		return pageService.getPageById(pageId);
	}

}

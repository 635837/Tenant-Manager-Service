package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.HolidaysRequest;
import com.mars.tenantmanager.contract.HolidaysResponse;
import com.mars.tenantmanager.services.ProjectHolidaysService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Tag(name = "TenantManagerRestController Resource REST Endpoint")
@RequiredArgsConstructor
public class ProjectHolidayController {

	private final ProjectHolidaysService projectHolidaysService;

	@Operation(method = "PUT", summary = "Save and Update Project Holiday Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = HolidaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PutMapping(value = "/project/holiday/save", produces = "application/json")
	public HolidaysResponse saveProjectHolidays(@RequestBody HolidaysRequest request) {

		HolidaysResponse holidaysResponse = null;

		if (request != null) {

			holidaysResponse = projectHolidaysService.saveProjectHolidays(request);
		}

		return holidaysResponse;
	}

	@Operation(method = "GET", summary = "Fetch all Project Holiday Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = HolidaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@Cacheable(value = "holidays", cacheManager = "tenantUnawareCacheManager")
	@GetMapping(value = "/project/holiday/holidaylist/{projectId}/{holidayYear}", produces = "application/json")
	public HolidaysResponse fetchAllHolidaysByYear(@PathVariable("holidayYear") String holidayYear,
			@PathVariable("projectId") Long projectId) {

		return projectHolidaysService.fetchAllHolidaysByYear(holidayYear, projectId);
	}

	@Operation(method = "GET", summary = "Get Previous Calendar Holidays Record", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = HolidaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@GetMapping(value = "/project/holiday/holidaylist/getpreviouscalendar/{projectId}")
	public HolidaysResponse getPreviousCalendarHolidays(@PathVariable("projectId") Long projectId) {

		return projectHolidaysService.getPreviousCalendarHolidays(projectId);
	}

	@Operation(method = "POST", summary = "Delete holiday using holiday id", responses = {
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = HolidaysResponse.class))),
			@ApiResponse(responseCode = "404", description = "The resource not found"),
			@ApiResponse(responseCode = "403", description = "Forbidden Access") })
	@PostMapping(value = "/project/holiday/{holidayId}")
	public HolidaysResponse deleteHoliday(@PathVariable("holidayId") Long holidayId) {

		HolidaysResponse holidaysResponse = new HolidaysResponse();
		projectHolidaysService.deleteHolidayById(holidayId);
		holidaysResponse.setStatus(TenantManagerConstants.SUCCESS);

		return holidaysResponse;
	}

}

package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.HolidaysRequest;
import com.mars.tenantmanager.contract.HolidaysResponse;
import com.mars.tenantmanager.services.ProjectHolidaysService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ProjectHolidayControllerTest {

	@InjectMocks
	private ProjectHolidayController projectHolidayController;

	@Mock
	private ProjectHolidaysService projectHolidaysService;

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(projectHolidayController).build();
	}

	@Test
	void saveProjectHolidays() throws Exception {

		HolidaysRequest request = new HolidaysRequest();
		HolidaysResponse holidaysResponse = new HolidaysResponse();

		when(projectHolidaysService.saveProjectHolidays(request)).thenReturn(holidaysResponse);

		mockMvc.perform(put("/mars/tm/project/holiday/save").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void fetchAllHolidaysByYear() throws Exception {

		HolidaysResponse holidaysResponse = new HolidaysResponse();
		String year = "2021";

		when(projectHolidaysService.fetchAllHolidaysByYear(Mockito.eq(year), ArgumentMatchers.anyLong())).thenReturn(
				holidaysResponse);

		mockMvc.perform(get("/mars/tm/project/holiday/holidaylist/{projectId}/{holidayYear}", 1L, year))
				.andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getPreviousCalendarHolidays() throws Exception {

		HolidaysResponse holidaysResponse = new HolidaysResponse();

		when(projectHolidaysService.getPreviousCalendarHolidays(ArgumentMatchers.anyLong())).thenReturn(
				holidaysResponse);

		mockMvc.perform(get("/mars/tm/project/holiday/holidaylist/getpreviouscalendar/{projectId}", 1L))
				.andExpect(status().isOk()).andDo(print());
	}

}

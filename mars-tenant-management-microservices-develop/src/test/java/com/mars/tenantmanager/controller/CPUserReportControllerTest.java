package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.mars.tenantmanager.contract.CPUserActiveTime;
import com.mars.tenantmanager.contract.CPUserBaseResponse;
import com.mars.tenantmanager.contract.CPUserRequest;
import com.mars.tenantmanager.services.CPUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class CPUserReportControllerTest {

	@InjectMocks
	private CPReportsController cpReportsController;

	@Mock
	private CPUserService cpUserService;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(cpReportsController).build();
	}

	private CPUserRequest getCPUserRequest() {

		CPUserRequest cpUserRequest = new CPUserRequest();
		cpUserRequest.setProjectId(1L);
		cpUserRequest.setStartDate(LocalDate.of(2021, 7, 25));
		cpUserRequest.setEndDate(LocalDate.of(2021, 7, 25).plusDays(10));

		return cpUserRequest;
	}

	private CPUserBaseResponse getCPUserBaseResponse() {

		List<CPUserActiveTime> cpUserActiveTimeList = new ArrayList<>();
		CPUserActiveTime cpUserActiveTime = new CPUserActiveTime();
		cpUserActiveTime.setUserId(1L);
		cpUserActiveTime.setEmail("prem@maximus.com");
		cpUserActiveTime.setFirstName("prem");
		cpUserActiveTime.setLastName("p");
		cpUserActiveTime.setActiveTime("2021-06-10");
		cpUserActiveTimeList.add(cpUserActiveTime);

		CPUserBaseResponse cpUserBaseResponse = new CPUserBaseResponse();
		cpUserBaseResponse.setUsers(cpUserActiveTimeList);

		return cpUserBaseResponse;
	}

	@Test
	void getActiveBusinessNames() throws Exception {

		CPUserRequest cpUserRequest = getCPUserRequest();
		CPUserBaseResponse cpUserBaseResponse = getCPUserBaseResponse();

		when(cpUserService.createCPActiveTimeReport(cpUserRequest)).thenReturn(cpUserBaseResponse);

		ObjectMapper mapper = new ObjectMapper().findAndRegisterModules()
				.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
				.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

		mockMvc.perform(post("/mars/tm/cp/user/report").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(cpUserRequest))).andExpect(status().isOk()).andDo(print());
	}

}

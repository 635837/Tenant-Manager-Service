package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ErrorLogVO;
import com.mars.tenantmanager.contract.MicroServiceEndpointVO;
import com.mars.tenantmanager.services.EndpointService;
import com.maximus.mars.contract.BaseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class MicroserviceEndPointControllerTest {

	@InjectMocks
	MicroserviceEndpointController microserviceEndpointController;

	@Mock
	private EndpointService endpointService;

	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(microserviceEndpointController).build();
	}

	@Test
	void saveEndpointTest() throws Exception {

		List<MicroServiceEndpointVO> endpointVOs = new ArrayList<>();
		BaseResponse baseResponse = new BaseResponse();

		when(endpointService.saveEndpoints(Mockito.any())).thenReturn(baseResponse);

		mockMvc.perform(post("/mars/tm/endpoints").content(mapper.writeValueAsString(endpointVOs))
				.contentType(MediaType.APPLICATION_JSON)).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void getAllEndpointsTest() throws Exception {

		List<MicroServiceEndpointVO> endpointVOs = new ArrayList<>();

		when(endpointService.getAllEndpoints()).thenReturn(endpointVOs);

		mockMvc.perform(get("/mars/tm/endpoints").content(mapper.writeValueAsString(endpointVOs))
				.contentType(MediaType.APPLICATION_JSON)).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void getEndpointsByMicroserviceNameTest() throws Exception {

		List<MicroServiceEndpointVO> endpointVOs = new ArrayList<>();

		when(endpointService.getEndpointsByMicroService(Mockito.anyString())).thenReturn(endpointVOs);

		mockMvc.perform(get("/mars/tm/endpoints/{microserviceName}", "tenant-manager").content(
						mapper.writeValueAsString(endpointVOs)).contentType(MediaType.APPLICATION_JSON)).andDo(print())
				.andExpect(status().isOk());
	}

	@Test
	void saveErrorLogTest() throws Exception {

		ErrorLogVO errorLogVO = new ErrorLogVO();
		BaseResponse baseResponse = new BaseResponse();

		when(endpointService.saveErrorLog(Mockito.any())).thenReturn(baseResponse);

		mockMvc.perform(post("/mars/tm/apigee/error/logs").content(mapper.writeValueAsString(errorLogVO))
				.contentType(MediaType.APPLICATION_JSON)).andDo(print()).andExpect(status().isOk());
	}

}

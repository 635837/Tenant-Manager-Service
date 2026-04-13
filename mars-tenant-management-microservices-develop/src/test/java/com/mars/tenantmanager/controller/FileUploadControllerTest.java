package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.contract.TransactionsVO;
import com.mars.tenantmanager.repository.v2.ProjectRepositoryV2;
import com.mars.tenantmanager.services.ProjectConfigUploadService;
import com.mars.tenantmanager.services.ProjectServiceImpl;
import com.maximus.mars.contract.BaseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class FileUploadControllerTest {

	@InjectMocks
	FileUploadController fileUploadController;

	@Mock
	@SuppressWarnings("unused")
	private ProjectRepositoryV2 projectRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	private ProjectConfigUploadService projectConfigUploadService;

	@Mock
	private ProjectServiceImpl projectServiceImpl;

	@Spy
	@SuppressWarnings("unused")
	private ObjectMapper mapper;

	private final ObjectMapper utilityMapper = new ObjectMapper().configure(
			DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(fileUploadController).build();
	}

	@Test
	void getProjectConfigurationTest() throws Exception {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);

		TransactionsResponse transactionsResponse = new TransactionsResponse();
		TransactionsVO transactionVO = new TransactionsVO();
		transactionVO.setTransactionId(1L);
		transactionVO.setTransactionType(null);
		transactionVO.setCorelationId("testCorrelationId");
		transactionVO.setStatus("fail");
		transactionVO.setCreatedBy("admin");
		transactionVO.setCreatedOn(zdtNow);
		transactionVO.setUpdatedBy("admin");
		transactionVO.setUpdatedOn(zdtNow);

		transactionsResponse.setTransaction(transactionVO);

		mockMvc.perform(get("/mars/tm/transactionId/{transactionType}", "UPLOAD")).andExpect(status().isNotFound())
				.andDo(print());
	}

	@Test
	void getProjectConfiguration() throws Exception {

		TransactionsRequest transactionVO = new TransactionsRequest();
		TransactionsResponse response = new TransactionsResponse();

		when(projectServiceImpl.saveTransactionDetail(any(TransactionsRequest.class), anyString())).thenReturn(
				response);

		mockMvc.perform(
						post("/mars/tm/transactionId").header("Project-Name", "BLCRM").contentType(MediaType.APPLICATION_JSON)
								.content(utilityMapper.writeValueAsString(transactionVO))).andExpect(status().isOk())
				.andDo(print());
	}

	@Test
	void deleteConfigurationTest() throws Exception {

		BaseResponse baseResponse = new BaseResponse();

		when(projectServiceImpl.deleteConfig(Mockito.any(), Mockito.any())).thenReturn(baseResponse);

		mockMvc.perform(delete("/mars/tm/cleardata/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

}

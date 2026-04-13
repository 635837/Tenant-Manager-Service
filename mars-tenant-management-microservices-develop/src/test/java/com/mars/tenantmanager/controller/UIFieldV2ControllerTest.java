package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.controller.v2.UIFieldV2Controller;
import com.mars.tenantmanager.services.v2.UIFieldServiceV2;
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

import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class UIFieldV2ControllerTest {

	@InjectMocks
	private UIFieldV2Controller uiFieldV2Controller;

	@Mock
	@SuppressWarnings("unused")
	private UIFieldServiceV2 fieldV2Service;

	@Mock
	@SuppressWarnings("unused")
	private UIFieldServiceV2 uiFieldServiceV2;

	private final ObjectMapper mapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(uiFieldV2Controller).build();
	}

	@Test
	void saveField() throws Exception {

		List<UIFieldV2VO> request = new ArrayList<>();

		mockMvc.perform(post("/mars/tm/v2/field").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getAllFields() throws Exception {

		mockMvc.perform(get("/mars/tm/v2/fields")).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getFieldById() throws Exception {

		mockMvc.perform(get("/mars/tm/v2/field/{fieldId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

}

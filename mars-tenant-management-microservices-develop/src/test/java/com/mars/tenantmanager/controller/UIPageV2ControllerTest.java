package com.mars.tenantmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.v2.UIPageListResponse;
import com.mars.tenantmanager.contract.v2.UIPageResponse;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.controller.v2.UIPageV2Controller;
import com.mars.tenantmanager.services.v2.UIPageServiceV2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class UIPageV2ControllerTest {

	@InjectMocks
	UIPageV2Controller uiPageV2Controller;

	@Mock
	private UIPageServiceV2 pageService;

	private final ObjectMapper mapper = new ObjectMapper();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(uiPageV2Controller).build();
	}

	@Test
	void savePage() throws Exception {

		UIPageVO request = new UIPageVO();
		UIPageResponse response = new UIPageResponse();

		when(pageService.savePage(request)).thenReturn(response);

		mockMvc.perform(post("/mars/tm/v2/page").contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getPageByProjectId() throws Exception {

		UIPageListResponse response = new UIPageListResponse();
		when(pageService.getPagesByProjectId(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/v2/pages/{projectId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

	@Test
	void getPageById() throws Exception {

		UIPageResponse response = new UIPageResponse();

		when(pageService.getPageById(ArgumentMatchers.anyLong())).thenReturn(response);

		mockMvc.perform(get("/mars/tm/v2/page/{pageId}", 1L)).andExpect(status().isOk()).andDo(print());
	}

}

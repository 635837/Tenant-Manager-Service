package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.util.ADAuthentication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class CommonRestControllerTest {

	@InjectMocks
	CommonRestController commonRestController;

	@Mock
	private ADAuthentication authentication;

	private MockMvc mockMvc;

	@BeforeEach
	public void setup() {

		mockMvc = MockMvcBuilders.standaloneSetup(commonRestController).build();
	}

	@Test
	void fetchADDetailsTestWithStatusNull() throws Exception {

		MUser mUser = new MUser();
		mUser.setEmail("user@maximus.com");
		mUser.setFirstName("user");
		mUser.setLastName(null);
		mUser.setAccountExpiry("30-01-2025");

		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);

		mockMvc.perform(get("/mars/tm/common//activedirectory/{maxId}", "321234")).andDo(print())
				.andExpect(status().isOk());
	}

	@Test
	void fetchADDetailsTest() throws Exception {

		MUser mUser = new MUser();
		mUser.setEmail("user@maximus.com");
		mUser.setFirstName("user");
		mUser.setLastName(null);
		mUser.setAccountExpiry("30-01-2025");
		mUser.setStatus("active");

		when(authentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);

		mockMvc.perform(get("/mars/tm/common//activedirectory/{maxId}", "321234")).andDo(print())
				.andExpect(status().isOk());
	}

}

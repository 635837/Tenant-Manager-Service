package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ConfigFileResponse;
import com.mars.tenantmanager.services.ConfigServicesImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class ConfigControllerTest {

	@InjectMocks
	private ConfigController configController;

	@Mock
	private ConfigServicesImpl configServiceImpl;

	@Test
	void getConfigByIdTest() {

		ConfigFileResponse configFileResponse = new ConfigFileResponse();
		when(configServiceImpl.getConfig(Mockito.anyLong(), Mockito.anyLong())).thenReturn(configFileResponse);

		ConfigFileResponse configFileResponse1 = configController.getConfigById(1L, 1L);

		assertNotNull(configFileResponse1);
	}

}

package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.v2.UIGridColumnV2Response;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2Response;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.controller.v2.UIGridV2Controller;
import com.mars.tenantmanager.services.v2.UIGridServiceV2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class UIGridV2ControllerTest {

	@InjectMocks
	UIGridV2Controller uiGridV2Controller;

	@Mock
	private UIGridServiceV2 uiGridServiceV2;

	@Test
	void saveGrid() {

		UIGridV2VO request = new UIGridV2VO();
		UIGridV2Response mockResponse = new UIGridV2Response();

		when(uiGridServiceV2.saveGrid(request)).thenReturn(mockResponse);

		UIGridV2Response response = uiGridV2Controller.saveGrid(request);

		assertSame(mockResponse, response);
	}

	@Test
	void getGridById() {

		UIGridV2Response mockResponse = new UIGridV2Response();

		when(uiGridServiceV2.getGridById(ArgumentMatchers.anyLong())).thenReturn(mockResponse);

		UIGridV2Response response = uiGridV2Controller.getGridById(1L);

		assertSame(mockResponse, response);
	}

	@Test
	void saveGridColumn() {

		UIGridColumnV2VO request = new UIGridColumnV2VO();
		UIGridColumnV2Response mockResponse = new UIGridColumnV2Response();

		when(uiGridServiceV2.saveGridColumn(request)).thenReturn(mockResponse);

		UIGridColumnV2Response response = uiGridV2Controller.saveGridColumn(request);

		assertSame(mockResponse, response);
	}

	@Test
	void getGridColumnById() {

		UIGridColumnV2Response mockResponse = new UIGridColumnV2Response();

		when(uiGridServiceV2.getGridColumnById(ArgumentMatchers.anyLong())).thenReturn(mockResponse);

		UIGridColumnV2Response response = uiGridV2Controller.getGridColumnById(1L);

		assertSame(mockResponse, response);
	}

}

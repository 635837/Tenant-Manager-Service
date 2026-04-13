package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.TeamRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeamEventTest {

	@Test
	void getterSetterTest() {

		TeamEvent event = new TeamEvent();
		TeamRequest teamRequest = new TeamRequest();
		event.setDataObject(teamRequest);

		assertEquals(teamRequest, event.getDataObject());
	}

}
